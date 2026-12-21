package vn.tusach.reader

import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.SystemBarStyle
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import kotlin.math.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*

val bar = Color(0xff272729)
val panel = Color(0xff303030)
val gray = Color(0xff9e9e9e)
val blue = Color(0xff1c5e88)
val face = staticCompositionLocalOf<FontFamily> { FontFamily.SansSerif }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(0), navigationBarStyle = SystemBarStyle.dark(0))
        val prefs = getSharedPreferences("library", MODE_PRIVATE)
        val fonts = listOf("regular","medium","demibold","bold").mapIndexedNotNull { i, name ->
            val id = resources.getIdentifier(name, "font", packageName)
            if (id == 0) null else Font(id, FontWeight(400+i*100))
        }
        val family = if (fonts.isEmpty()) FontFamily.SansSerif else FontFamily(fonts)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color.White, surface = panel)) {
                CompositionLocalProvider(face provides family, LocalContentColor provides Color.White) {
                    ProvideTextStyle(TextStyle(fontFamily = family, fontSize = 15.sp, letterSpacing = 0.sp, lineHeight = 20.sp)) {
                        Box(Modifier.fillMaxSize().background(bar).safeDrawingPadding()) {
                            val books by produceState<List<Book>?>(null) {
                                value = withContext(Dispatchers.IO) { assets.books() }
                            }
                            books?.let { Shelf(it, prefs) } ?: CircularProgressIndicator(Modifier.align(Alignment.Center))
                        }
                    }
                }
            }
        }
    }
}

@Composable fun Action(icon: ImageVector, label: String, click: () -> Unit) {
    IconButton(onClick = click) { Icon(icon, label) }
}

@Composable fun Cover(book:Book,width:Int=67) {
    val seed=book.id.fold(0L) { hash,c -> hash*31+c.code }.absoluteValue
    val hue=(seed%360).toFloat()
    Box(Modifier.size(width.dp,(width*1.4f).dp).clip(RoundedCornerShape(7.dp)).background(
        Brush.linearGradient(listOf(Color.hsl(hue,.45f,.18f),Color.hsl((hue+34)%360,.5f,.56f))))) {
        Canvas(Modifier.fillMaxSize()) {
            val random=kotlin.random.Random(seed)
            val w=size.width
            val h=size.height
            drawCircle(Color(0xffffdfa5),w*.14f,androidx.compose.ui.geometry.Offset(w*(.25f+random.nextFloat()*.5f),h*.26f))
            repeat(3) { j ->
                drawPath(Path().apply {
                    moveTo(0f,h)
                    for(n in 0..8) lineTo(n*w/8,h*(.21f+j*.13f+random.nextFloat()*.24f))
                    lineTo(w,h)
                },Color(0x8510151c))
            }
        }
        Text(book.title.uppercase(),Modifier.align(Alignment.BottomCenter).padding((width*.08f).dp),
            color=Color(0xffffe4b1),fontFamily=FontFamily.Serif,fontSize=(width*.125f).sp,
            lineHeight=(width*.1375f).sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,
            style=TextStyle(shadow=Shadow(blurRadius=3f)),maxLines=5,overflow=TextOverflow.Ellipsis)
    }
}

