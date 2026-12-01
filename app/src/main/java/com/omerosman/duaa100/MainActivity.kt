package com.omerosman.duaa100

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.omerosman.duaa100.ui.AppRoot
import com.omerosman.duaa100.ui.theme.DuaTheme

class MainActivity : ComponentActivity() {

    private val pendingDua = mutableStateOf<Int?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) pendingDua.value = duaFrom(intent)

        val container = (application as DuaApp).container
        setContent {
            DuaTheme {
                // التطبيق كله من اليمين لليسار مهما كانت لغة الجهاز
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    AppRoot(
                        container = container,
                        pendingDua = pendingDua.value,
                        onPendingConsumed = { pendingDua.value = null },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        duaFrom(intent)?.let { pendingDua.value = it }
    }

    private fun duaFrom(intent: Intent?): Int? =
        intent?.getIntExtra(EXTRA_DUA_ID, -1)?.takeIf { it > 0 }

    companion object {
        const val EXTRA_DUA_ID = "dua_id"
    }
}
