package com.omerosman.duaa100.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.ui.Routes
import com.omerosman.duaa100.ui.components.GlassRow
import com.omerosman.duaa100.ui.components.GlassTopBar
import com.omerosman.duaa100.ui.components.sectionColor
import com.omerosman.duaa100.ui.components.sectionIcon
import com.omerosman.duaa100.ui.theme.Palette
import kotlinx.coroutines.launch

@Composable
fun SectionScreen(
    c: AppContainer,
    s: Settings,
    sectionId: Int,
    navigate: (String) -> Unit,
    onBack: () -> Unit,
) {
    val book = c.repo.book
    val section = book.section(sectionId) ?: return
    val list = book.duasOf(sectionId)
    val favs by c.prefs.favorites.collectAsState(initial = emptySet())
    val read by c.prefs.read.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize()) {
        GlassTopBar(title = section.short, subtitle = duaCount(list.size), onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomInset()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                GlassRow(
                    Modifier.fillMaxWidth(),
                    onClick = { list.firstOrNull()?.let { navigate(Routes.reader("s$sectionId", it.id)) } },
                ) {
                    Icon(sectionIcon(section.key), null, tint = sectionColor(section.id))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        section.title,
                        color = Palette.Text,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.AutoMirrored.Rounded.MenuBook, "ابدأ القراءة", tint = Palette.Gold)
                }
            }
            items(list, key = { it.id }) { dua ->
                DuaListCard(
                    dua = dua,
                    section = section,
                    settings = s,
                    isFavorite = dua.id in favs,
                    isRead = dua.id in read,
                    onToggleFavorite = { scope.launch { c.prefs.toggleFavorite(dua.id) } },
                    onClick = { navigate(Routes.reader("s$sectionId", dua.id)) },
                )
            }
        }
    }
}
