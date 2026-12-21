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
import androidx.compose.ui.draw.clipToBounds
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

val papers = listOf(Color.White, Color(0xfff4f4f4),Color(0xfff6e5e5),Color(0xfff7f1e4),
    Color(0xffb6ac98),Color(0xffbdaaa3),bar,Color.Black)

class Options(val prefs: SharedPreferences) {
    // Bản cũ chỉ có một màu nền "paper"; nó quyết định đang ở ngày hay đêm và giữ màu cho chế độ đó.
    private val legacy = prefs.getInt("paper",6)
    var night by mutableStateOf(prefs.getBoolean("nightMode",legacy>=6))
    var paperDay by mutableIntStateOf(prefs.getInt("paperDay",if(legacy<6) legacy else 0))
    var paperNight by mutableIntStateOf(prefs.getInt("paperNight",if(legacy>=6) legacy else 6))
    val paper get() = if(night) paperNight else paperDay
    var size by mutableIntStateOf(prefs.getInt("size",21))
    var spacing by mutableIntStateOf(prefs.getInt("spacing",156))
    var font by mutableIntStateOf(prefs.getInt("font",0))
    var pages by mutableStateOf(prefs.getBoolean("pages",false))
    var rate by mutableIntStateOf(prefs.getInt("ttsRate",100))
    var pitch by mutableIntStateOf(prefs.getInt("ttsPitch",100))
    var timer by mutableIntStateOf(prefs.getInt("ttsTimer",0))
    /** Phần trăm độ sáng màn hình khi đọc; -1 = theo máy. */
    var light by mutableIntStateOf(prefs.getInt("brightness",-1))
    fun pick(i: Int) { if(night) paperNight=i else paperDay=i; save() }
    fun save() {
        prefs.edit().putBoolean("pages",pages).putBoolean("nightMode",night).putInt("paperDay",paperDay).putInt("paperNight",paperNight)
            .putInt("size",size).putInt("spacing",spacing).putInt("font",font)
            .putInt("ttsRate",rate).putInt("ttsPitch",pitch).putInt("ttsTimer",timer).putInt("brightness",light).apply()
    }
}

@Composable fun readerStyle(opt: Options): TextStyle {
    val ink = when(opt.paper) {
        6 -> Color(0xff8c8c8f)
        7 -> Color(0xffd6d6d6)
        else -> Color(0xff352f29)
    }
    return TextStyle(letterSpacing=0.sp,color=ink, fontSize=opt.size.sp, lineHeight=(opt.size*opt.spacing/100f).sp,
        lineHeightStyle=LineHeightStyle(LineHeightStyle.Alignment.Center,LineHeightStyle.Trim.None),
        fontFamily=listOf(face.current,FontFamily.SansSerif,FontFamily.Serif,FontFamily.Monospace)[opt.font])
}