@Composable fun Shelf(books:List<Book>,prefs:SharedPreferences) {
    var selected by rememberSaveable { mutableStateOf("") }
    var reading by rememberSaveable { mutableStateOf(false) }
    var tab by rememberSaveable { mutableIntStateOf(if(prefs.contains("last")) 0 else 1) }
    var marks by rememberSaveable { mutableStateOf(false) }
    var folder by rememberSaveable { mutableStateOf("") }
    var query by rememberSaveable { mutableStateOf("") }
    var search by rememberSaveable { mutableStateOf(false) }
    var settings by rememberSaveable { mutableStateOf(false) }
    var jump by rememberSaveable { mutableIntStateOf(-1) }
    val context=LocalContext.current
    val cloud=remember { Cloud(context,prefs,books) }
    val scope=rememberCoroutineScope()
    val book=books.find { it.id==selected }
    LaunchedEffect(Unit) {
        books.forEach { b ->
            if(prefs.getBoolean("mark:${b.id}",false)) prefs.edit().putStringSet("marks:${b.id}",prefs.marks(b.id).map { it.toString() }.toSet()).remove("mark:${b.id}").apply()
        }
    }
    val list=key(tab,marks,folder,search) { rememberLazyListState() }
    LaunchedEffect(reading) { if(!reading) cloud.sync() }
    LaunchedEffect(query) { if(search) list.scrollToItem(0) }
    fun back() {
        when {
            settings -> settings=false
            reading -> reading=false
            book!=null -> selected=""
            search -> { search=false;query="" }
            else -> folder=folder.substringBeforeLast(" › ","")
        }
    }
    BackHandler(settings || book!=null || search || folder.isNotEmpty()) { back() }
    if(settings) {
        ReaderSettings(prefs,::back)
        return
    }
    if(book!=null) {
        if(reading) Reader(book,prefs,prefs.getInt(book.id,0).coerceIn(book.chapters.indices),
            {reading=false;selected="";tab=0;marks=false;search=false;query="";folder=""}) {reading=false}
        else Detail(book,prefs,cloud.revision,::back) { chapter ->
            val dest=chapter ?: jump.takeIf { it>=0 }
            if(dest!=null) prefs.position(book.id,dest,0f)
            jump=-1
            reading=true
        }
        return
    }
    val titles=listOf("Tủ Sách","Khám phá","Xếp hạng","Tài khoản")
    val icons=listOf(Icons.Default.BarChart,Icons.Outlined.Explore,Icons.Default.Star,Icons.Outlined.AccountCircle)
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(56.dp),verticalAlignment=Alignment.CenterVertically) {
            if(search || folder.isNotEmpty()) Action(Icons.AutoMirrored.Filled.ArrowBack,"Quay lại",::back)
            else Spacer(Modifier.width(16.dp))
            if(search) TextField(query,{query=it},Modifier.weight(1f),placeholder={Text("Tên sách, tác giả…")},singleLine=true)
            else Text(folder.substringAfterLast(" › ").ifEmpty { titles[tab] },Modifier.weight(1f),fontSize=19.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
            if(tab!=3 && !search) Action(Icons.Default.Search,"Tìm sách"){search=true}
            if(!search) Action(Icons.Default.Settings,"Cài đặt"){settings=true}
            if(cloud.busy) CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp))
            else Action(Icons.Default.Refresh,"Đồng bộ tiến độ"){
                scope.launch {
                    cloud.sync()
                    android.widget.Toast.makeText(context,if(cloud.email.isEmpty()) "Thư viện trên máy • ${books.size} cuốn" else cloud.status,0).show()
                }
            }
        }
        if(tab==0 && !search) Row(Modifier.height(42.dp)) {
            listOf("Lịch sử","Đánh dấu").forEachIndexed { i,title ->
                val active=marks==(i==1)
                Column(Modifier.clickable {marks=i==1}.padding(horizontal=16.dp).width(IntrinsicSize.Max)) {
                    Text(title,Modifier.padding(vertical=8.dp),fontSize=16.sp,color=if(active) Color.White else Color.White.copy(.38f))
                    if(active) HorizontalDivider(thickness=3.dp,color=Color.White.copy(.54f))
                }
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f).background(panel)) {
            if(tab==3) Account(cloud,scope)
            else {
                // Thư mục con ngay dưới thư mục đang mở; số sách đếm cả các tầng sâu hơn.
                val prefix=if(folder.isEmpty()) "" else "$folder › "
                val folders=if(tab==1 && !search) books.filter { it.folder.length>prefix.length && it.folder.startsWith(prefix) }
                    .groupBy { prefix+it.folder.removePrefix(prefix).substringBefore(" › ") } else emptyMap()
                val words=remember(query){query.foldAccents().split(Regex("\\s+"))}
                val visible=remember(tab,search,folder,marks,query,cloud.revision) {
                    when {
                        search -> books.filter { b -> words.all { (b.title+" "+b.author+" "+b.folder).foldAccents().contains(it) } }
                        tab==1 -> books.filter {it.folder==folder}
                        tab==0 && marks -> books.filter {prefs.marks(it.id).isNotEmpty()}
                        else -> books.filter {prefs.contains("time:${it.id}")}.sortedByDescending {
                            if(tab==0) prefs.getLong("time:${it.id}",0) else prefs.readChapters(it.id).size.toLong()
                        }
                    }
                }
                LazyColumn(Modifier.fillMaxSize(),state=list,contentPadding=PaddingValues(vertical=12.dp)) {
                    if(tab==2 && !search) item { Text("Theo số chương bạn đã đọc",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,color=gray) }
                    if(visible.isEmpty() && folders.isEmpty()) item {
                        Text(when {search->"Không tìm thấy sách";marks && tab==0->"Chưa có chương nào được đánh dấu.";else->"Mở Khám phá để chọn sách."},
                            Modifier.fillMaxWidth().padding(40.dp),textAlign=TextAlign.Center)
                    }
                    folders.forEach { (name,group) -> item {
                        Row(Modifier.fillMaxWidth().clickable { folder=name }.padding(18.dp,16.dp),verticalAlignment=Alignment.CenterVertically) {
                            Icon(Icons.Default.Folder,null,Modifier.size(42.dp),tint=Color(0xffedc079))
                            Column(Modifier.weight(1f).padding(start=16.dp)) { Text(name.substringAfterLast(" › "));Text("${group.size} sách",color=gray,fontSize=13.sp) }
                            Icon(Icons.Default.ChevronRight,null)
                        }
                    } }
                    visible.forEach { b ->
                        val chapters=if(tab==0 && marks && !search) prefs.marks(b.id).sorted() else listOf(-1)
                        chapters.forEach { chapter -> item(key="${b.id}:$chapter") {
                            fun open() { selected=b.id;jump=chapter }
                            Row(Modifier.fillMaxWidth().clickable {open()}.padding(16.dp,8.dp,8.dp,8.dp)) {
                                Cover(b)
                                Column(Modifier.weight(1f).padding(start=12.dp)) {
                                    Text(b.title,fontSize=15.sp,lineHeight=20.1.sp,fontWeight=FontWeight.Medium)
                                    Text(when {
                                        chapter>=0 -> "Đã đánh dấu • Chương ${chapter+1}"
                                        tab==2 && !search -> "${prefs.readChapters(b.id).size} chương đã đọc"
                                        prefs.contains("time:${b.id}") -> "Đã đọc ${prefs.getInt(b.id,0)+1}/${b.chapters.size}"
                                        else -> b.author
                                    },color=Color.White.copy(.7f),fontSize=13.sp)
                                }
                                IconButton({
                                    if(chapter>=0) {prefs.toggleMark(b.id,chapter);cloud.revision++} else open()
                                }) { Icon(if(chapter>=0) Icons.Default.Bookmark else Icons.Default.MoreVert,"Tùy chọn",tint=gray) }
                            }
                        } }
                    }
                }
            }
        }
        Row(Modifier.height(56.dp)) {
            listOf("Tủ Sách","Khám Phá","Xếp Hạng","Tài Khoản").forEachIndexed { i,label ->
                val color=if(i==tab) Color.White else Color.White.copy(.54f)
                Column(Modifier.weight(1f).fillMaxHeight().clickable {tab=i;folder="";search=false;query=""},
                    horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
                    Icon(icons[i],null,tint=color)
                    Text(label,fontSize=10.sp,lineHeight=14.sp,color=color)
                }
            }
        }
    }
}

