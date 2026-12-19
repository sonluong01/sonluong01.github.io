package vn.tusach.reader

import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.em
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.*
import java.text.Normalizer

data class Chapter(val title: String, val file: String)
data class Book(val id: String, val title: String, val author: String, val desc: String,
                val dir: String, val folder: String, val chapters: List<Chapter>)

fun String.foldAccents() = Normalizer.normalize(lowercase(), Normalizer.Form.NFD)
    .replace(Regex("\\p{M}+"), "").replace('đ', 'd')

fun AssetManager.read(path: String) = open(path).bufferedReader().use { it.readText() }

fun AssetManager.books(): List<Book> = buildList {
    fun walk(group: JSONObject, folder: String = "") {
        val entries = group.getJSONArray("items")
        repeat(entries.length()) { i ->
            val item = entries.getJSONObject(i)
            if (item.has("items")) walk(item, listOf(folder,item.optString("title")).filter { it.isNotEmpty() }.joinToString(" › ")) else {
                val dir = item.getString("dir")
                val toc = JSONObject(this@books.read("$dir/toc.json")).getJSONArray("chapters")
                add(Book(item.getString("id"), item.getString("title"), item.optString("author"),
                    item.optString("desc"), dir, folder, List(toc.length()) { n ->
                        val c = toc.getJSONObject(n)
                        Chapter(c.getString("title"), c.getString("file"))
                    }))
            }
        }
    }
    walk(JSONObject(this@books.read("library.json")))
}

data class Block(val text: AnnotatedString, val image: ByteArray? = null,
                 val aspect: Float = 1f, val caption: Boolean = false)

fun Block.bitmap() = image?.let {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(it, 0, it.size, opts)
    opts.inJustDecodeBounds = false
    opts.inSampleSize = 1
    while (maxOf(opts.outWidth, opts.outHeight) / opts.inSampleSize > 1800) opts.inSampleSize *= 2
    BitmapFactory.decodeByteArray(it, 0, it.size, opts)?.asImageBitmap()
}

fun parse(html: String): List<Block> = buildList {
    val root = Jsoup.parseBodyFragment(html).body()
    root.select("script,style").remove()
    var captionMode = false
    var line = AnnotatedString.Builder()
    fun flush() {
        if (line.length > 0) {
            val s = line.toAnnotatedString()
            if (s.isNotBlank()) add(Block(s, caption = captionMode))
            line = AnnotatedString.Builder()
        }
    }
    fun visit(node: Node, style: SpanStyle) {
        if (node is TextNode) {
            val text = node.text()
            if (line.length > 0 || text.isNotBlank()) line.withStyle(style) { append(text) }
            return
        }
        if (node !is Element) return
        val tag = node.tagName()
        val block = node.isBlock || tag == "img"
        if (block) flush()
        if (tag == "figcaption") captionMode = true
        when (tag) {
            "br" -> line.append("\n")
            "li" -> line.append(if (node.parent()?.tagName() == "ol") "${node.elementSiblingIndex()+1}. " else "• ")
            "img" -> {
                val bytes = runCatching { Base64.decode(node.attr("src").substringAfter(";base64,", ""), Base64.DEFAULT) }.getOrNull()
                if (bytes != null && bytes.isNotEmpty()) {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    if (bounds.outHeight > 0) add(Block(AnnotatedString(""), bytes, bounds.outWidth.toFloat()/bounds.outHeight))
                }
            }
        }
        val next = when (tag) {
            "b","strong","h3","h4" -> style.copy(fontWeight = FontWeight.Bold)
            "em","i","blockquote" -> style.copy(fontStyle = FontStyle.Italic)
            "u" -> style.copy(textDecoration = TextDecoration.Underline)
            "small","sup","sub" -> style.copy(fontSize = 0.75.em)
            else -> style
        }
        node.childNodes().forEach { visit(it, next) }
        if (block) flush()
        if (tag == "figcaption") captionMode = false
    }
    visit(root, SpanStyle())
}
