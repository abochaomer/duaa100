package com.omerosman.duaa100.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.Section
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.ui.Routes
import com.omerosman.duaa100.ui.components.DuaActions
import com.omerosman.duaa100.ui.components.DuaText
import com.omerosman.duaa100.ui.components.GlassCard
import com.omerosman.duaa100.ui.components.GlassIconButton
import com.omerosman.duaa100.ui.components.sectionColor
import com.omerosman.duaa100.ui.components.sectionIcon
import com.omerosman.duaa100.ui.theme.Amiri
import com.omerosman.duaa100.ui.theme.Palette
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HomeScreen(c: AppContainer, s: Settings, navigate: (String) -> Unit) {
    val book = c.repo.book
    val read by c.prefs.read.collectAsState(initial = emptySet())
    val last by c.prefs.lastRead.collectAsState(initial = 0)
    val streak by c.prefs.streak.collectAsState(initial = 0)
    val today = remember { book.duaOfDay(LocalDate.now().toEpochDay()) }
    val hijri = remember { DuaActions.hijriToday() }
    val greeting = remember {
        when (LocalTime.now().hour) {
            in 4..11 -> "صباح الخير والبركة"
            in 12..16 -> "طاب نهارك بذكر الله"
            else -> "مساء الخير والسكينة"
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = bottomInset()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ---------- الترويسة ----------
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(greeting, color = Palette.TextDim, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "١٠٠ دعاء",
                        color = Palette.Text,
                        fontFamily = Amiri,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                    )
                    Text("من الكتاب والسنة الصحيحة", color = Palette.GoldSoft, style = MaterialTheme.typography.bodyMedium)
                    if (hijri.isNotBlank()) {
                        Text(hijri, color = Palette.TextFaint, style = MaterialTheme.typography.labelMedium)
                    }
                }
                GlassIconButton(Icons.Rounded.Search, "بحث", { navigate(Routes.SEARCH) })
                Spacer(Modifier.width(8.dp))
                GlassIconButton(Icons.Rounded.Settings, "الإعدادات", { navigate(Routes.SETTINGS) })
            }
        }

        // ---------- دعاء اليوم ----------
        item(span = { GridItemSpan(maxLineSpan) }) {
            GlassCard(
                Modifier.fillMaxWidth(),
                onClick = { navigate(Routes.reader("all", today.id)) },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Chip("✦ دعاء اليوم ✦")
                Spacer(Modifier.height(12.dp))
                DuaText(
                    text = today.text,
                    fontSize = (22f * s.fontScale).sp,
                    tashkeel = s.showTashkeel,
                    maxLines = 6,
                    center = true,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    book.section(today.section)?.title.orEmpty(),
                    color = Palette.TextFaint,
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // ---------- التقدم ----------
        item(span = { GridItemSpan(maxLineSpan) }) {
            val total = book.duas.size
            val done = read.size.coerceAtMost(total)
            GlassCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("رحلتك مع الأدعية", color = Palette.Text, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "قرأت ${Arabic.digits(done)} من ${Arabic.digits(total)}",
                            color = Palette.TextDim,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        if (streak > 0) {
                            Spacer(Modifier.height(6.dp))
                            Chip("🔥 ${dayCount(streak)} على التوالي", Color(0xFFFFB27A))
                        }
                    }
                    if (last > 0) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Palette.Gold)
                                .clickable { navigate(Routes.reader("all", last)) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                "تابع القراءة",
                                color = Color(0xFF2A1E05),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { if (total == 0) 0f else done / total.toFloat() },
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                    color = Palette.Gold,
                    trackColor = Color.White.copy(alpha = 0.15f),
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
            }
        }

        // ---------- اختصارات ----------
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(Icons.Rounded.Favorite, "المفضلة", Palette.Heart, Modifier.weight(1f)) {
                    navigate(Routes.FAVORITES)
                }
                QuickAction(Icons.Rounded.Shuffle, "عشوائي", Palette.Quran, Modifier.weight(1f)) {
                    navigate(Routes.reader("all", book.duas.random().id))
                }
                QuickAction(Icons.AutoMirrored.Rounded.MenuBook, "اقرأ الكل", Palette.GoldSoft, Modifier.weight(1f)) {
                    navigate(Routes.reader("all", if (last > 0) last else 1))
                }
                QuickAction(Icons.Rounded.Info, "عن الكتاب", Color(0xFFB9D7FF), Modifier.weight(1f)) {
                    navigate(Routes.ABOUT)
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                "أبواب الأدعية",
                color = Palette.Text,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 6.dp, start = 4.dp),
            )
        }

        // ---------- الأبواب ----------
        items(book.sections, key = { it.id }) { sec ->
            val list = book.duasOf(sec.id)
            SectionTile(sec, list.size, list.count { it.id in read }) { navigate(Routes.section(sec.id)) }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                "﴿رَبَّنَا تَقَبَّلْ مِنَّا إِنَّكَ أَنْتَ السَّمِيعُ الْعَلِيمُ﴾",
                color = Palette.TextDim,
                fontFamily = Amiri,
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            )
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    GlassCard(
        modifier,
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 4.dp),
        onClick = onClick,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, color = Palette.Text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun SectionTile(sec: Section, count: Int, readCount: Int, onClick: () -> Unit) {
    val color = sectionColor(sec.id)
    GlassCard(
        Modifier.fillMaxWidth().heightIn(min = 150.dp),
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(sectionIcon(sec.key), null, tint = color, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(10.dp))
        Text(sec.short, color = Palette.Text, style = MaterialTheme.typography.titleMedium, maxLines = 2)
        Spacer(Modifier.height(2.dp))
        Text(duaCount(count), color = Palette.TextDim, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { if (count == 0) 0f else readCount / count.toFloat() },
            modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(50)),
            color = color,
            trackColor = Color.White.copy(alpha = 0.12f),
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
    }
}