@Composable fun Detail(book:Book,prefs:SharedPreferences,revision:Int,back:()->Unit,read:(Int?)->Unit) {
    val id=book.id
    val current=remember(revision) { prefs.getInt(id,0).coerceIn(book.chapters.indices) }
    var saved by remember(current) { mutableStateOf(current in prefs.marks(id)) }
    var showList by rememberSaveable {mutableStateOf(false)}
    val n=book.chapters.size
    val percent=((current+prefs.getFloat("ratio:$id",0f))*100/n).roundToInt()
    var completed by remember(revision) { mutableStateOf(prefs.readChapters(id)) }
    var unreadFrom by remember { mutableStateOf<Int?>(null) }
    fun unread(drop:List<Int>) { prefs.unread(id,drop); completed=prefs.readChapters(id) }
    unreadFrom?.let { from ->
        val drop=completed.map { it.toInt() }.filter { it>=from }
        AlertDialog({unreadFrom=null},
            confirmButton={ TextButton({unread(drop);unreadFrom=null}) { Text("Bỏ ✓") } },
            dismissButton={ TextButton({unreadFrom=null}) { Text("Thôi") } },
            text={ Text("Bỏ dấu ✓ của ${drop.size} chương, từ “${book.chapters[from].title}” tới cuối sách?") })
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(Modifier.fillMaxSize(),contentPadding=PaddingValues(bottom=90.dp)) {
            item {
                Column(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xff222329),Color(0xff644631))))) {
                    Action(Icons.AutoMirrored.Filled.ArrowBack,"Quay lại",back)
                    Row(Modifier.padding(24.dp,0.dp,14.dp,16.dp),verticalAlignment=Alignment.CenterVertically) {
                        Cover(book,104)
                        Column(Modifier.padding(start=14.dp)) {
                            Text(book.folder.ifEmpty {"Tủ Sách"},fontSize=12.sp,color=Color(0xff99d6ff))
                            Text(book.title,fontWeight=FontWeight.Bold,fontSize=16.sp,lineHeight=20.sp)
                            Text(book.author,fontSize=14.sp)
                            Row(verticalAlignment=Alignment.CenterVertically) {
                                Button({read(null)},colors=ButtonDefaults.buttonColors(blue,Color.White),contentPadding=PaddingValues(horizontal=12.dp)) {
                                    Text(if(prefs.contains("time:$id")) "Đọc tiếp" else "Đọc sách",fontFamily=face.current)
                                }
                                Action(if(saved) Icons.Default.Bookmark else Icons.Default.AddCircle,"Đánh dấu"){saved=prefs.toggleMark(id,current)}
                            }
                        }
                    }
                }
                Row {
                    listOf("Giới thiệu","D.S Chương").forEachIndexed { i,name ->
                        TextButton({showList=i==1},Modifier.weight(1f)) {
                            Text(name,fontFamily=face.current,color=if(showList==(i==1)) Color.White else gray)
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().background(panel).padding(vertical=13.dp)) {
                    listOf("$n" to "Chương",completed.size.toString() to "Đã đọc","$percent%" to "Tiến độ").forEach { (v,t) ->
                        Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally) { Text(v);Text(t,color=gray,fontSize=13.sp) }
                    }
                }
            }
            if(showList) itemsIndexed(book.chapters) { i,ch ->
                Row(Modifier.fillMaxWidth().clickable { read(i) }.padding(start=16.dp),verticalAlignment=Alignment.CenterVertically) {
                    Text(ch.title,Modifier.weight(1f).padding(vertical=16.dp),color=if(i==current) Color(0xff99d6ff) else Color.White)
                    // Chạm ✓ bỏ dấu chương này; giữ để bỏ từ chương này tới cuối sách.
                    if(i.toString() in completed) Icon(Icons.Default.Check,"Bỏ dấu đã đọc",
                        Modifier.combinedClickable(onLongClick={unreadFrom=i}) { unread(listOf(i)) }.padding(16.dp,12.dp))
                    else Spacer(Modifier.width(16.dp))
                }
            } else item {
                Text(book.desc.ifEmpty {"Chưa có giới thiệu."}.replace("\n","\n\n"),Modifier.padding(16.dp),fontSize=16.sp,lineHeight=22.72.sp)
            }
        }
        Row(Modifier.align(Alignment.BottomCenter).padding(18.dp,12.dp)
            .background(Color(0xff424242),RoundedCornerShape(38.dp)).padding(17.dp,4.dp,4.dp,4.dp),
            verticalAlignment=Alignment.CenterVertically) {
            Text(book.chapters[current].title,Modifier.weight(1f),maxLines=2,fontSize=14.sp,overflow=TextOverflow.Ellipsis)
            Button({read(null)},colors=ButtonDefaults.buttonColors(Color.Black,Color.White)){Text("Đọc",fontFamily=face.current)}
            Icon(Icons.Default.OfflinePin,"Đã có trên máy",Modifier.padding(12.dp),tint=gray)
        }
    }
}
