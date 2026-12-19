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

    @Test fun searchWithoutAccents() {
        assertEquals("bat doan cam", "Bát Đoạn Cẩm".foldAccents())
    }
}
