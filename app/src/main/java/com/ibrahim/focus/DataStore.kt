package com.ibrahim.focus

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

/** حفظ بيانات التطبيق في ملف JSON داخل مجلد التطبيق (كتابة آمنة + نسخة احتياطية تلقائية). */
object DataStore {
    private const val MAIN = "ibf_data.json"
    private const val BAK = "ibf_data.bak"
    private const val TMP = "ibf_data.tmp"

    private fun file(c: Context, n: String) = File(c.filesDir, n)

    /** يكتب في ملف مؤقت ثم يستبدل الأصلي، فلا يتلف الملف لو أُغلق التطبيق أثناء الكتابة. */
    @Synchronized
    fun save(c: Context, json: String): Boolean {
        return try {
            JSONObject(json) // يرفض أي نص تالف
            val tmp = file(c, TMP)
            FileOutputStream(tmp).use { it.write(json.toByteArray(Charsets.UTF_8)); it.fd.sync() }
            val main = file(c, MAIN)
            if (main.exists()) {
                try { main.copyTo(file(c, BAK), overwrite = true) } catch (e: Exception) {}
            }
            tmp.renameTo(main) || (main.delete() && tmp.renameTo(main))
        } catch (e: Exception) { false }
    }

    /** يقرأ الملف الأساسي، وإن كان تالفًا أو مفقودًا يقرأ النسخة الاحتياطية. فارغ = لا بيانات. */
    @Synchronized
    fun load(c: Context): String {
        for (n in listOf(MAIN, BAK)) {
            try {
                val f = file(c, n)
                if (f.exists()) {
                    val s = f.readText(Charsets.UTF_8)
                    JSONObject(s)
                    return s
                }
            } catch (e: Exception) {}
        }
        return ""
    }

    @Synchronized
    fun clear(c: Context) {
        for (n in listOf(MAIN, BAK, TMP)) { try { file(c, n).delete() } catch (e: Exception) {} }
    }

    /** نسخة ظاهرة للمستخدم: مجلد التنزيلات/IbrahimFocus (أندرويد 10+)، وإلا مجلد التطبيق الخارجي. */
    fun export(c: Context, json: String, name: String): String {
        return try {
            if (Build.VERSION.SDK_INT >= 29) {
                val v = ContentValues()
                v.put(MediaStore.Downloads.DISPLAY_NAME, name)
                v.put(MediaStore.Downloads.MIME_TYPE, "application/json")
                v.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/IbrahimFocus")
                val uri = c.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: return ""
                val out = c.contentResolver.openOutputStream(uri) ?: return ""
                out.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                "Download/IbrahimFocus/$name"
            } else {
                val dir = c.getExternalFilesDir(null) ?: c.filesDir
                val f = File(dir, name)
                f.writeText(json, Charsets.UTF_8)
                f.absolutePath
            }
        } catch (e: Exception) { "" }
    }
}
