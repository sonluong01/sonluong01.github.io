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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun Panel(book: Book,index: Int,section: Int,opt: Options,saved: Boolean,speaking: Boolean,
          select: (Int)->Unit,jump: (Int)->Unit,action: (Int)->Unit) {
    Column(Modifier.fillMaxHeight(.647f).fillMaxWidth().background(panel)
        .pointerInput(Unit){detectTapGestures { }}.padding(horizontal=16.dp)) {
        Row(Modifier.height(48.dp),verticalAlignment=Alignment.CenterVertically) {
            listOf("Thông tin","Cài đặt").forEachIndexed { i,s ->
                val active = i==if(section==1) 1 else 0
                Column(Modifier.clickable { select(i) }.padding(start=if(i==0) 8.dp else 16.dp,end=16.dp)
                    .width(IntrinsicSize.Max)) {
                    Text(s,Modifier.padding(vertical=4.dp),fontFamily=FontFamily.SansSerif,
                        fontWeight=if(active) FontWeight.Medium else FontWeight.Light,fontSize=if(active) 18.5.sp else 16.5.sp)
                    HorizontalDivider(thickness=2.dp,color=if(active) Color(0xff757575) else Color.Transparent)
                }
            }
            Spacer(Modifier.weight(1f))
            IconButton({select(-1)}) { Icon(Icons.Default.ExpandMore,"Đóng",Modifier.size(28.dp),tint=gray) }
        }
        if (section==2) {
            LazyColumn(state=rememberLazyListState(index)) {
                itemsIndexed(book.chapters) { i,ch ->
                    Text("${i+1}. ${ch.title}",Modifier.fillMaxWidth().clickable { jump(i) }.padding(vertical=14.dp),
                        color=if(i==index) Color(0xff90caf9) else Color.White)
                }
            }
        } else Column(Modifier.verticalScroll(rememberScrollState())) {
            if (section==1) Settings(opt)
            else {
                val last=book.chapters.lastIndex
                var target by remember(index) { mutableFloatStateOf(index.toFloat()) }
                Column(Modifier.padding(2.dp,14.dp,6.dp,12.dp).fillMaxWidth()
                    .background(Color(0xff616161),RoundedCornerShape(16.dp)).padding(30.dp,8.dp),
                    horizontalAlignment=Alignment.CenterHorizontally) {
                    Text("${target.roundToInt()+1} / ${last+1}",fontSize=14.sp,lineHeight=21.sp,color=Color(0xffeeeeee))
                    Row(Modifier.height(40.dp),verticalAlignment=Alignment.CenterVertically) {
                        Icon(Icons.Default.ArrowLeft,"Chương trước",Modifier.size(32.dp).clickable(index>0){jump(index-1)}.padding(4.dp),
                            tint=if(index>0) Color.White else gray)
                        Box(Modifier.weight(1f).height(38.dp)
                            .pointerInput(last) {
                                detectTapGestures { jump((it.x/size.width*last).roundToInt().coerceIn(0,last)) }
                            }.pointerInput(last,index) {
                                detectHorizontalDragGestures(onDragEnd={jump(target.roundToInt())},onDragCancel={target=index.toFloat()}) { change,_ ->
                                    target=(change.position.x/size.width*last).coerceIn(0f,last.toFloat())
                                }
                            }) {
                            Canvas(Modifier.fillMaxSize()) {
                                drawLine(Color(0xffe0e0e0),Offset(0f,center.y),Offset(size.width,center.y),2.dp.toPx(),StrokeCap.Round)
                                drawCircle(blue,4.dp.toPx(),Offset(size.width*target/last.coerceAtLeast(1),center.y))
                            }
                        }
                        Icon(Icons.Default.ArrowRight,"Chương sau",Modifier.size(32.dp).clickable(index<last){jump(index+1)}.padding(4.dp),
                            tint=if(index<last) Color.White else gray)
                    }
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                        @Composable fun Tool(icon: ImageVector,title: String,click: ()->Unit) {
                            Column(Modifier.clickable(onClick=click),horizontalAlignment=Alignment.CenterHorizontally) {
                                Icon(icon,null,Modifier.size(29.dp))
                                Text(title,fontSize=11.sp,lineHeight=18.sp,maxLines=1)
                            }
                        }
                        Tool(Icons.Default.PlaylistPlay,"D.S Chương"){select(2)}
                        Tool(Icons.Outlined.BrightnessAuto,"Tự động"){action(0)}
                        Tool(if(saved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,"Đánh dấu"){action(1)}
                        Tool(if(speaking) Icons.Default.Stop else Icons.Outlined.Headphones,if(speaking) "Dừng" else "Nghe"){action(2)}
                    }
                }
                @Composable fun Entry(icon: ImageVector,title: String,onClick: (()->Unit)?=null) {
                    Row(Modifier.fillMaxWidth().heightIn(min=50.dp).then(if(onClick!=null) Modifier.clickable(onClick=onClick) else Modifier),
                        verticalAlignment=Alignment.CenterVertically) {
                        Icon(icon,null,Modifier.padding(horizontal=12.dp).size(24.dp),tint=gray)
                        Text(title,Modifier.padding(start=4.dp),fontSize=14.5.sp,fontWeight=FontWeight.Medium,
                            color=if(onClick==null) gray else Color.White)
                    }
                }
                Entry(Icons.Default.Refresh,"Tải lại nội dung"){action(3)}
                Entry(Icons.Outlined.DarkMode,"Sáng/Tối"){action(4)}
                Entry(Icons.Outlined.Book,"Thông tin sách"){action(5)}
                Entry(Icons.Outlined.CloudDownload,"Đã có trên máy")
                Entry(Icons.Outlined.LibraryBooks,"Tủ sách"){action(6)}
            }
        }
    }
}

