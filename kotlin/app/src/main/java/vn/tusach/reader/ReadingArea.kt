package vn.tusach.reader

import android.content.SharedPreferences
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.nestedscroll.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import kotlin.math.*
import androidx.compose.foundation.pager.*
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.*
import kotlinx.coroutines.flow.*

private data class Piece(val block: Block, val layout: TextLayoutResult?, val top: Int, val height: Int)

// Ảnh đã giải mã, để cuộn qua lại không phải giải mã base64 lần nữa. Khoá là mảng byte của chương đang mở.
private val images = object : android.util.LruCache<ByteArray, ImageBitmap>((Runtime.getRuntime().maxMemory()/8).toInt()) {
    override fun sizeOf(key: ByteArray, value: ImageBitmap) = value.width*value.height*4
}
private class Layout(val rows: List<Piece>, val pages: List<List<Piece>>, val starts: List<Int>)

// Dàn trang của chương đang đọc và hai chương kề bên, để chương mới trượt vào đã có chữ thay vì trang trống.
private class Typeset(val rows: List<Block>, val style: TextStyle, val density: Density, val w: Int, val h: Int) {
    override fun equals(other: Any?) = other is Typeset && other.rows===rows && other.style==style &&
        other.density==density && other.w==w && other.h==h
    override fun hashCode() = (System.identityHashCode(rows)*31+style.hashCode())*31+w*7+h
}
private val layouts = android.util.LruCache<Typeset, Layout>(3)

// Split only between complete lines, retaining the layout of styled paragraphs.
private fun typeset(blocks: List<Block>, measure: TextMeasurer, style: TextStyle, width: Int, height: Int,
                    gap: Int, imageGap: Int): Layout {
    val rows = mutableListOf<Piece>()
    val starts = mutableListOf(0)
    val pages = mutableListOf(mutableListOf<Piece>())
    var used = 0
    fun next() {
        if (pages.last().isNotEmpty()) pages.add(mutableListOf())
        used = 0
    }
    for (block in blocks) {
        val text = if (block.image != null) null else measure.measure(block.text,
            style.copy(fontSize = if (block.caption) style.fontSize*.83f else style.fontSize,
                textAlign = if (block.caption) TextAlign.Center else TextAlign.Start),
            constraints=Constraints.fixedWidth(width))
        val h = text?.size?.height ?: min(width/block.aspect,height*.91f).roundToInt().coerceAtLeast(1)
        val space = if (text==null) imageGap else gap
        val row = Piece(block,text,0,h)
        rows.add(row)
        starts.add(starts.last()+h+space)
        if (text==null) {
            if (used+h>height) next()
            pages.last().add(row)
            used+=h
        } else {
            var start=0
            for (line in 0 until text.lineCount) {
                val top = text.getLineTop(line).roundToInt()
                val bottom = if(line==text.lineCount-1) h else text.getLineTop(line+1).roundToInt()
                if (used+bottom-start>height) {
                    if (top>start) pages.last().add(row.copy(top=start,height=top-start))
                    next()
                    start=top
                }
            }
            if (h>start) pages.last().add(row.copy(top=start,height=h-start))
            used+=h-start
        }
        if (used+space<height) used+=space else next()
    }
    return Layout(rows,pages.filter { it.isNotEmpty() }.ifEmpty { listOf(emptyList<Piece>()) },starts)
}

@Composable private fun DrawPiece(piece: Piece, gap: Dp) {
    val height = with(LocalDensity.current){piece.height.toDp()}
    val modifier=Modifier.fillMaxWidth().height(height).clipToBounds()
    if (piece.layout==null) {
        val bytes=piece.block.image
        val image by produceState(bytes?.let { images.get(it) },bytes) {
            if(value==null && bytes!=null) value=withContext(Dispatchers.Default) { piece.block.bitmap() }?.also { images.put(bytes,it) }
        }
        Box(modifier) { image?.let { Image(it,"Minh họa",Modifier.fillMaxSize()) } }
    } else {
        Canvas(modifier.semantics { text=piece.block.text }) {
            drawText(piece.layout,topLeft=Offset(0f,-piece.top.toFloat()))
        }
    }
    Spacer(Modifier.height(if(piece.layout==null) 12.dp else gap))
}

