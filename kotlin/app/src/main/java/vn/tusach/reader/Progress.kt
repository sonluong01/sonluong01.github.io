package vn.tusach.reader

import android.content.SharedPreferences

fun SharedPreferences.marks(id:String): Set<Int> {
    val old = if(getBoolean("mark:$id",false)) setOf(getInt(id,0)) else emptySet()
    return getStringSet("marks:$id",null)?.map { it.toInt() }?.toSet() ?: old
}

fun SharedPreferences.toggleMark(id:String, i:Int): Boolean {
    val set=marks(id).toMutableSet()
    if(!set.add(i)) set.remove(i)
    edit().putStringSet("marks:$id",set.map { it.toString() }.toSet()).remove("mark:$id").apply()
    return i in set
}

fun SharedPreferences.readChapters(id:String) = getStringSet("read:$id",emptySet()).orEmpty()
fun SharedPreferences.finish(id:String, i:Int) {
    edit().putStringSet("read:$id",readChapters(id)+i.toString()).apply()
}

/** Bỏ ✓ của [drop]. Đồng bộ trộn ✓ theo phép hợp, nên ghi `reset` = bây giờ để [Progress.merge] bỏ ✓ cũ của phía kia. */
fun SharedPreferences.unread(id:String, drop:Collection<Int>) {
    val now=System.currentTimeMillis()
    edit().putStringSet("read:$id",readChapters(id)-drop.map { it.toString() }.toSet())
        .putLong("reset:$id",now).putLong("time:$id",now).apply()
}

fun SharedPreferences.position(id:String,i:Int,ratio:Float) {
    val editor=edit().putString("last",id).putLong("time:$id",System.currentTimeMillis())
        .putInt(id,i).putFloat("ratio:$id",ratio)
    if(ratio>=.9f) editor.putStringSet("read:$id",readChapters(id)+i.toString())
    editor.apply()
}
