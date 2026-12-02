package com.redaddphone.app.ui.block

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redaddphone.app.service.AppMonitorService
import com.redaddphone.app.ui.components.AppBackground
import com.redaddphone.app.ui.components.AppIcon
import com.redaddphone.app.ui.components.GlassCard
import com.redaddphone.app.ui.components.GlowButton
import com.redaddphone.app.ui.theme.Danger
import com.redaddphone.app.ui.theme.RedAddTheme
import com.redaddphone.app.ui.theme.TextMuted

/** Full-screen "time's up" screen. Back or the button sends the user to the home screen. */
class BlockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent.getStringExtra(AppMonitorService.EXTRA_PKG).orEmpty()
        val label = intent.getStringExtra(AppMonitorService.EXTRA_LABEL) ?: "this app"
        val limit = intent.getIntExtra(AppMonitorService.EXTRA_LIMIT_MIN, 0)
        setContent {
            RedAddTheme {
                BackHandler { goHome() }
                AppBackground {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GlassCard(glow = Danger) {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                if (pkg.isNotEmpty()) AppIcon(pkg, 56.dp)
                                Spacer(Modifier.height(12.dp))
                                Icon(Icons.Rounded.Lock, null, tint = Danger, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(8.dp))
                                Text("Time's up for $label", fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "You've used your $limit minute limit for today. Take a walk, drink some water, or come back tomorrow.",
                                    color = TextMuted, textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(20.dp))
                                GlowButton("Go to home screen", { goHome() }, Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }
        }
    }

    private fun goHome() {
        startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        finish()
    }
}
