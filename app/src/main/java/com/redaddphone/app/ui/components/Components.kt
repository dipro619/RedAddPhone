package com.redaddphone.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.redaddphone.app.ui.theme.Bg
import com.redaddphone.app.ui.theme.Cyan
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Dark gradient backdrop with soft green / cyan glows. Provides white default content colour. */
@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Bg)) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(NeonGreen.copy(alpha = 0.16f), Color.Transparent), center = Offset(120f, 200f), radius = 900f)
            )
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(Cyan.copy(alpha = 0.12f), Color.Transparent), center = Offset(1000f, 1800f), radius = 1100f)
            )
        )
        CompositionLocalProvider(LocalContentColor provides Color.White) { content() }
    }
}

/** Glassmorphism card: translucent gradient fill + luminous border. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    glow: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.03f))))
            .border(1.dp, Brush.linearGradient(listOf((glow ?: Color.White).copy(alpha = 0.45f), Color.White.copy(alpha = 0.05f))), shape)
            .padding(16.dp),
        content = content
    )
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
}

@Composable
fun StatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier, glow = accent) {
        Text(label, fontSize = 12.sp, color = TextMuted)
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accent)
    }
}

@Composable
fun GlowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = NeonGreen,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Bg)
    ) { Text(text, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun Stepper(value: String, onMinus: () -> Unit, onPlus: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        FilledIconButton(
            onClick = onMinus,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Color.White)
        ) { Icon(Icons.Rounded.Remove, "Decrease") }
        Text(value, Modifier.widthIn(min = 80.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        FilledIconButton(
            onClick = onPlus,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = 0.10f), contentColor = Color.White)
        ) { Icon(Icons.Rounded.Add, "Increase") }
    }
}

@Composable
fun GlowSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = NeonGreen,
            checkedTrackColor = NeonGreen.copy(alpha = 0.35f),
            uncheckedThumbColor = TextMuted,
            uncheckedTrackColor = Color.White.copy(alpha = 0.08f)
        )
    )
}

/** Circular progress with a neon gradient and a soft glow underneath. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 12.dp,
    colors: List<Color> = listOf(NeonGreen, Cyan, NeonGreen),
    content: @Composable BoxScope.() -> Unit = {}
) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900), label = "ring")
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(strokeWidth)) {
            val sw = strokeWidth.toPx()
            drawArc(color = Color.White.copy(alpha = 0.08f), startAngle = -90f, sweepAngle = 360f, useCenter = false, style = Stroke(sw, cap = StrokeCap.Round))
            if (p > 0f) {
                drawArc(color = colors.first().copy(alpha = 0.18f), startAngle = -90f, sweepAngle = 360f * p, useCenter = false, style = Stroke(sw * 1.8f, cap = StrokeCap.Round))
                drawArc(brush = Brush.sweepGradient(colors), startAngle = -90f, sweepAngle = 360f * p, useCenter = false, style = Stroke(sw, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

/** The virtual tree. progress 0..1 controls trunk height, crown size and sparkle fruits. */
@Composable
fun TreeView(progress: Float, modifier: Modifier = Modifier) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(1200), label = "tree")
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val ground = h * 0.9f
        drawCircle(
            Brush.radialGradient(listOf(NeonGreen.copy(alpha = 0.22f), Color.Transparent), center = Offset(cx, h * 0.5f), radius = w * 0.55f),
            radius = w * 0.55f, center = Offset(cx, h * 0.5f)
        )
        drawOval(Color(0xFF16231D), Offset(cx - w * 0.32f, ground - h * 0.035f), Size(w * 0.64f, h * 0.07f))
        val trunkW = w * (0.05f + 0.05f * p)
        val trunkH = h * (0.12f + 0.38f * p)
        drawRoundRect(Color(0xFF8B5E3C), Offset(cx - trunkW / 2, ground - trunkH), Size(trunkW, trunkH), CornerRadius(trunkW / 2))
        val topY = ground - trunkH
        val crown = w * 0.34f * ((p - 0.08f) / 0.92f).coerceIn(0f, 1f)
        if (crown > 0f) {
            val leaf = Brush.radialGradient(listOf(NeonGreen, Color(0xFF1E9E63)), center = Offset(cx, topY), radius = crown * 1.5f)
            drawCircle(leaf, crown, Offset(cx, topY - crown * 0.35f))
            drawCircle(leaf, crown * 0.75f, Offset(cx - crown * 0.8f, topY + crown * 0.1f))
            drawCircle(leaf, crown * 0.75f, Offset(cx + crown * 0.8f, topY + crown * 0.1f))
        } else {
            drawCircle(NeonGreen, w * 0.035f, Offset(cx, topY))
        }
        if (p >= 0.999f) {
            for (i in 0 until 5) {
                drawCircle(
                    Cyan, w * 0.018f,
                    Offset(cx + (i - 2) * crown * 0.45f, topY - crown * 0.35f + ((i % 2) * 2 - 1) * crown * 0.3f)
                )
            }
        }
    }
}

@Composable
fun AppIcon(pkg: String, size: Dp = 40.dp) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(null, pkg) {
        value = withContext(Dispatchers.IO) {
            runCatching { ctx.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull()
        }
    }
    val shape = RoundedCornerShape(10.dp)
    val b = bmp
    if (b != null) {
        Image(b, null, Modifier.size(size).clip(shape))
    } else {
        Box(Modifier.size(size).clip(shape).background(Color.White.copy(alpha = 0.1f)))
    }
}

/** Runs [action] immediately and then every [periodMs] while the screen is at least STARTED. */
@Composable
fun RepeatWhileStarted(periodMs: Long, action: suspend () -> Unit) {
    val owner = LocalLifecycleOwner.current
    val latest by rememberUpdatedState(action)
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                latest()
                delay(periodMs)
            }
        }
    }
}

@Composable
fun MiniBarChart(
    values: List<Float>,
    labels: List<String>,
    color: Color,
    modifier: Modifier = Modifier
) {
    val max = (values.maxOrNull() ?: 0f).coerceAtLeast(0.0001f)
    Column(modifier) {
        Canvas(Modifier.fillMaxWidth().height(90.dp)) {
            val slot = size.width / values.size
            val barW = slot * 0.5f
            values.forEachIndexed { i, v ->
                val bh = (v / max) * size.height * 0.95f
                val left = i * slot + (slot - barW) / 2
                drawRoundRect(color.copy(alpha = 0.15f), Offset(left - 3f, size.height - bh - 3f), Size(barW + 6f, bh + 6f), CornerRadius(14f))
                drawRoundRect(color, Offset(left, size.height - bh), Size(barW, bh.coerceAtLeast(4f)), CornerRadius(10f))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            labels.forEach { Text(it, Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 11.sp, color = TextMuted) }
        }
    }
}
