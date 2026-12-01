package com.omerosman.duaa100.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.ui.Routes
import com.omerosman.duaa100.ui.components.GlassCard
import com.omerosman.duaa100.ui.components.GlassRow
import com.omerosman.duaa100.ui.components.GlassTopBar
import com.omerosman.duaa100.ui.theme.Palette
import com.omerosman.duaa100.ui.theme.Tajawal
import kotlinx.coroutines.launch

private val suggestions = listOf(
    "المغفرة", "الجنة", "الهم", "العافية", "الوالدين", "الذرية",
    "الرزق", "القبر", "الهدى", "الدين", "القلب", "الفتن",
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(c: AppContainer, s: Settings, navigate: (String) -> Unit, onBack: () -> Unit) {
    val book = c.repo.book
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query) { c.repo.search(query) }
    val favs by c.prefs.favorites.collectAsState(initial = emptySet())
    val read by c.prefs.read.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar(title = "البحث في الأدعية", onBack = onBack)
        GlassRow(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Icon(Icons.Rounded.Search, null, tint = Palette.Gold)
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f).padding(vertical = 12.dp)) {
                if (query.isEmpty()) {
                    Text("اكتب كلمة من الدعاء…", color = Palette.TextFaint, style = MaterialTheme.typography.bodyLarge)
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Palette.Text, fontFamily = Tajawal, fontSize = 17.sp),
                    cursorBrush = SolidColor(Palette.Gold),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focus),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(onClick = { query = "" }) {
                    Icon(Icons.Rounded.Close, "مسح", tint = Palette.TextDim)
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomInset()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (Arabic.normalize(query).length < 2) {
                item {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Text("اقتراحات", color = Palette.Text, style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            Modifier.padding(top = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            suggestions.forEach { w ->
                                GlassRow(
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                    onClick = { query = w },
                                ) { Text(w, color = Palette.GoldSoft, style = MaterialTheme.typography.labelLarge) }
                            }
                        }
                        Text(
                            "البحث لا يتأثر بالتشكيل ولا بالهمزات.",
                            color = Palette.TextFaint,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                    }
                }
            } else {
                item {
                    Text(
                        if (results.isEmpty()) "لا توجد نتائج" else "النتائج: ${duaCount(results.size)}",
                        color = Palette.TextDim,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                if (results.isEmpty()) {
                    item {
                        EmptyState(Icons.Rounded.SearchOff, "لا توجد نتائج مطابقة", "جرّب كلمة أقصر أو كلمة أخرى من الدعاء.")
                    }
                }
                items(results, key = { it.id }) { dua ->
                    DuaListCard(
                        dua = dua,
                        section = book.section(dua.section),
                        settings = s,
                        isFavorite = dua.id in favs,
                        isRead = dua.id in read,
                        onToggleFavorite = { scope.launch { c.prefs.toggleFavorite(dua.id) } },
                        onClick = { navigate(Routes.reader("all", dua.id)) },
                        showSection = true,
                    )
                }
            }
        }
    }
}
