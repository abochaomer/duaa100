package com.omerosman.duaa100.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.omerosman.duaa100.AppContainer
import com.omerosman.duaa100.BuildConfig
import com.omerosman.duaa100.data.Arabic
import com.omerosman.duaa100.ui.components.DuaActions
import com.omerosman.duaa100.ui.components.GlassCard
import com.omerosman.duaa100.ui.components.GlassRow
import com.omerosman.duaa100.ui.components.GlassTopBar
import com.omerosman.duaa100.ui.theme.Amiri
import com.omerosman.duaa100.ui.theme.Palette

@Composable
fun AboutScreen(c: AppContainer, onBack: () -> Unit) {
    val book = c.repo.book
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        GlassTopBar(title = "عن الكتاب والتطبيق", onBack = onBack)
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = bottomInset()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GlassCard(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.AutoMirrored.Rounded.MenuBook, null, tint = Palette.Gold, modifier = Modifier.size(36.dp))
                Spacer(Modifier.height(8.dp))
                Text(
                    book.title,
                    color = Palette.Text,
                    fontFamily = Amiri,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Text("جمع: ${book.author}", color = Palette.GoldSoft, style = MaterialTheme.typography.bodyLarge)
                Text("نشر: ${book.publisher}", color = Palette.TextDim, style = MaterialTheme.typography.bodyMedium)
                Text("حقوق الطبع والنشر لكل مسلم", color = Palette.TextFaint, style = MaterialTheme.typography.bodySmall)
            }

            GlassCard(Modifier.fillMaxWidth()) {
                Text("مقدمة الكتاب", color = Palette.Gold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    book.intro,
                    color = Palette.Text,
                    fontFamily = Amiri,
                    fontSize = 18.sp,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Justify,
                )
            }

            GlassCard(Modifier.fillMaxWidth()) {
                Text("في التطبيق", color = Palette.Gold, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                listOf(
                    "${Arabic.digits(100)} دعاء من الكتاب والسنة الصحيحة في ${Arabic.digits(11)} بابًا، مع باب التوسلات.",
                    "الآيات القرآنية مميزة بلون خاص مع اسم السورة ورقم الآية.",
                    "معاني الكلمات الغريبة كما وردت في الكتاب.",
                    "دعاء اليوم، والمفضلة، والبحث بدون تشكيل، وعدّاد للترديد.",
                    "مشاركة الدعاء نصًا أو صورةً جميلة، وعدّاد لأيام القراءة المتتالية.",
                    "تذكير يومي اختياري، وخلفيات طبيعية تتغير كل يوم.",
                    "يعمل بالكامل بدون إنترنت.",
                ).forEach {
                    Text("•  $it", color = Palette.TextDim, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 3.dp))
                }
            }

            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.PrivacyTip, null, tint = Palette.Quran, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("الخصوصية", color = Palette.Quran, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "التطبيق لا يجمع أي بيانات شخصية، ولا يحتاج إلى الإنترنت، ولا يحتوي على إعلانات. " +
                        "المفضلة وتقدم القراءة والإعدادات تُحفظ على جهازك فقط.",
                    color = Palette.TextDim,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ActionTile(Icons.Rounded.Share, "شارك التطبيق", Modifier.weight(1f)) {
                    DuaActions.shareApp(context)
                }
                ActionTile(Icons.Rounded.Star, "قيّم التطبيق", Modifier.weight(1f)) {
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(DuaActions.PLAY_URL)))
                    }
                }
            }

            GlassCard(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.Code, null, tint = Palette.GoldSoft, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(6.dp))
                Text("تصميم وتطوير: عمر عثمان", color = Palette.Text, style = MaterialTheme.typography.titleSmall)
                Text(
                    "الإصدار ${Arabic.digits(BuildConfig.VERSION_NAME)}",
                    color = Palette.TextFaint,
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    "الخطوط: أميري وتجوّل (رخصة الخطوط المفتوحة OFL)",
                    color = Palette.TextFaint,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }

            Text(
                book.closing,
                color = Palette.TextDim,
                fontFamily = Amiri,
                fontSize = 18.sp,
                lineHeight = 32.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun ActionTile(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    GlassRow(modifier, onClick = onClick) {
        Icon(icon, null, tint = Palette.Gold)
        Spacer(Modifier.width(8.dp))
        Text(label, color = Palette.Text, style = MaterialTheme.typography.labelLarge)
    }
}
