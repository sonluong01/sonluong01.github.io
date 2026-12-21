package vn.tusach.reader

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*
import org.json.*
import java.net.URL
import java.time.Instant
import javax.net.ssl.HttpsURLConnection

data class Progress(val chapter:Int,val ratio:Float,val updated:Long,val reset:Long,val read:Set<Int>) {
    fun merge(other:Progress):Progress {
        val last=if(updated>=other.updated) this else other
        return last.copy(reset=maxOf(reset,other.reset),
            read=read.filter { updated>=other.reset }.toSet()+other.read.filter { other.updated>=reset })
    }
    fun json()=JSONObject().put("chapter",chapter).put("ratio",ratio.toDouble())
        .put("updated_at",Instant.ofEpochMilli(updated).toString())
        .put("reset_at",if(reset==0L) JSONObject.NULL else Instant.ofEpochMilli(reset).toString())
        .put("read_chapters",JSONArray(read.sorted()))
}

/** Dòng từng có trên server (mốc [synced] của tài khoản này) nay mất, mà máy này không đọc thêm từ đó. */
fun deletedElsewhere(local:Progress?,server:Progress?,synced:Long)=
    server==null && local!=null && synced>=0 && local.updated<=synced

class HttpError(val code:Int):Exception("HTTP $code")

