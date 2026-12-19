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
    var paper by mutableIntStateOf(prefs.getInt("paper",6))
    var size by mutableIntStateOf(prefs.getInt("size",21))
    var spacing by mutableIntStateOf(prefs.getInt("spacing",156))
    var font by mutableIntStateOf(prefs.getInt("font",0))
    var pages by mutableStateOf(prefs.getBoolean("pages",false))
    fun save() {
        prefs.edit().putBoolean("pages",pages).putInt("paper",paper).putInt("size",size).putInt("spacing",spacing).putInt("font",font).apply()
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
    val lifecycle = (ctx as MainActivity).lifecycle
    DisposableEffect(Unit) {
        val listener = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE) {
                speech.stop()
                auto = false
            }
        }
        lifecycle.addObserver(listener)
        onDispose { lifecycle.removeObserver(listener); speech.stop() }
    }
    fun jump(i: Int, ratio:Float=0f) {
        if (i !in book.chapters.indices) return
        speech.stop()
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
    val blocks by produceState<Pair<Int,List<Block>>?>(null,index,reload) {
        val i = index
        value = i to withContext(Dispatchers.IO) { parse(ctx.assets.read("${book.dir}/${book.chapters[i].file}")) }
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
                    ReadingArea(rows,style,opt.pages,book,i,prefs,i==index,auto,
                        {auto=false},{menu=0},{ percent=it }) { dest -> jump(dest,if(dest<i) 1f else 0f) }
                }
            }
        }
        val open=menu>=0
        AnimatedVisibility(open, enter=fadeIn(tween(250)),exit=fadeOut(tween(200))) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=.54f)).pointerInput(Unit){detectTapGestures {menu=-1}})
        }
        AnimatedVisibility(open, Modifier.align(Alignment.BottomCenter),enter=slideInVertically(tween(250)){it},
            exit=slideOutVertically(tween(200)){it}) {
            var section by remember { mutableIntStateOf(0) }
            if (open) section=menu
            Panel(book,index,section,opt,saved,speech.active,{menu=it},{jump(it)},{ action ->
                when(action) {
                    0 -> { opt.pages=false; opt.save(); auto=true; menu=-1 }
                    1 -> { saved=prefs.toggleMark(id,index) }
                    2 -> {
                        if (speech.active) speech.stop() else blocks?.second?.let { speech.read(it) }
                        menu=-1
                    }
                    3 -> { reload++; menu=-1 }
                    4 -> { opt.paper=if(opt.paper<6) 6 else 0; opt.save();menu=-1 }
                    5 -> exit()
                    6 -> home()
                }
            })
        }
    }
}