@Composable
fun Reader(book: Book,prefs: SharedPreferences,start: Int,home: () -> Unit,exit: () -> Unit) {
    val ctx = LocalContext.current
    val id = book.id
    var index by remember { mutableIntStateOf(start) }
    var menu by remember { mutableIntStateOf(-1) }
    var reload by remember { mutableIntStateOf(0) }
    val opt = remember { Options(prefs) }
    var auto by remember { mutableStateOf(false) }
    var saved by remember(index) { mutableStateOf(index in prefs.marks(id)) }
    val speech = remember { Speech(ctx) }
    // Đang nghe: hết chương thì tự đọc sang chương sau, cho tới khi bấm Dừng, hết giờ hẹn hay hết sách.
    var listening by remember { mutableStateOf(false) }
    var deadline by remember { mutableLongStateOf(0L) }
    fun quiet() { listening=false; deadline=0L; speech.stop() }
    val activity = ctx as MainActivity
    val lifecycle = activity.lifecycle
    DisposableEffect(Unit) {
        val listener = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) {
                quiet()
                auto = false
            }
        }
        lifecycle.addObserver(listener)
        onDispose { lifecycle.removeObserver(listener); speech.stop() }
    }
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
    LaunchedEffect(opt.light) {
        activity.window.attributes = activity.window.attributes.apply {
            screenBrightness = if (opt.light < 0) android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE else opt.light/100f
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            activity.window.attributes = activity.window.attributes.apply {
                screenBrightness = android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
        }
    }
    LaunchedEffect(deadline) {
        if (deadline == 0L) return@LaunchedEffect
        delay(deadline - System.currentTimeMillis())
        quiet()
        android.widget.Toast.makeText(ctx,"Hết giờ hẹn, đã dừng đọc.",android.widget.Toast.LENGTH_SHORT).show()
    }
    fun jump(i: Int, ratio:Float=0f, keepListening:Boolean=false) {
        if (i !in book.chapters.indices) return
        if (keepListening) speech.stop() else quiet()
        auto = false
        menu = -1
        if (i != index) {
            if (i>index && prefs.getFloat("ratio:$id",0f)>.5f) prefs.finish(id,index)
            prefs.position(id,i,ratio)
            index = i
        }
    }
    val style=readerStyle(opt)
    val ink=style.color
    // Chương liền trước/sau được đọc sẵn để lúc chuyển chương không phải chờ giải mã HTML.
    val parsed = remember { mutableStateMapOf<Int,List<Block>>() }
    val blocks by produceState<Pair<Int,List<Block>>?>(null,index,reload) {
        val i = index
        suspend fun load(n: Int) = parsed[n] ?: withContext(Dispatchers.IO) {
            parse(ctx.assets.read("${book.dir}/${book.chapters[n].file}"))
        }.also { parsed[n] = it }
        parsed.keys.filter { it !in i-1..i+1 }.forEach { parsed.remove(it) }
        value = i to load(i)
        for (n in listOf(i+1,i-1)) if (n in book.chapters.indices) load(n)
    }
    LaunchedEffect(blocks,listening) {
        val (i,rows) = blocks ?: return@LaunchedEffect
        if (!listening || i != index || speech.active) return@LaunchedEffect
        speech.read(rows,opt) { finished ->
            if (!finished) quiet()
            else {
                prefs.finish(id,i)
                if (i < book.chapters.lastIndex) jump(i+1,keepListening=true) else quiet()
            }
        }
    }
    var hint by remember { mutableStateOf(!prefs.getBoolean("readerHint",false)) }
    LaunchedEffect(Unit) {
        if (!hint) return@LaunchedEffect
        prefs.edit().putBoolean("readerHint",true).apply()
        delay(3500)
        hint = false
    }
    var percent by remember { mutableIntStateOf(0) }
    BackHandler(menu>=0) { menu = if (menu==2) 0 else -1 }
    Box(Modifier.fillMaxSize().background(papers[opt.paper])) {
        Column {
            Row(Modifier.height(30.dp).fillMaxWidth().padding(horizontal=8.dp),verticalAlignment=Alignment.CenterVertically) {
                Icon(Icons.Default.ChevronLeft,"Quay lại",Modifier.size(24.dp).clickable { exit() },tint=ink)
                Text(book.chapters[index].title,Modifier.weight(1f).clickable { menu=2 },color=ink,fontSize=12.sp,
                    maxLines=1,overflow=TextOverflow.Ellipsis)
                Text("$percent%",color=ink,fontSize=12.sp)
                Icon(Icons.Default.Settings,"Cài đặt",Modifier.size(25.dp).clickable { auto=false;menu=1 }.padding(5.dp),tint=ink)
            }
            AnimatedContent(blocks,transitionSpec = {
                val d = if ((targetState?.first ?: 0) >= (initialState?.first ?: 0)) 1 else -1
                val motion = tween<IntOffset>(320,easing=CubicBezierEasing(.19f,.72f,.28f,1f))
                if (initialState==null) EnterTransition.None togetherWith ExitTransition.None
                else if (opt.pages) slideInHorizontally(motion){ it*d } togetherWith slideOutHorizontally(motion){ -it*d }
                else slideInVertically(motion){ it*d } togetherWith slideOutVertically(motion){ -it*d }
            },contentKey={ it?.first },label="Chuyển chương") { page ->
                if (page == null) Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) { CircularProgressIndicator() }
                else {
                    val (i,rows) = page
                    ReadingArea(rows,listOfNotNull(parsed[i+1],parsed[i-1]),style,opt.pages,book,i,prefs,i==index,auto,
                        {auto=false},{menu=0},{ percent=it }) { dest -> jump(dest,if(dest<i) 1f else 0f) }
                }
            }
        }
        AnimatedVisibility(hint && menu<0, Modifier.align(Alignment.BottomCenter).padding(bottom=26.dp),
            enter=fadeIn(),exit=fadeOut()) {
            Text("Chạm giữa trang để mở bảng điều khiển",Modifier.background(Color(0xe6303030),RoundedCornerShape(20.dp))
                .padding(18.dp,10.dp),color=Color.White,fontSize=14.sp)
        }
        val open=menu>=0
        AnimatedVisibility(open, enter=fadeIn(tween(250)),exit=fadeOut(tween(200))) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.54f)).pointerInput(Unit){detectTapGestures {menu=-1}})
        }
        AnimatedVisibility(open, Modifier.align(Alignment.BottomCenter),enter=slideInVertically(tween(250)){it},
            exit=slideOutVertically(tween(200)){it}) {
            var section by remember { mutableIntStateOf(0) }
            if (open) section=menu
            Panel(book,index,section,opt,saved,listening,{menu=it},{jump(it)},{ action ->
                when(action) {
                    0 -> { opt.pages=false; opt.save(); auto=true; menu=-1 }
                    1 -> { saved=prefs.toggleMark(id,index) }
                    2 -> {
                        if (listening) quiet()
                        else {
                            listening=true
                            deadline=if(opt.timer>0) System.currentTimeMillis()+opt.timer*60_000L else 0L
                        }
                        menu=-1
                    }
                    3 -> { parsed.clear(); reload++; menu=-1 }
                    4 -> { opt.night=!opt.night; opt.save();menu=-1 }
                    5 -> exit()
                    6 -> home()
                }
            })
        }
    }
}
