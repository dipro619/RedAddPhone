package com.redaddphone.app.ui.fitness

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.redaddphone.app.ui.components.*
import com.redaddphone.app.ui.theme.Bg
import com.redaddphone.app.ui.theme.Cyan
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.TextMuted
import com.redaddphone.app.ui.theme.Warn
import com.redaddphone.app.util.EcoMath
import com.redaddphone.app.util.Permissions

@Composable
fun FitnessEcoScreen(vm: FitnessViewModel = viewModel()) {
    val ctx = LocalContext.current
    val stats by vm.stats.collectAsStateWithLifecycle()
    val done by vm.doneToday.collectAsStateWithLifecycle()
    val lifetime by vm.lifetimeEco.collectAsStateWithLifecycle()

    val activityLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) vm.updateStepTracking(true)
    }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun askNotifications() {
        if (Build.VERSION.SDK_INT >= 33 && !Permissions.notifications(ctx)) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val goal = vm.stepGoal
    val walkKm = EcoMath.walkKm(stats.steps)
    val co2g = EcoMath.co2SavedGrams(stats.steps, stats.cyclingKm)
    val movePts = EcoMath.movePoints(stats.steps)
    val screenMin = (stats.screenTimeMs / 60_000).toInt()
    val debt = screenMin / 10                  // every 10 min of screen time = 1 point to "walk off"
    val net = movePts - debt

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Fitness & Eco", fontSize = 26.sp, fontWeight = FontWeight.Bold) }

        // ---------- Steps ----------
        item {
            GlassCard(glow = NeonGreen) {
                SectionTitle("Steps")
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    ProgressRing(stats.steps / goal.toFloat(), Modifier.size(130.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("%,d".format(stats.steps), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("of %,d".format(goal), fontSize = 12.sp, color = TextMuted)
                        }
                    }
                    Column {
                        Text("Daily goal", color = TextMuted, fontSize = 12.sp)
                        Stepper("%,d".format(goal), { vm.changeGoal(-500) }, { vm.changeGoal(500) })
                        Text("%.2f km walked".format(walkKm), fontSize = 13.sp, color = Cyan)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Track steps in background")
                        Text("Uses the hardware step counter", fontSize = 12.sp, color = TextMuted)
                    }
                    GlowSwitch(vm.stepTracking) { on ->
                        if (!on) vm.updateStepTracking(false)
                        else if (Permissions.activityRecognition(ctx)) vm.updateStepTracking(true)
                        else activityLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    }
                }
            }
        }

        // ---------- Screen-to-Move ----------
        item {
            GlassCard(glow = Cyan) {
                SectionTitle("Screen-to-Move challenge")
                Spacer(Modifier.height(6.dp))
                Text("Earn 1 move point per 100 steps. Every 10 minutes of screen time costs 1 point.", fontSize = 12.sp, color = TextMuted)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$movePts", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = NeonGreen)
                        Text("earned", fontSize = 12.sp, color = TextMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$debt", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Warn)
                        Text("screen cost", fontSize = 12.sp, color = TextMuted)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (net >= 0) "+$net" else "$net", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = if (net >= 0) NeonGreen else Warn)
                        Text("balance", fontSize = 12.sp, color = TextMuted)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    if (net >= 0) "You're moving more than you scroll. Nice!"
                    else "Walk about ${"%,d".format(-net * 100)} more steps to balance today's screen time.",
                    fontSize = 13.sp
                )
            }
        }

        // ---------- Carbon ----------
        item {
            GlassCard(glow = NeonGreen) {
                SectionTitle("Carbon footprint saver")
                Spacer(Modifier.height(6.dp))
                Text(
                    if (co2g >= 1000) "%.2f kg CO₂ saved".format(co2g / 1000) else "%.0f g CO₂ saved".format(co2g),
                    fontSize = 24.sp, fontWeight = FontWeight.Bold, color = NeonGreen
                )
                Text("vs. driving the same %.1f km (est. 192 g/km)".format(walkKm + stats.cyclingKm), fontSize = 12.sp, color = TextMuted)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cycled today: %.1f km".format(stats.cyclingKm), Modifier.weight(1f))
                    OutlinedButton(onClick = { vm.addCycling(1f) }) { Text("+1 km", color = Cyan) }
                    OutlinedButton(onClick = { vm.addCycling(5f) }) { Text("+5 km", color = Cyan) }
                }
            }
        }

        // ---------- Green challenges ----------
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Daily green challenges", Modifier.weight(1f))
                Text("${stats.ecoPoints} pts today · $lifetime total", fontSize = 12.sp, color = NeonGreen)
            }
        }
        items(EcoMath.challenges.size) { i ->
            val c = EcoMath.challenges[i]
            val checked = c.id in done
            GlassCard(glow = if (checked) NeonGreen else null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { vm.toggleChallenge(c, it) },
                        colors = CheckboxDefaults.colors(checkedColor = NeonGreen, checkmarkColor = Bg, uncheckedColor = TextMuted)
                    )
                    Text(c.title, Modifier.weight(1f))
                    Text("+${c.points}", color = NeonGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ---------- Reminders ----------
        item {
            GlassCard {
                SectionTitle("Healthy reminders")
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("20-20-20 eye break")
                        Text("Every 20 min: look 20 ft away for 20 s", fontSize = 12.sp, color = TextMuted)
                    }
                    GlowSwitch(vm.eyeReminder) { vm.setEye(it); if (it) askNotifications() }
                }
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Hydration reminder")
                        Text("Every 2 hours between 8:00 and 22:00", fontSize = 12.sp, color = TextMuted)
                    }
                    GlowSwitch(vm.hydration) { vm.updateHydration(it); if (it) askNotifications() }
                }
            }
        }
    }
}
