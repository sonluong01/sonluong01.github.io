package vn.tusach.reader

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.compose.runtime.*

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

    fun read(rows: List<Block>) {
        stop()
        val token=generation
        active=true
        val chunks=rows.asSequence().map { it.text.text }.filter { it.isNotBlank() }
            .flatMap { it.chunked(2500) }.iterator()
        fun fail() {
            if(token!=generation) return
            Toast.makeText(context,"Không phát được. Hãy kiểm tra giọng tiếng Việt ngoại tuyến.",Toast.LENGTH_LONG).show()
            stop()
        }
        fun next() {
            if(token!=generation) return
            if(!chunks.hasNext()) stop()
            else if(engine?.speak(chunks.next(),TextToSpeech.QUEUE_ADD,null,"chapter")==TextToSpeech.ERROR) fail()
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
