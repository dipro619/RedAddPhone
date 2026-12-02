package com.redaddphone.app.ui.block

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redaddphone.app.service.AppMonitorService
import com.redaddphone.app.ui.components.AppBackground
import com.redaddphone.app.ui.components.GlowButton
import com.redaddphone.app.ui.theme.Cyan
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.RedAddTheme
import com.redaddphone.app.ui.theme.TextMuted
import kotlinx.coroutines.delay

/** 5-second breathing exercise shown before a flagged app opens. */
class MindfulPauseActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra(AppMonitorService.EXTRA_PKG).orEmpty()
        val label = intent.getStringExtra(AppMonitorService.EXTRA_LABEL) ?: "this app"
        setContent {
            RedAddTheme {
                var left by remember { mutableIntStateOf(5) }
                LaunchedEffect(Unit) { while (left > 0) { delay(1_000); left-- } }
                BackHandler { goHome() }

                val t = rememberInfiniteTransition(label = "breath")
                val scale by t.animateFloat(
                    0.55f, 1f,
                    infiniteRepeatable(tween(2_500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "scale"
                )

                AppBackground {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Take a breath", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Do you really want to open $label?", color = TextMuted, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(32.dp))
                        Box(Modifier.size(220.dp), contentAlignment = Alignment.Center) {
                            Canvas(Modifier.fillMaxSize()) {
                                val r = size.minDimension / 2f * scale
                                drawCircle(
                                    Brush.radialGradient(listOf(NeonGreen.copy(alpha = 0.55f), Cyan.copy(alpha = 0.15f), Color.Transparent), center, r * 1.3f),
                                    r * 1.3f, Offset(size.width / 2, size.height / 2)
                                )
                                drawCircle(Brush.radialGradient(listOf(Cyan, NeonGreen), center, r), r * 0.8f, Offset(size.width / 2, size.height / 2))
                            }
                            Text(if (left > 0) "$left" else "✓", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = Color(0xFF070B10))
                        }
                        Spacer(Modifier.height(20.dp))
                        Text(
                            when {
                                left > 2 -> "Breathe in…"
                                left > 0 -> "Breathe out…"
                                else -> "Choose with intention"
                            },
                            fontSize = 18.sp
                        )
                        Spacer(Modifier.height(32.dp))
                        GlowButton(
                            "Open $label", { proceed(pkg) }, Modifier.fillMaxWidth(), enabled = left == 0
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(onClick = { goHome() }, Modifier.fillMaxWidth()) { Text("Not now", color = NeonGreen) }
                    }
                }
            }
        }
    }

    private fun proceed(pkg: String) {
        AppMonitorService.allowPause(pkg, 5)
        finish() // the app is still right underneath
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
}
