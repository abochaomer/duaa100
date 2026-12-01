package com.omerosman.duaa100.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.Dua
import com.omerosman.duaa100.ui.theme.Amiri
import com.omerosman.duaa100.ui.theme.Palette
import com.omerosman.duaa100.ui.theme.Tajawal

/** يجهز نص الدعاء للعرض: فواصل الآيات وإخفاء التشكيل عند الطلب */
fun displayText(raw: String, tashkeel: Boolean): String {
    val t = raw.replace(" * ", " ۞ ")
    return if (tashkeel) t else Arabic.stripTashkeel(t)
}

/** الآيات القرآنية (بين ﴿ ﴾) تظهر بلون مميز */
fun styledDua(text: String): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        val open = text.indexOf('﴿', i)
        if (open < 0) {
            append(text.substring(i)); break
        }
        append(text.substring(i, open))
        val close = text.indexOf('﴾', open).let { if (it < 0) text.length - 1 else it }
        withStyle(SpanStyle(color = Palette.QuranOrnament)) { append('﴿') }
        withStyle(SpanStyle(color = Palette.Quran)) { append(text.substring(open + 1, close)) }
        if (close < text.length && text[close] == '﴾') {
            withStyle(SpanStyle(color = Palette.QuranOrnament)) { append('﴾') }
        }
        i = close + 1
    }
}

@Composable
fun DuaText(
    text: String,
    fontSize: TextUnit,
    tashkeel: Boolean,
    modifier: Modifier = Modifier,
    maxLines: Int = Int.MAX_VALUE,
    center: Boolean = text.length < 140,
) {
    val annotated = remember(text, tashkeel) { styledDua(displayText(text, tashkeel)) }
    Text(
        text = annotated,
        modifier = modifier,
        color = Palette.Text,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            fontFamily = Amiri,
            fontSize = fontSize,
            lineHeight = fontSize * 1.85f,
            textAlign = if (center) TextAlign.Center else TextAlign.Justify,
            textDirection = TextDirection.Rtl,
        ),
    )
}

/** رقم الدعاء داخل دائرة ذهبية */
@Composable
fun NumberBadge(dua: Dua, size: Dp = 40.dp) {
    Box(
        Modifier
            .size(size)
            .border(
                1.5.dp,
                Brush.linearGradient(listOf(Palette.GoldSoft, Palette.Gold.copy(alpha = 0.4f))),
                CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (dua.isNumbered) Arabic.digits(dua.id) else "✦",
            color = Palette.Gold,
            fontFamily = Tajawal,
            fontWeight = FontWeight.Bold,
            fontSize = if (dua.id >= 100) 13.sp else 15.sp,
        )
    }
}

fun sectionIcon(key: String): ImageVector = when (key) {
    "jannah" -> Icons.Rounded.Spa
    "maghfirah" -> Icons.Rounded.WaterDrop
    "hidayah" -> Icons.Rounded.Explore
    "khayr" -> Icons.Rounded.Public
    "family" -> Icons.Rounded.FamilyRestroom
    "deen" -> Icons.Rounded.AutoAwesome
    "dunya" -> Icons.Rounded.WbSunny
    "afiyah" -> Icons.Rounded.HealthAndSafety
    "isti3adha" -> Icons.Rounded.Shield
    "fitan" -> Icons.Rounded.GppGood
    "hifz" -> Icons.Rounded.Security
    else -> Icons.Rounded.VolunteerActivism
}

/** لون مميز لكل باب */
fun sectionColor(id: Int): Color = listOf(
    Color(0xFF9BE7C4), Color(0xFF8EC9FF), Color(0xFFFFD68A), Color(0xFFB9A8FF),
    Color(0xFFFFB3C7), Color(0xFFA6F0FF), Color(0xFFFFC59E), Color(0xFFC6F59B),
    Color(0xFFFF9F9F), Color(0xFFE2B6FF), Color(0xFF9FD8FF), Color(0xFFFFE7A6),
)[(id - 1).mod(12)]
