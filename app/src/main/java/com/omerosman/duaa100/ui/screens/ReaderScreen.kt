package com.omerosman.duaa100.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.Dua
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.ui.components.Backgrounds
import com.omerosman.duaa100.ui.components.DuaActions
import com.omerosman.duaa100.ui.components.ShareCard
import com.omerosman.duaa100.ui.components.DuaText
import com.omerosman.duaa100.ui.components.GlassCard
import com.omerosman.duaa100.ui.components.GlassIconButton
import com.omerosman.duaa100.ui.components.GlassRow
import com.omerosman.duaa100.ui.components.GlassTopBar
import com.omerosman.duaa100.ui.components.NumberBadge
import com.omerosman.duaa100.ui.theme.Amiri
import com.omerosman.duaa100.ui.theme.Palette
import com.omerosman.duaa100.ui.theme.Tajawal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun ReaderScreen(
    c: AppContainer,
    s: Settings,
    src: String,
    startId: Int,
    onBack: () -> Unit,
) {
    val book = c.repo.book
    var list by remember { mutableStateOf<List<Dua>?>(null) }
    LaunchedEffect(src) {
        list = when {
            // المفضلة: نأخذ نسخة ثابتة حتى لا تتحرك الصفحات عند الإزالة
            src == "fav" -> c.prefs.favorites.first().sorted().mapNotNull { book.dua(it) }.ifEmpty { book.duas }
            src.startsWith("s") -> book.duasOf(src.drop(1).toIntOrNull() ?: 1).ifEmpty { book.duas }
            else -> book.duas
        }
    }
    val l = list ?: return
    ReaderContent(c, s, l, l.indexOfFirst { it.id == startId }.coerceAtLeast(0), onBack)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReaderContent(
    c: AppContainer,
    s: Settings,
    list: List<Dua>,
    startIndex: Int,
    onBack: () -> Unit,
) {
    val book = c.repo.book
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pager = rememberPagerState(initialPage = startIndex) { list.size }
    val favs by c.prefs.favorites.collectAsState(initial = emptySet())
    val counters = remember { mutableStateMapOf<Int, Int>() }
    val current = list[pager.currentPage.coerceIn(0, list.lastIndex)]
    val section = book.section(current.section)

    // إبقاء الشاشة مضيئة أثناء القراءة
    val view = LocalView.current
    DisposableEffect(s.keepScreenOn) {
        view.keepScreenOn = s.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }
    // يُحسب الدعاء مقروءًا بعد بقائه على الشاشة لحظات
    LaunchedEffect(current.id) {
        delay(1500)
        c.prefs.markRead(current.id)
    }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar(
            title = section?.short.orEmpty(),
            subtitle = "${Arabic.digits(pager.currentPage + 1)} من ${Arabic.digits(list.size)}",
            onBack = onBack,
        ) {
            GlassIconButton(Icons.Rounded.TextDecrease, "تصغير الخط", {
                scope.launch { c.prefs.setFontScale(s.fontScale - 0.1f) }
            }, size = 42.dp)
            GlassIconButton(Icons.Rounded.TextIncrease, "تكبير الخط", {
                scope.launch { c.prefs.setFontScale(s.fontScale + 0.1f) }
            }, size = 42.dp)
        }

        HorizontalPager(
            state = pager,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 14.dp,
            key = { list[it].id },
        ) { page ->
            val d = list[page]
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
            ) {
                GlassCard(
                    Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    NumberBadge(d, 54.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        book.section(d.section)?.title.orEmpty(),
                        color = Palette.TextFaint,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                    )
                    Text("❖  ❖  ❖", color = Palette.Gold.copy(alpha = 0.6f), fontSize = 10.sp, modifier = Modifier.padding(top = 10.dp))
                    Spacer(Modifier.height(14.dp))
                    DuaText(
                        text = d.text,
                        fontSize = (25f * s.fontScale).sp,
                        tashkeel = s.showTashkeel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (d.ref.isNotBlank()) {
                        Spacer(Modifier.height(16.dp))
                        Chip("سورة ${d.ref}", Palette.Quran)
                    }
                }
                if (s.showNotes && d.note.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    GlassCard(Modifier.fillMaxWidth(), extraDim = 0.08f) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lightbulb, null, tint = Palette.Gold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("معاني الكلمات", color = Palette.Gold, style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            d.note,
                            color = Palette.TextDim,
                            fontFamily = Amiri,
                            fontSize = (17f * s.fontScale).sp,
                            lineHeight = (17f * s.fontScale * 1.7f).sp,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        // ---------- شريط الأدوات السفلي ----------
        GlassRow(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomInset(12.dp)),
            shape = RoundedCornerShape(30.dp),
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        ) {
            val isFav = current.id in favs
            IconButton(onClick = {
                if (s.haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                scope.launch { c.prefs.toggleFavorite(current.id) }
            }) {
                Icon(
                    if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFav) "إزالة من المفضلة" else "إضافة للمفضلة",
                    tint = if (isFav) Palette.Heart else Palette.Text,
                )
            }
            IconButton(onClick = { DuaActions.copy(context, current, section) }) {
                Icon(Icons.Rounded.ContentCopy, "نسخ", tint = Palette.Text)
            }
            IconButton(onClick = { DuaActions.share(context, current, section) }) {
                Icon(Icons.Rounded.Share, "مشاركة النص", tint = Palette.Text)
            }
            IconButton(onClick = {
                val d = current
                scope.launch {
                    runCatching {
                        val intent = withContext(Dispatchers.Default) {
                            ShareCard.buildIntent(context, d, section, Backgrounds.resolve(s.background), s.showTashkeel)
                        }
                        context.startActivity(intent)
                    }
                }
            }) {
                Icon(Icons.Rounded.Image, "مشاركة كصورة", tint = Palette.Text)
            }
            Spacer(Modifier.weight(1f))

            // عدّاد الترديد: اضغط للعد، واضغط مطولًا للتصفير
            val count = counters[current.id] ?: 0
            Row(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Palette.Gold)
                    .combinedClickable(
                        onClick = {
                            counters[current.id] = count + 1
                            if (s.haptics) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onLongClick = {
                            counters[current.id] = 0
                            if (s.haptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onClickLabel = "عدّ مرة",
                        onLongClickLabel = "تصفير العداد",
                    )
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("🤲", fontSize = 16.sp)
                AnimatedContent(
                    targetState = count,
                    transitionSpec = { (fadeIn(tween(150)) + scaleIn(tween(150))) togetherWith fadeOut(tween(100)) },
                    label = "counter",
                ) { n ->
                    Text(
                        if (n == 0) "ردِّد" else Arabic.digits(n),
                        color = Color(0xFF2A1E05),
                        fontFamily = Tajawal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                }
            }
            Box(Modifier.width(2.dp))
        }
    }
}
