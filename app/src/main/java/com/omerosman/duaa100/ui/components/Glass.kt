package com.omerosman.duaa100.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.omerosman.duaa100.ui.theme.Palette
import kotlin.math.max
import kotlin.math.roundToInt

/** ما تحتاجه البطاقة الزجاجية لترسم الخلفية المموهة التي خلفها */
class Backdrop(val blur: ImageBitmap?, val rootSize: IntSize, val dim: Float)

val LocalBackdrop = compositionLocalOf { Backdrop(null, IntSize.Zero, 0.3f) }

/**
 * يرسم الخلفية الطبيعية على كامل الشاشة، ويوفر نسخة مموهة منها
 * لكل البطاقات الزجاجية (تمويه حقيقي يعمل على كل إصدارات أندرويد).
 */
@Composable
fun BackdropHost(bg: BgSpec, dim: Float, content: @Composable () -> Unit) {
    var size by remember { mutableStateOf(IntSize.Zero) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1630))
            .onSizeChanged { size = it }
    ) {
        Crossfade(targetState = bg, animationSpec = tween(700), label = "bg") { b ->
            Image(
                painter = painterResource(b.full),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
        // تظليل خفيف لتحسين وضوح النص
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.35f),
                        0.3f to Color.Black.copy(alpha = 0.05f),
                        1f to Color.Black.copy(alpha = 0.40f),
                    )
                )
        )
        val blur = ImageBitmap.imageResource(bg.blur)
        CompositionLocalProvider(LocalBackdrop provides Backdrop(blur, size, dim)) {
            content()
        }
    }
}

private fun DrawScope.drawBackdrop(bd: Backdrop, pos: Offset) {
    val img = bd.blur ?: return
    val rw = bd.rootSize.width.toFloat()
    val rh = bd.rootSize.height.toFloat()
    if (rw <= 0f || rh <= 0f || size.width <= 0f || size.height <= 0f) return
    val iw = img.width.toFloat()
    val ih = img.height.toFloat()
    val scale = max(rw / iw, rh / ih)
    val offX = (rw - iw * scale) / 2f
    val offY = (rh - ih * scale) / 2f
    val l = ((pos.x - offX) / scale).roundToInt().coerceIn(0, img.width - 1)
    val t = ((pos.y - offY) / scale).roundToInt().coerceIn(0, img.height - 1)
    val w = (size.width / scale).roundToInt().coerceIn(1, img.width - l)
    val h = (size.height / scale).roundToInt().coerceIn(1, img.height - t)
    drawImage(
        image = img,
        srcOffset = IntOffset(l, t),
        srcSize = IntSize(w, h),
        dstOffset = IntOffset.Zero,
        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
        filterQuality = FilterQuality.Medium,
    )
}

/** معدّل الزجاج: تمويه + تعتيم + لمعة + حافة مضيئة */
fun Modifier.glass(
    shape: Shape,
    bd: Backdrop,
    posProvider: () -> Offset,
    extraDim: Float = 0f,
): Modifier = this
    .clip(shape)
    .drawBehind {
        drawBackdrop(bd, posProvider())
        drawRect(Color.Black.copy(alpha = (bd.dim + extraDim).coerceIn(0f, 0.9f)))
        drawRect(
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.03f))
            )
        )
    }
    .border(
        1.dp,
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.28f),
            )
        ),
        shape,
    )

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    contentPadding: PaddingValues = PaddingValues(18.dp),
    extraDim: Float = 0f,
    onClick: (() -> Unit)? = null,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: @Composable ColumnScope.() -> Unit,
) {
    val bd = LocalBackdrop.current
    var pos by remember { mutableStateOf(Offset.Zero) }
    Column(
        modifier = modifier
            .onGloballyPositioned { pos = it.positionInRoot() }
            .glass(shape, bd, { pos }, extraDim)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(contentPadding),
        horizontalAlignment = horizontalAlignment,
        content = content,
    )
}

@Composable
fun GlassRow(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val bd = LocalBackdrop.current
    var pos by remember { mutableStateOf(Offset.Zero) }
    Row(
        modifier = modifier
            .onGloballyPositioned { pos = it.positionInRoot() }
            .glass(shape, bd, { pos })
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(contentPadding),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    size: Dp = 46.dp,
) {
    val bd = LocalBackdrop.current
    var pos by remember { mutableStateOf(Offset.Zero) }
    Box(
        modifier = modifier
            .size(size)
            .onGloballyPositioned { pos = it.positionInRoot() }
            .glass(CircleShape, bd, { pos })
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(size * 0.48f))
    }
}

/** شريط علوي شفاف: زر رجوع + عنوان + أزرار */
@Composable
fun GlassTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (onBack != null) {
            GlassIconButton(Icons.AutoMirrored.Rounded.ArrowBack, "رجوع", onBack)
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = Palette.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Palette.TextDim, maxLines = 1)
            }
        }
        actions()
    }
}