class Cloud(context:Context,private val prefs:SharedPreferences,private val books:List<Book>) {
    private val config=context.assets.read("config.js")
    private fun field(key:String)=Regex("(?m)^\\s*$key:\\s*'([^']*)'").find(config)?.groupValues?.get(1).orEmpty()
    private val session=context.getSharedPreferences("session-"+URL(field("url")).host,Context.MODE_PRIVATE)
    var email by mutableStateOf(session.getString("email","").orEmpty())
        private set
    var status by mutableStateOf("")
    var busy by mutableStateOf(false)
        private set
    var revision by mutableIntStateOf(0)
    private fun request(path:String,body:String?=null,token:String?=null):String {
        val connection=URL(field("url")+path).openConnection() as HttpsURLConnection
        return try {
            connection.instanceFollowRedirects=false
            connection.connectTimeout=9000
            connection.readTimeout=15000
            connection.setRequestProperty("apikey",field("anonKey"))
            if(token!=null) connection.setRequestProperty("Authorization","Bearer $token")
            if(body!=null) {
                connection.requestMethod="POST"
                connection.doOutput=true
                connection.setRequestProperty("Content-Type","application/json")
                connection.setRequestProperty("Prefer","resolution=merge-duplicates,return=minimal")
                connection.outputStream.use { it.write(body.toByteArray()) }
            }
            if(connection.responseCode !in 200..299) throw HttpError(connection.responseCode)
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally { connection.disconnect() }
    }
    fun logout() {
        if(busy) return
        session.edit().clear().apply()
        email=""
        status="Đã đăng xuất trên máy"
    }
    suspend fun sync(login:String="",password:String="") {
        if(busy || (login.isBlank() && email.isEmpty())) return
        busy=true
        status="Đang đồng bộ…"
        try {
            if(login.isNotBlank() || session.getLong("expires",0)<System.currentTimeMillis()/1000+60) {
                val grant=if(login.isNotBlank()) "password" else "refresh_token"
                val payload=if(login.isNotBlank()) JSONObject().put("email",login).put("password",password)
                    else JSONObject().put("refresh_token",session.getString("refresh",""))
                val data=try {
                    withContext(Dispatchers.IO) { JSONObject(request("/auth/v1/token?grant_type=$grant",payload.toString())) }
                } catch(e:HttpError) {
                    // Refresh token bị thu hồi (đổi mật khẩu, đăng xuất ở web…): thử lại mãi cũng vô ích.
                    if(login.isBlank() && e.code in 400..401) {
                        session.edit().clear().apply()
                        email=""
                        status="Phiên đăng nhập đã hết hạn. Hãy đăng nhập lại."
                        return
                    }
                    throw e
                }
                val user=data.getJSONObject("user")
                session.edit().putString("token",data.getString("access_token"))
                    .putString("refresh",data.getString("refresh_token")).putString("id",user.getString("id"))
                    .putString("email",user.getString("email")).putLong("expires",data.optLong("expires_at",
                        System.currentTimeMillis()/1000+data.getLong("expires_in"))).apply()
                email=user.getString("email")
            }
            val uid=session.getString("id","")!!
            val token=session.getString("token","")!!
            val path="/rest/v1/reading_progress"
            val remote=withContext(Dispatchers.IO) {
                val rows=JSONArray(request("$path?user_id=eq.$uid",token=token))
                (0 until rows.length()).associate { n ->
                    val row=rows.getJSONObject(n)
                    val read=row.getJSONArray("read_chapters")
                    row.getString("book_id") to Progress(row.getInt("chapter"),row.getDouble("ratio").toFloat(),
                        Instant.parse(row.getString("updated_at")).toEpochMilli(),
                        if(row.isNull("reset_at")) 0L else Instant.parse(row.getString("reset_at")).toEpochMilli(),
                        (0 until read.length()).map { read.getInt(it) }.toSet())
                }
            }
            val changed=JSONArray()
            val edit=prefs.edit()
            val synced=mutableMapOf<String,Long>()
            for(book in books) {
                val id=book.id
                val server=remote[id]
                if(server!=null && server.chapter !in book.chapters.indices) continue
                val local=if(prefs.contains("time:$id") && prefs.contains("ratio:$id"))
                    Progress(prefs.getInt(id,0),prefs.getFloat("ratio:$id",0f),prefs.getLong("time:$id",0),
                        prefs.getLong("reset:$id",0),prefs.readChapters(id).map { it.toInt() }.toSet()) else null
                // Dòng đã có trên server ở lần đồng bộ trước mà nay mất, và máy này không đọc thêm từ đó:
                // máy khác đã xoá cuốn này khỏi lịch sử. Xoá theo, đừng đẩy lên cho nó mọc lại.
                if(deletedElsewhere(local,server,prefs.getLong("synced:$uid:$id",-1))) {
                    listOf(id,"ratio:$id","time:$id","reset:$id","read:$id","synced:$uid:$id","row:$id","offset:$id")
                        .forEach { edit.remove(it) }
                    if(prefs.getString("last",null)==id) edit.remove("last")
                    continue
                }
                val merged=if(server==null) local ?: continue else local?.merge(server) ?: server
                synced[id]=merged.updated
                if(merged!=local) {
                    edit.putInt(id,merged.chapter).putFloat("ratio:$id",merged.ratio.coerceIn(0f,1f))
                        .putLong("time:$id",merged.updated).putLong("reset:$id",merged.reset)
                        .putStringSet("read:$id",merged.read.map { it.toString() }.toSet()).putString("last",id)
                }
                if(merged!=server) changed.put(merged.json().put("user_id",uid).put("book_id",id))
            }
            edit.apply()
            revision++
            if(changed.length()>0) withContext(Dispatchers.IO) { request(path,changed.toString(),token) }
            // Chỉ ghi mốc sau khi server đã nhận, nếu không cuốn chưa đẩy được sẽ bị coi là đã xoá.
            prefs.edit().apply { synced.forEach { (id,time) -> putLong("synced:$uid:$id",time) } }.apply()
            status="Đã đồng bộ tiến độ"
        } catch(e:CancellationException) {
            throw e
        } catch(_:Exception) {
            status=if(email.isEmpty()) "Không đăng nhập được. Kiểm tra tài khoản và kết nối."
                else "Chưa đồng bộ được. Tiến độ vẫn lưu trên máy."
        } finally { busy=false }
    }
}

@Composable fun Account(cloud:Cloud,scope:CoroutineScope) {
    var login by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
        Text("Đồng bộ tiến độ đọc",style=MaterialTheme.typography.titleLarge)
        if(cloud.email.isEmpty()) {
            Text("Đăng nhập bằng tài khoản trên web để đồng bộ tiến độ trên máy với tài khoản đó. Dấu trang và cài đặt lưu riêng.")
            OutlinedTextField(login,{login=it},Modifier.fillMaxWidth(),label={Text("Email")},singleLine=true)
            OutlinedTextField(password,{password=it},Modifier.fillMaxWidth(),label={Text("Mật khẩu")},
                visualTransformation=PasswordVisualTransformation(),singleLine=true)
            Button({ val pass=password; password="";scope.launch { cloud.sync(login.trim(),pass) } },
                enabled=!cloud.busy && login.isNotBlank() && password.isNotEmpty()) { Text("Đăng nhập") }
        } else {
            Text(cloud.email)
            Button({scope.launch { cloud.sync() }},enabled=!cloud.busy) { Text("Đồng bộ ngay") }
            TextButton({cloud.logout()},enabled=!cloud.busy) { Text("Đăng xuất") }
        }
        Text(cloud.status)
    }
}
