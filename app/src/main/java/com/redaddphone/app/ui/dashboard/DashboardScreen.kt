package com.redaddphone.app.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.redaddphone.app.service.FocusService
import com.redaddphone.app.ui.components.*
import com.redaddphone.app.ui.theme.Cyan
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.TextMuted
import com.redaddphone.app.ui.theme.Warn
import com.redaddphone.app.util.EcoMath
import com.redaddphone.app.util.formatDuration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(vm: DashboardViewModel = viewModel()) {
    val ctx = LocalContext.current
    val stats by vm.stats.collectAsStateWithLifecycle()
    val apps by vm.topApps.collectAsStateWithLifecycle()
    val hasUsage by vm.hasUsageAccess.collectAsStateWithLifecycle()
    val focus by FocusService.state.collectAsStateWithLifecycle()

    RepeatWhileStarted(30_000) { vm.refresh() }

    val progress = EcoMath.treeProgress(stats.steps, vm.stepGoal, stats.focusMinutes, stats.ecoPoints)
    val hour = LocalTime.now().hour
    val greeting = when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(greeting, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
                    color = TextMuted, fontSize = 14.sp
                )
            }
        }

        if (!hasUsage) {
            item {
                GlassCard(glow = Warn) {
                    SectionTitle("Usage access needed")
                    Spacer(Modifier.height(4.dp))
                    Text("Allow usage access so RedAddPhone can show your screen time and unlocks.", color = TextMuted, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    GlowButton("Grant access", { ctx.startActivity(vm.usageSettingsIntent()) }, color = Warn)
                }
            }
        }

        item {
            GlassCard(glow = NeonGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TreeView(progress, Modifier.size(150.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Your tree", color = TextMuted, fontSize = 12.sp)
                        Text(EcoMath.treeStage(progress), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = NeonGreen)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                            color = NeonGreen,
                            trackColor = Color.White.copy(alpha = 0.1f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text("${(progress * 100).toInt()}% grown today", fontSize = 13.sp)
                        Text("Walk, focus and go green to help it grow", fontSize = 12.sp, color = TextMuted)
                    }
                }
            }
        }

        if (focus.running) {
            item {
                GlassCard(glow = Cyan) {
                    Text(
                        (if (focus.onBreak) "Break" else "Focus") +
                            " · %02d:%02d left".format(focus.remainingSec / 60, focus.remainingSec % 60),
                        fontWeight = FontWeight.SemiBold, color = Cyan
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Screen time", formatDuration(stats.screenTimeMs), Cyan, Modifier.weight(1f))
                StatTile("Unlocks", stats.unlockCount.toString(), Warn, Modifier.weight(1f))
                StatTile("Steps", "%,d".format(stats.steps), NeonGreen, Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Eco points", stats.ecoPoints.toString(), NeonGreen, Modifier.weight(1f))
                val g = EcoMath.co2SavedGrams(stats.steps, stats.cyclingKm)
                StatTile("CO₂ saved", if (g >= 1000) "%.2f kg".format(g / 1000) else "%.0f g".format(g), Cyan, Modifier.weight(1f))
                StatTile("Focus", "${stats.focusMinutes}m", Cyan, Modifier.weight(1f))
            }
        }

        item {
            GlassCard {
                SectionTitle("Most used today")
                Spacer(Modifier.height(8.dp))
                if (apps.isEmpty()) {
                    Text(
                        if (hasUsage) "No app usage recorded yet." else "Grant usage access to see this list.",
                        color = TextMuted, fontSize = 13.sp
                    )
                }
            }
        }

        val top = apps.take(6)
        val maxMs = (top.firstOrNull()?.usageMs ?: 1L).toFloat()
        items(top, key = { it.packageName }) { app ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(app.packageName)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row {
                            Text(app.label, Modifier.weight(1f), maxLines = 1, fontWeight = FontWeight.Medium)
                            Text(formatDuration(app.usageMs), color = Cyan, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { app.usageMs / maxMs },
                            modifier = Modifier.fillMaxWidth().height(5.dp),
                            color = Cyan,
                            trackColor = Color.White.copy(alpha = 0.08f)
                        )
                    }
                }
            }
        }
    }
}
