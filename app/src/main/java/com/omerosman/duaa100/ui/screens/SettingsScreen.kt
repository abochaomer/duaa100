package com.omerosman.duaa100.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.data.Settings
import com.omerosman.duaa100.reminder.ReminderScheduler
import com.omerosman.duaa100.ui.components.Backgrounds
import com.omerosman.duaa100.ui.components.DuaText
import com.omerosman.duaa100.ui.components.GlassCard
import com.omerosman.duaa100.ui.components.GlassTopBar
import com.omerosman.duaa100.ui.theme.Palette
import kotlinx.coroutines.launch

fun timeLabel(h: Int, m: Int): String {
    val h12 = if (h % 12 == 0) 12 else h % 12
    val period = when (h) {
        in 0..3 -> "ليلًا"
        in 4..11 -> "صباحًا"
        in 12..16 -> "ظهرًا"
        in 17..19 -> "مساءً"
        else -> "ليلًا"
    }
    return Arabic.digits("%d:%02d".format(h12, m)) + " " + period
}

@Composable
fun SettingsScreen(c: AppContainer, s: Settings, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var askReset by remember { mutableStateOf(false) }

    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        scope.launch {
            c.prefs.setReminder(granted)
            if (granted) ReminderScheduler.schedule(context, s.reminderHour, s.reminderMinute)
        }
    }

    fun enableReminder(on: Boolean) {
        if (!on) {
            scope.launch { c.prefs.setReminder(false) }
            ReminderScheduler.cancel(context)
            return
        }
        val needs = Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (needs) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            scope.launch { c.prefs.setReminder(true) }
            ReminderScheduler.schedule(context, s.reminderHour, s.reminderMinute)
        }
    }

    Column(Modifier.fillMaxSize()) {
        GlassTopBar(title = "الإعدادات", onBack = onBack)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomInset()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // ---------- الخلفية ----------
            SettingsCard(Icons.Rounded.Wallpaper, "الخلفية") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    item {
                        BgThumb(
                            thumb = Backgrounds.resolve("auto").thumb,
                            label = "تلقائي",
                            selected = s.background == "auto",
                            badge = true,
                        ) { scope.launch { c.prefs.setBackground("auto") } }
                    }
                    items(Backgrounds.all, key = { it.key }) { b ->
                        BgThumb(b.thumb, b.name, s.background == b.key) {
                            scope.launch { c.prefs.setBackground(b.key) }
                        }
                    }
                }
                Text(
                    "«تلقائي» يغيّر المنظر كل يوم.",
                    color = Palette.TextFaint,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            // ---------- القراءة ----------
            SettingsCard(Icons.Rounded.TextFields, "القراءة") {
                var font by remember(s.fontScale) { mutableFloatStateOf(s.fontScale) }
                var dim by remember(s.glassDim) { mutableFloatStateOf(s.glassDim) }
                Text("حجم الخط", color = Palette.Text, style = MaterialTheme.typography.bodyLarge)
                Slider(
                    value = font,
                    onValueChange = { font = it },
                    onValueChangeFinished = { scope.launch { c.prefs.setFontScale(font) } },
                    valueRange = 0.8f..1.8f,
                    colors = sliderColors(),
                )
                GlassCard(Modifier.fillMaxWidth(), extraDim = 0.05f) {
                    DuaText(
                        "اللَّهُمَّ إِنِّي أَسْأَلُكَ الهُدَى والتُّقَى، والعَفافَ والغِنَى",
                        fontSize = (22f * font).sp,
                        tashkeel = s.showTashkeel,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text("تعتيم البطاقات الزجاجية", color = Palette.Text, style = MaterialTheme.typography.bodyLarge)
                Slider(
                    value = dim,
                    onValueChange = { dim = it },
                    onValueChangeFinished = { scope.launch { c.prefs.setGlassDim(dim) } },
                    valueRange = 0.05f..0.7f,
                    colors = sliderColors(),
                )
                ToggleRow("إظهار التشكيل", s.showTashkeel) { v -> scope.launch { c.prefs.setShowTashkeel(v) } }
                ToggleRow("إظهار معاني الكلمات", s.showNotes) { v -> scope.launch { c.prefs.setShowNotes(v) } }
                ToggleRow("إبقاء الشاشة مضيئة أثناء القراءة", s.keepScreenOn) { v -> scope.launch { c.prefs.setKeepScreenOn(v) } }
                ToggleRow("الاهتزاز عند العدّ", s.haptics) { v -> scope.launch { c.prefs.setHaptics(v) } }
            }

            // ---------- التذكير ----------
            SettingsCard(Icons.Rounded.NotificationsActive, "تذكير دعاء اليوم") {
                ToggleRow("تذكير يومي بدعاء", s.reminder) { v -> enableReminder(v) }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            TimePickerDialog(context, { _, h, m ->
                                scope.launch {
                                    c.prefs.setReminderTime(h, m)
                                    if (s.reminder) ReminderScheduler.schedule(context, h, m)
                                }
                            }, s.reminderHour, s.reminderMinute, false).show()
                        }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Schedule, null, tint = Palette.TextDim)
                    Spacer(Modifier.width(10.dp))
                    Text("وقت التذكير", color = Palette.Text, modifier = Modifier.weight(1f))
                    Text(timeLabel(s.reminderHour, s.reminderMinute), color = Palette.Gold)
                }
                Text(
                    "يصلك إشعار لطيف بدعاء اليوم، ويمكن إيقافه في أي وقت.",
                    color = Palette.TextFaint,
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            // ---------- البيانات ----------
            SettingsCard(Icons.Rounded.RestartAlt, "التقدم") {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { askReset = true }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("تصفير تقدم القراءة", color = Palette.Text, modifier = Modifier.weight(1f))
                    Text("المفضلة لا تتأثر", color = Palette.TextFaint, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (askReset) {
        AlertDialog(
            onDismissRequest = { askReset = false },
            title = { Text("تصفير التقدم؟") },
            text = { Text("سيتم مسح علامات الأدعية المقروءة وموضع آخر قراءة. المفضلة تبقى كما هي.") },
            confirmButton = {
                TextButton(onClick = {
                    askReset = false
                    scope.launch { c.prefs.resetProgress() }
                }) { Text("تصفير") }
            },
            dismissButton = { TextButton(onClick = { askReset = false }) { Text("إلغاء") } },
        )
    }
}

@Composable
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = Palette.Gold,
    activeTrackColor = Palette.Gold,
    inactiveTrackColor = Color.White.copy(alpha = 0.2f),
)

@Composable
private fun SettingsCard(icon: ImageVector, title: String, content: @Composable ColumnScope.() -> Unit) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Palette.Gold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, color = Palette.Text, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = Palette.Text, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF2A1E05),
                checkedTrackColor = Palette.Gold,
                uncheckedThumbColor = Color.White.copy(alpha = 0.8f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.15f),
                uncheckedBorderColor = Color.White.copy(alpha = 0.3f),
            ),
        )
    }
}

@Composable
private fun BgThumb(thumb: Int, label: String, selected: Boolean, badge: Boolean = false, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(width = 78.dp, height = 136.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(
                    if (selected) BorderStroke(2.5.dp, Palette.Gold) else BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                    RoundedCornerShape(18.dp),
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Image(painterResource(thumb), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            if (badge) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            label,
            color = if (selected) Palette.Gold else Palette.TextDim,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
        )
    }
}
