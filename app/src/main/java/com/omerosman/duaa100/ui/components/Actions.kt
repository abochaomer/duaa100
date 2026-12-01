package com.omerosman.duaa100.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import com.omerosman.duaa100.data.Dua
import com.omerosman.duaa100.data.Section
import java.util.Date

object DuaActions {
    const val PLAY_URL = "https://play.google.com/store/apps/details?id=com.omerosman.duaa100"

    fun shareText(dua: Dua, section: Section?): String = buildString {
        append(dua.text.replace(" * ", " ۞ "))
        if (dua.ref.isNotBlank()) append("\n[").append(dua.ref).append("]")
        append("\n\n")
        if (section != null) append("من باب: ").append(section.title).append("\n")
        append("تطبيق ١٠٠ دعاء من الكتاب والسنة")
    }

    fun copy(context: Context, dua: Dua, section: Section?) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("دعاء", shareText(dua, section)))
        // أندرويد ١٣ وما بعده يعرض تأكيد النسخ بنفسه
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(context, "تم نسخ الدعاء", Toast.LENGTH_SHORT).show()
    }

    fun share(context: Context, dua: Dua, section: Section?) = shareRaw(context, shareText(dua, section))

    fun shareApp(context: Context) = shareRaw(
        context,
        "تطبيق ١٠٠ دعاء من الكتاب والسنة الصحيحة، أدعية مبوبة بتصميم جميل:\n$PLAY_URL",
    )

    private fun shareRaw(context: Context, text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, "مشاركة عبر"))
    }

    fun hijriToday(): String = try {
        val loc = android.icu.util.ULocale("ar_SA@calendar=islamic-umalqura")
        val df = android.icu.text.DateFormat.getDateInstance(android.icu.text.DateFormat.FULL, loc)
        df.format(Date())
    } catch (e: Exception) {
        ""
    }
}