@Composable fun Settings(opt: Options) {
    @Composable fun Label(title: String) {
        Text(title,Modifier.padding(vertical=10.dp),fontSize=16.sp,fontWeight=FontWeight.SemiBold)
    }
    Label("Chế độ đọc")
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        listOf("Lật trang","Cuộn dọc").forEachIndexed { i,name ->
            SegmentedButton(selected=opt.pages==(i==0),onClick={opt.pages=i==0;opt.save()},
                shape=SegmentedButtonDefaults.itemShape(i,2),
                icon={Icon(if(i==0) Icons.Outlined.ViewCarousel else Icons.Outlined.ViewDay,null,Modifier.size(18.dp))}) {
                Text(name,fontFamily=face.current)
            }
        }
    }
    Label("Cỡ chữ   ${opt.size}")
    Row(Modifier.fillMaxWidth().background(Color(0xff616161),RoundedCornerShape(16.dp)).padding(horizontal=12.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Text("A")
        Slider(opt.size.toFloat(),{opt.size=it.roundToInt();opt.save()},Modifier.weight(1f),valueRange=14f..40f,steps=25)
        Text("A",fontSize=33.sp)
    }
    Label(if(opt.night) "Màu nền ban đêm" else "Màu nền ban ngày")
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceAround) {
        papers.forEachIndexed { i,color ->
            val accent=Color(0xff03a9f4)
            Box(Modifier.size(28.dp).background(color,CircleShape).border(2.dp,if(i==opt.paper) accent else gray,CircleShape)
                .clickable { opt.pick(i) },contentAlignment=Alignment.Center) {
                if(i==opt.paper) Icon(Icons.Default.Check,null,Modifier.size(17.dp),tint=accent)
            }
        }
    }
    Label("Font chữ")
    listOf("Avenir Next","Hệ thống","Có chân","Đơn cách").forEachIndexed { i,title ->
        Row(Modifier.fillMaxWidth().background(if(opt.font==i) Color(0xff616161) else Color.Transparent,RoundedCornerShape(16.dp))
            .clickable {opt.font=i;opt.save()}.padding(16.dp,12.dp),verticalAlignment=Alignment.CenterVertically) {
            Text(title,Modifier.weight(1f),fontSize=16.sp,fontFamily=listOf(face.current,FontFamily.SansSerif,FontFamily.Serif,FontFamily.Monospace)[i])
            if(opt.font==i) Icon(Icons.Default.Check,null)
        }
    }
    Label("Giãn dòng   ${opt.spacing}%")
    Slider(opt.spacing.toFloat(),{opt.spacing=it.toInt();opt.save()},valueRange=120f..220f)
    Row(verticalAlignment=Alignment.CenterVertically) {
        Label("Độ sáng   ${if(opt.light<0) "theo máy" else "${opt.light}%"}")
        Spacer(Modifier.weight(1f))
        Text("Theo máy",fontSize=14.sp)
        Switch(opt.light<0,{opt.light=if(it) -1 else 60;opt.save()},Modifier.padding(start=8.dp))
    }
    if(opt.light>=0) Slider(opt.light.toFloat(),{opt.light=it.roundToInt();opt.save()},valueRange=5f..100f)
    Label("Nghe: tốc độ   ${opt.rate}%")
    Slider(opt.rate.toFloat(),{opt.rate=it.roundToInt();opt.save()},valueRange=50f..200f,steps=14)
    Label("Nghe: tông giọng   ${opt.pitch}%")
    Slider(opt.pitch.toFloat(),{opt.pitch=it.roundToInt();opt.save()},valueRange=50f..200f,steps=14)
    Label("Hẹn giờ tắt")
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
        listOf(0,15,30,45,60,90).forEach { m ->
            FilterChip(opt.timer==m,{opt.timer=m;opt.save()},{Text(if(m==0) "Không" else "$m'")})
        }
    }
}


@Composable fun ReaderSettings(prefs: SharedPreferences, back: ()->Unit) {
    val opt=remember { Options(prefs) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(56.dp),verticalAlignment=Alignment.CenterVertically) {
            Action(Icons.AutoMirrored.Filled.ArrowBack,"Quay lại",back)
            Text("Cài đặt",fontSize=19.sp)
        }
        Column(Modifier.weight(1f).fillMaxWidth().background(panel).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Text("Xem trước",fontSize=16.sp,fontWeight=FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Text("Nắng sớm xuyên qua tán lá, trải một màu vàng dịu lên trang sách.",
                Modifier.fillMaxWidth().background(papers[opt.paper],RoundedCornerShape(16.dp)).padding(16.dp),
                style=readerStyle(opt))
            Spacer(Modifier.height(8.dp))
            Settings(opt)
            Text("Thay đổi được lưu tự động và áp dụng cho tất cả sách.",fontSize=13.sp,color=Color.LightGray)
        }
    }
}
