package com.redaddphone.app.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.redaddphone.app.ui.components.*
import com.redaddphone.app.ui.theme.Cyan
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.TextMuted
import com.redaddphone.app.util.EcoMath
import com.redaddphone.app.util.formatDuration
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun ProfileStatsScreen(vm: ProfileViewModel = viewModel()) {
    val history by vm.history.collectAsStateWithLifecycle()
    val lifetimeEco by vm.lifetimeEco.collectAsStateWithLifecycle()

    val byDate = history.associateBy { it.date }
    val days = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
    val week = days.map { byDate[it.toString()] }
    val labels = days.map { it.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()).take(2) }

    val totalSteps = history.sumOf { it.steps.toLong() }
    val totalFocus = history.sumOf { it.focusMinutes }
    val totalCo2g = history.sumOf { EcoMath.co2SavedGrams(it.steps, it.cyclingKm) }
    val score = lifetimeEco + (totalSteps / 100).toInt() + totalFocus
    val level = 1 + score / 200
    val toNext = (score % 200) / 200f

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Profile & Stats", fontSize = 26.sp, fontWeight = FontWeight.Bold) }

        item {
            GlassCard(glow = NeonGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressRing(toNext, Modifier.size(96.dp), strokeWidth = 9.dp) {
                        Text("Lv $level", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Wellbeing score", color = TextMuted, fontSize = 12.sp)
                        Text("$score", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = NeonGreen)
                        Text("${200 - score % 200} points to level ${level + 1}", fontSize = 12.sp, color = TextMuted)
                    }
                }
            }
        }

        item {
            GlassCard(glow = Cyan) {
                SectionTitle("Screen time · last 7 days")
                Spacer(Modifier.height(10.dp))
                MiniBarChart(week.map { (it?.screenTimeMs ?: 0L) / 3_600_000f }, labels, Cyan)
                Spacer(Modifier.height(6.dp))
                val avg = week.map { it?.screenTimeMs ?: 0L }.average().toLong()
                Text("Daily average ${formatDuration(avg)}", fontSize = 12.sp, color = TextMuted)
            }
        }

        item {
            GlassCard(glow = NeonGreen) {
                SectionTitle("Steps · last 7 days")
                Spacer(Modifier.height(10.dp))
                MiniBarChart(week.map { (it?.steps ?: 0).toFloat() }, labels, NeonGreen)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Total steps", "%,d".format(totalSteps), NeonGreen, Modifier.weight(1f))
                StatTile("Eco points", "$lifetimeEco", NeonGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("CO₂ saved", if (totalCo2g >= 1000) "%.1f kg".format(totalCo2g / 1000) else "%.0f g".format(totalCo2g), Cyan, Modifier.weight(1f))
                StatTile("Focus time", formatDuration(totalFocus * 60_000L), Cyan, Modifier.weight(1f))
            }
        }

        item { PermissionsPanel() }

        item {
            Text(
                "RedAddPhone keeps all data on this device. The accessibility service only reads which app is open.",
                fontSize = 12.sp, color = TextMuted
            )
        }
    }
}
