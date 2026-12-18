package com.ibrahim.focus

import android.content.Context
import org.json.JSONObject
import java.security.MessageDigest

/** تخزين إعدادات قفل التطبيقات وكلمة المرور. */
object Lk {
    fun p(c: Context) = c.getSharedPreferences("lk", 0)

    fun cfg(c: Context): JSONObject =
        try { JSONObject(p(c).getString("j", "{}") ?: "{}") } catch (e: Exception) { JSONObject() }

    fun save(c: Context, j: String) {
        try { p(c).edit().putString("j", JSONObject(j).toString()).apply() } catch (e: Exception) {}
    }

    fun hash(s: String): String =
        MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    /** غير المقفل مسموح. المقفل يُفتح بالوقت المشترى (end/t) أو بكلمة السر لمدة 10 دقائق. */
    fun allowed(c: Context, pkg: String): Boolean {
        val o = cfg(c)
        if (o.optString("h").isEmpty()) return true
        val a = o.optJSONArray("apps") ?: return true
        var locked = false
        for (i in 0 until a.length()) if (a.optString(i) == pkg) { locked = true; break }
        if (!locked) return true
        val now = System.currentTimeMillis()
        if (o.optLong("end") > now) {
            val t = o.optString("t")
            if (t == "*" || t == pkg) return true
        }
        return p(c).getLong("pw_$pkg", 0L) > now
    }
}
