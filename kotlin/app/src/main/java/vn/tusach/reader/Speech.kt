package vn.tusach.reader

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.runtime.*

/** Cắt đoạn dài thành các phần ≤ [max] ký tự, ưu tiên ở cuối câu rồi mới tới khoảng trắng, để giọng đọc không ngắt giữa từ. */
fun sentences(text: String, max: Int = 2500): List<String> {
    val out = mutableListOf<String>()
    var rest = text
    while (rest.length > max) {
        val cut = rest.lastIndexOfAny(charArrayOf('.', '!', '?', '…', ';', '\n'), max - 1).takeIf { it >= max / 2 }
            ?: rest.lastIndexOf(' ', max - 1).takeIf { it > 0 } ?: (max - 1)
        out += rest.substring(0, cut + 1)
        rest = rest.substring(cut + 1).trimStart()
    }
    if (rest.isNotBlank()) out += rest
    return out
}

class Speech(private val context: Context) {
    private var engine: TextToSpeech? = null
    private val main = Handler(Looper.getMainLooper())
    var active by mutableStateOf(false)
        private set
    private var generation = 0

    fun stop() {
        generation++
        active=false
        engine?.stop()
        engine?.shutdown()
        engine=null
    }

    /** [done] chạy khi đọc hết ([true]) hoặc không phát được ([false]); không chạy khi bị [stop]. */
    fun read(rows: List<Block>, opt: Options, done: (Boolean)->Unit) {
        stop()
        val token=generation
        active=true
        val chunks=rows.asSequence().map { it.text.text }.filter { it.isNotBlank() }
            .flatMap { sentences(it) }.iterator()
        fun fail() {
            if(token!=generation) return
            Toast.makeText(context,"Không phát được. Hãy kiểm tra giọng tiếng Việt ngoại tuyến.",Toast.LENGTH_LONG).show()
            stop()
            done(false)
        }
        fun next() {
            if(token!=generation) return
            if(!chunks.hasNext()) { stop(); done(true); return }
            // Đọc lại mỗi đoạn để chỉnh tốc độ/tông giữa chừng có tác dụng ngay đoạn sau.
            engine?.setSpeechRate(opt.rate/100f)
            engine?.setPitch(opt.pitch/100f)
            if(engine?.speak(chunks.next(),TextToSpeech.QUEUE_ADD,null,"chapter")==TextToSpeech.ERROR) fail()
        }
        engine=TextToSpeech(context) { status ->
            main.post {
                if(token!=generation) return@post
                val tts=engine ?: return@post
                if(status!=TextToSpeech.SUCCESS) return@post fail()
                val voice=tts.voices?.firstOrNull { it.locale.language=="vi" && !it.isNetworkConnectionRequired &&
                    TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features } ?: return@post fail()
                if(tts.setVoice(voice)!=TextToSpeech.SUCCESS) return@post fail()
                tts.setOnUtteranceProgressListener(object: UtteranceProgressListener() {
                    override fun onStart(id: String) {}
                    override fun onDone(id: String) { main.post { next() } }
                    override fun onError(id: String) { main.post { fail() } }
                })
                next()
            }
        }
    }
}