@Composable
fun ReadingArea(rows: List<Block>,ahead: List<List<Block>>,style: TextStyle,pages: Boolean,book: Book,i: Int,prefs: SharedPreferences,
                active: Boolean, auto: Boolean,pause: ()->Unit,show: ()->Unit,percent: (Int)->Unit,jump: (Int)->Unit) {
    val measure=rememberTextMeasurer(cacheSize=0)
    val density=LocalDensity.current
    val scope=rememberCoroutineScope()
    val id=book.id
    val enabled by rememberUpdatedState(active)
    val currentJump by rememberUpdatedState(jump)
    BoxWithConstraints(Modifier.fillMaxSize().clipToBounds()) {
        val w=constraints.maxWidth-with(density){16.dp.roundToPx()}*2
        val h=constraints.maxHeight-with(density){22.dp.roundToPx()}
        if (w<=0 || h<=0) return@BoxWithConstraints
        val gap=with(density){style.lineHeight.toDp()}
        suspend fun layOut(r: List<Block>): Layout {
            val key=Typeset(r,style,density,w,h)
            return layouts.get(key) ?: withContext(Dispatchers.Default) {
                with(density) { typeset(r,measure,style,w,h,gap.roundToPx(),12.dp.roundToPx()) }
            }.also { layouts.put(key,it) }
        }
        val layout by produceState(layouts.get(Typeset(rows,style,density,w,h)),rows,style,w,h,measure) { value=layOut(rows) }
        val data=layout ?: return@BoxWithConstraints
        LaunchedEffect(data,ahead) { ahead.forEach { layOut(it) } }
        val maxScroll=(data.starts.last()-(h*.74f).roundToInt()).coerceAtLeast(1)
        key(data,pages) {
            val initial=remember {
                val legacy=prefs.getInt("row:$id",0).coerceIn(data.starts.indices)
                prefs.getFloat("ratio:$id",(data.starts[legacy]+prefs.getInt("offset:$id",0))/maxScroll.toFloat()).coerceIn(0f,1f)
            }
            val y=(initial*maxScroll).roundToInt()
            val first=data.starts.indexOfLast { it<=y }.coerceAtLeast(0)
            val scroll=remember { LazyListState(first,y-data.starts[first]) }
            val pager=remember { PagerState((initial*data.pages.lastIndex).roundToInt()) { data.pages.size } }
            // Chương ngắn không cuộn/lật được coi như đã đọc hết, giống bản web.
            fun ratio(): Float {
                if(pages) return if(data.pages.size<=1) 1f else pager.currentPage/data.pages.lastIndex.toFloat()
                val pos=data.starts[scroll.firstVisibleItemIndex.coerceIn(data.starts.indices)]+scroll.firstVisibleItemScrollOffset
                val laidOut=scroll.layoutInfo.totalItemsCount>0
                return if(!scroll.canScrollForward && (scroll.canScrollBackward || laidOut)) 1f
                    else (pos/maxScroll.toFloat()).coerceIn(0f,1f)
            }
            if(active) {
                DisposableEffect(Unit) {
                    prefs.position(id,i,initial)
                    onDispose { if(prefs.getInt(id,-1)==i) prefs.position(id,i,ratio()) }
                }
                LaunchedEffect(Unit) {
                    snapshotFlow { ratio() }.collectLatest { r ->
                        percent((r*100).roundToInt())
                        delay(500)
                        if(enabled && prefs.getInt(id,-1)==i) prefs.position(id,i,r)
                    }
                }
                LaunchedEffect(auto) {
                    if(auto && !pages) {
                        var previous=withFrameNanos { it }
                        while(scroll.canScrollForward) {
                            val time=withFrameNanos { it }
                            scroll.scrollBy((time-previous).coerceAtMost(60000000L)*density.density*30f/1e9f)
                            previous=time
                        }
                        pause()
                    }
                }
            }
            var pull by remember { mutableFloatStateOf(0f) }
            val nested=remember {
                object: NestedScrollConnection {
                    override fun onPostScroll(consumed: Offset,available: Offset,source: NestedScrollSource): Offset {
                        if(source!=NestedScrollSource.UserInput) return Offset.Zero
                        val delta=if(pages) available.x else available.y
                        if((if(pages) consumed.x else consumed.y)!=0f) pull=0f
                        if(delta==0f) return Offset.Zero
                        val resistance=.52f*(1-abs(pull)/300f).pow(2)
                        pull=(pull+resistance*delta/density.density).coerceIn(-160f,160f)
                        return if(pages) Offset(delta,0f) else Offset(0f,delta)
                    }
                }
            }
            val offset by animateFloatAsState(pull,if(pull==0f) spring(.78f,320f) else snap(),label="Độ nảy")
            fun step(d: Int) {
                val target=pager.currentPage+d
                if(target !in data.pages.indices) currentJump(i+d)
                else scope.launch { pager.animateScrollToPage(target,animationSpec=tween(240,easing=EaseOutCubic)) }
            }
            val area=Modifier.fillMaxSize().nestedScroll(nested).pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed=false)
                    pause()
                    pull=0f
                    do { val e=awaitPointerEvent() } while(e.changes.any { it.pressed })
                    // Xét mép lúc thả tay, không phải lúc chạm: một lần vuốt vừa cuộn tới cuối vừa kéo quá mép vẫn sang chương.
                    val atStart=if(pages) !pager.canScrollBackward else !scroll.canScrollBackward
                    val atEnd=if(pages) !pager.canScrollForward else !scroll.canScrollForward
                    if(enabled && ((pull>42 && atStart) || (pull< -42 && atEnd))) {
                        // Lưu ngay vị trí cuối chương (lần lưu định kỳ trễ 0,5 giây) để chương vừa đọc hết được đánh dấu.
                        if(prefs.getInt(id,-1)==i) prefs.position(id,i,ratio())
                        currentJump(i-pull.sign.toInt())
                    }
                    pull=0f
                }
            }.pointerInput(Unit) {
                detectTapGestures {
                    if(enabled) when {
                        pages && it.x<size.width*.27f -> step(-1)
                        pages && it.x>size.width*.73f -> step(1)
                        else -> show()
                    }
                }
            }.graphicsLayer {
                if(pages) translationX=offset*density.density else translationY=offset*density.density
            }
            // Khác bản web (26vh): đệm lớn khiến cú kéo đầu tiên chỉ cuộn hết khoảng trống, phải kéo lần hai mới sang chương.
            val bottom=24.dp
            if (pages) Column(area) {
                HorizontalPager(pager,Modifier.weight(1f),verticalAlignment=Alignment.Top,overscrollEffect=null) { page ->
                    Column(Modifier.fillMaxSize().padding(horizontal=16.dp)) {
                        data.pages[page].forEach { DrawPiece(it,gap) }
                    }
                }
                Text("${pager.currentPage+1} / ${data.pages.size}",Modifier.fillMaxWidth().height(22.dp),
                    color=style.color,fontSize=12.sp,textAlign=TextAlign.Center)
            } else LazyColumn(area,state=scroll,overscrollEffect=null,
                contentPadding=PaddingValues(start=16.dp,end=16.dp,bottom=bottom)) {
                items(data.rows) { DrawPiece(it,gap) }
                item {
                    Row(Modifier.fillMaxWidth().height(22.dp),horizontalArrangement=Arrangement.SpaceBetween) {
                        Text("‹ Chương trước",Modifier.clickable(i>0){jump(i-1)},color=style.color,fontSize=13.sp)
                        Text("Chương sau ›",Modifier.clickable(i<book.chapters.lastIndex){jump(i+1)},color=style.color,fontSize=13.sp)
                    }
                }
            }
        }
    }
}
