package com.omerosman.duaa100.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.ui.Routes
import com.omerosman.duaa100.ui.components.GlassTopBar
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(c: AppContainer, s: Settings, navigate: (String) -> Unit, onBack: () -> Unit) {
    val book = c.repo.book
    val favs by c.prefs.favorites.collectAsState(initial = null)
    val read by c.prefs.read.collectAsState(initial = emptySet())
    val scope = rememberCoroutineScope()
    val list = favs?.sorted()?.mapNotNull { book.dua(it) }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar(
            title = "المفضلة",
            subtitle = list?.let { if (it.isEmpty()) null else duaCount(it.size) },
            onBack = onBack,
        )
        if (list != null && list.isEmpty()) {
            EmptyState(
                Icons.Rounded.FavoriteBorder,
                "لا توجد أدعية مفضلة بعد",
                "اضغط على القلب بجانب أي دعاء ليظهر هنا، فترجع له بسرعة متى ما احتجته.",
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomInset()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(list.orEmpty(), key = { it.id }) { dua ->
                DuaListCard(
                    dua = dua,
                    section = book.section(dua.section),
                    settings = s,
                    isFavorite = true,
                    isRead = dua.id in read,
                    onToggleFavorite = { scope.launch { c.prefs.toggleFavorite(dua.id) } },
                    onClick = { navigate(Routes.reader("fav", dua.id)) },
                    showSection = true,
                )
            }
        }
    }
}
