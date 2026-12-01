package com.omerosman.duaa100.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.Dua
import com.omerosman.duaa100.data.Section
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.ui.components.DuaText
import com.omerosman.duaa100.ui.components.GlassCard
import com.omerosman.duaa100.ui.components.NumberBadge
import com.omerosman.duaa100.ui.components.sectionColor
import com.omerosman.duaa100.ui.theme.Palette

@Composable
fun bottomInset(extra: Dp = 24.dp): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + extra

/** صيغة العدد بالعربي: دعاء واحد، دعاءان، ٣ أدعية، ١٧ دعاءً */
fun duaCount(n: Int): String = when {
    n == 1 -> "دعاء واحد"
    n == 2 -> "دعاءان"
    n in 3..10 -> "${Arabic.digits(n)} أدعية"
    else -> "${Arabic.digits(n)} دعاءً"
}

/** يوم واحد، يومان، ٣ أيام، ١١ يومًا */
fun dayCount(n: Int): String = when {
    n == 1 -> "يوم واحد"
    n == 2 -> "يومان"
    n in 3..10 -> "${Arabic.digits(n)} أيام"
    else -> "${Arabic.digits(n)} يومًا"
}

@Composable
fun Chip(text: String, color: Color = Palette.Gold) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
    }
}

/** بطاقة دعاء في القوائم (الأبواب، المفضلة، البحث) */
@Composable
fun DuaListCard(
    dua: Dua,
    section: Section?,
    settings: Settings,
    isFavorite: Boolean,
    isRead: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    showSection: Boolean = false,
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            NumberBadge(dua, 38.dp)
            Spacer(Modifier.width(10.dp))
            Row(
                Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showSection && section != null) Chip(section.short, sectionColor(section.id))
                if (dua.hasQuran) Chip("من القرآن", Palette.Quran)
                if (isRead) Text("✓", color = Palette.TextFaint, fontSize = 14.sp)
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) "إزالة من المفضلة" else "إضافة للمفضلة",
                    tint = if (isFavorite) Palette.Heart else Palette.TextDim,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Column(Modifier.padding(end = 8.dp)) {
            DuaText(
                text = dua.text,
                fontSize = (20f * settings.fontScale).sp,
                tashkeel = settings.showTashkeel,
                maxLines = 7,
                center = false,
            )
        }
    }
}

@Composable
fun EmptyState(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, body: String) {
    GlassCard(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Palette.Gold, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.Text)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Palette.TextDim)
    }
}
