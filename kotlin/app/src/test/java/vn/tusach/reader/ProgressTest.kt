package vn.tusach.reader

import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressTest {
    @Test fun latestPositionKeepsHistory() {
        val local=Progress(2,.6f,30,0,setOf(0,1))
        val remote=Progress(4,.2f,45,0,setOf(2,3))
        val expected=remote.copy(read=setOf(0,1,2,3))
        assertEquals(expected, local.merge(remote))
        assertEquals(expected, remote.merge(local))
        assertEquals(expected, expected.merge(remote))
    }

    @Test fun resetClearsOlderReads() {
        val local=Progress(0,0f,60,60,emptySet())
        val remote=Progress(4,.9f,45,0,setOf(2,3))
        assertEquals(local,remote.merge(local))
        assertEquals(local,local.merge(remote))
    }

    @Test fun unreadSurvivesSync() {
        val server=Progress(5,.3f,40,0,setOf(1,2,3))
        val local=Progress(5,.3f,70,70,setOf(1))
        assertEquals(local,local.merge(server))
        assertEquals(local,server.merge(local))
    }

    @Test fun deletionOnAnotherDevice() {
        val local=Progress(3,.4f,50,0,setOf(1))
        assertEquals(true, deletedElsewhere(local,null,50))
        assertEquals(false, deletedElsewhere(local.copy(updated=70),null,50))
        assertEquals(false, deletedElsewhere(local,null,-1))
        assertEquals(false, deletedElsewhere(local,local,50))
        assertEquals(false, deletedElsewhere(null,null,50))
    }

    @Test fun speechSplitsAtSentences() {
        val text="Câu một dài. ".repeat(300)
        val parts=sentences(text,100)
        assertEquals(true, parts.all { it.length<=100 })
        assertEquals(true, parts.dropLast(1).all { it.endsWith(".") })
        assertEquals(text.replace(" ",""), parts.joinToString("").replace(" ",""))
    }

    @Test fun searchWithoutAccents() {
        assertEquals("bat doan cam", "Bát Đoạn Cẩm".foldAccents())
    }
}
