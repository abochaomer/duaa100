package com.omerosman.duaa100.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.SpannableString
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.omerosman.duaa100.R
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.Dua
import com.omerosman.duaa100.data.Section
import java.io.File
import java.io.FileOutputStream

/** يرسم الدعاء كبطاقة زجاجية فوق الخلفية الطبيعية، جاهزة للمشاركة */
object ShareCard {
    private const val W = 1080
    private const val H = 1350

    private val GOLD = Color.parseColor("#F6C76B")
    private val QURAN = Color.parseColor("#BDF5CF")

    fun render(context: Context, dua: Dua, section: Section?, bg: BgSpec, tashkeel: Boolean): Bitmap {
        val res = context.resources
        val out = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val full = Rect(0, 0, W, H)

        // الخلفية
        BitmapFactory.decodeResource(res, bg.full)?.let { drawCover(c, it, full) }
        c.drawRect(0f, 0f, W.toFloat(), H.toFloat(), Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, H.toFloat(),
                intArrayOf(0x55000000, 0x22000000, 0x77000000),
                floatArrayOf(0f, 0.4f, 1f), Shader.TileMode.CLAMP,
            )
        })

        val amiri = ResourcesCompat.getFont(context, R.font.amiri_regular) ?: Typeface.SERIF
        val tajawal = ResourcesCompat.getFont(context, R.font.tajawal_bold) ?: Typeface.DEFAULT_BOLD
        val tajawalReg = ResourcesCompat.getFont(context, R.font.tajawal_regular) ?: Typeface.DEFAULT

        // نص الدعاء: نصغّر الخط حتى يدخل في البطاقة
        val cardX = 70f
        val cardW = W - 2 * cardX
        val pad = 64f
        val textW = (cardW - 2 * pad).toInt()
        val spanned = styled(displayText(dua.text, tashkeel))
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { typeface = amiri; color = Color.WHITE }
        var size = 60f
        var layout: StaticLayout
        while (true) {
            tp.textSize = size
            layout = StaticLayout.Builder.obtain(spanned, 0, spanned.length, tp, textW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setTextDirection(TextDirectionHeuristics.RTL)
                .setLineSpacing(0f, 1.3f)
                .setIncludePad(true)
                .build()
            if (layout.height <= 760 || size <= 30f) break
            size -= 3f
        }

        val headerH = 150f
        val refH = if (dua.ref.isNotBlank()) 70f else 0f
        val cardH = headerH + layout.height + refH + pad
        val cardY = ((H - 110f) - cardH) / 2f + 10f
        val rect = RectF(cardX, cardY, cardX + cardW, cardY + cardH)
        val path = Path().apply { addRoundRect(rect, 56f, 56f, Path.Direction.CW) }

        // الزجاج: نفس الخلفية مموهة داخل البطاقة
        c.save()
        c.clipPath(path)
        BitmapFactory.decodeResource(res, bg.blur)?.let { drawCover(c, it, full) }
        c.drawRect(rect, Paint().apply { color = Color.argb(80, 0, 0, 0) })
        c.drawRect(rect, Paint().apply {
            shader = LinearGradient(
                0f, rect.top, 0f, rect.bottom,
                Color.argb(46, 255, 255, 255), Color.argb(8, 255, 255, 255), Shader.TileMode.CLAMP,
            )
        })
        c.restore()
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(140, 255, 255, 255)
        })

        // الترويسة
        val cx = W / 2f
        val label = if (dua.isNumbered) "دعاء رقم ${Arabic.digits(dua.id)}" else "توسّل"
        c.drawText(label, cx, cardY + 78f, centered(tajawal, 40f, GOLD))
        section?.let { c.drawText(it.title, cx, cardY + 124f, centered(tajawalReg, 30f, Color.argb(190, 255, 255, 255))) }

        // النص
        c.save()
        c.translate(cardX + pad, cardY + headerH)
        layout.draw(c)
        c.restore()

        if (dua.ref.isNotBlank()) {
            c.drawText("سورة ${dua.ref}", cx, cardY + headerH + layout.height + 50f, centered(tajawalReg, 30f, QURAN))
        }

        // التذييل
        c.drawText("١٠٠ دعاء من الكتاب والسنة", cx, H - 60f, centered(tajawal, 34f, Color.argb(220, 255, 255, 255)))
        return out
    }

    /** يجهّز الصورة وطلب المشاركة (شغّلها خارج الخيط الرئيسي) */
    fun buildIntent(context: Context, dua: Dua, section: Section?, bg: BgSpec, tashkeel: Boolean): Intent {
        val bmp = render(context, dua, section, bg, tashkeel)
        val dir = File(context.cacheDir, "share").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, "dua_${dua.id}.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bmp.recycle()
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, DuaActions.shareText(dua, section))
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(send, "مشاركة الدعاء كصورة")
    }

    private fun centered(tf: Typeface, size: Float, color: Int) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = tf
        textSize = size
        this.color = color
        textAlign = Paint.Align.CENTER
    }

    private fun styled(text: String): SpannableString {
        val s = SpannableString(text)
        var i = 0
        while (true) {
            val open = text.indexOf('﴿', i)
            if (open < 0) break
            val close = text.indexOf('﴾', open).let { if (it < 0) text.length - 1 else it }
            s.setSpan(ForegroundColorSpan(GOLD), open, open + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (close > open + 1) s.setSpan(ForegroundColorSpan(QURAN), open + 1, close, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            if (text[close] == '﴾') s.setSpan(ForegroundColorSpan(GOLD), close, close + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            i = close + 1
        }
        return s
    }

    private fun drawCover(c: Canvas, b: Bitmap, dst: Rect) {
        val scale = maxOf(dst.width() / b.width.toFloat(), dst.height() / b.height.toFloat())
        val sw = (dst.width() / scale).toInt()
        val sh = (dst.height() / scale).toInt()
        val sx = (b.width - sw) / 2
        val sy = (b.height - sh) / 2
        c.drawBitmap(b, Rect(sx, sy, sx + sw, sy + sh), dst, Paint(Paint.FILTER_BITMAP_FLAG))
    }
}
