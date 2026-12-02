package com.redaddphone.app.ui.focus

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.redaddphone.app.ui.theme.Danger
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.SurfaceDark
import com.redaddphone.app.ui.theme.TextMuted
import com.redaddphone.app.ui.theme.Warn
import com.redaddphone.app.util.InstalledApp
import com.redaddphone.app.util.Permissions
import com.redaddphone.app.util.formatDuration

@Composable
fun FocusLimitsScreen(vm: FocusViewModel = viewModel()) {
    val ctx = LocalContext.current
    val focus by FocusService.state.collectAsStateWithLifecycle()
    val limits by vm.limits.collectAsStateWithLifecycle()
    val usage by vm.usage.collectAsStateWithLifecycle()
    var showPicker by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }

    RepeatWhileStarted(15_000) { vm.refreshUsage(); tick++ }

    val a11yOk = remember(tick) { Permissions.accessibility(ctx) }
    val overlayOk = remember(tick) { Permissions.overlay(ctx) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Focus & Limits", fontSize = 26.sp, fontWeight = FontWeight.Bold) }

        // ---------- Pomodoro ----------
        item {
            GlassCard(glow = NeonGreen) {
                SectionTitle("Focus mode · Pomodoro")
                Spacer(Modifier.height(12.dp))
                val frac = if (focus.running && focus.totalSec > 0) 1f - focus.remainingSec / focus.totalSec.toFloat() else 0f
                ProgressRing(frac, Modifier.size(190.dp).align(Alignment.CenterHorizontally)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val secs = if (focus.running) focus.remainingSec else vm.workMin * 60
                        Text("%02d:%02d".format(secs / 60, secs % 60), fontSize = 36.sp, fontWeight = FontWeight.Bold)
                        Text(
                            when {
                                !focus.running -> "Ready"
                                focus.onBreak -> "Break"
                                else -> "Stay focused"
                            },
                            color = if (focus.onBreak) Cyan else NeonGreen, fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (!focus.running) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Focus", color = TextMuted)
                        Stepper("${vm.workMin} min", { vm.changeWork(-5) }, { vm.changeWork(5) })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Break", color = TextMuted)
                        Stepper("${vm.breakMin} min", { vm.changeBreak(-1) }, { vm.changeBreak(1) })
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Do Not Disturb while focusing")
                            Text("Needs Do Not Disturb access", fontSize = 12.sp, color = TextMuted)
                        }
                        GlowSwitch(vm.dnd) { on ->
                            if (on && !Permissions.dnd(ctx)) ctx.startActivity(Permissions.dndIntent())
                            else vm.updateDnd(on)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    GlowButton("Start focus", { vm.start() }, Modifier.fillMaxWidth())
                } else {
                    GlowButton("Stop", { vm.stop() }, Modifier.fillMaxWidth(), color = Danger)
                }
            }
        }

        // ---------- Setup warning ----------
        if (!a11yOk || !overlayOk) {
            item {
                GlassCard(glow = Warn) {
                    SectionTitle("Finish setup to enforce limits")
                    Text(
                        "App limits and the mindful pause need the accessibility service and permission to display over other apps.",
                        color = TextMuted, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!a11yOk) GlowButton("Accessibility", { ctx.startActivity(Permissions.accessibilityIntent()) }, color = Warn)
                        if (!overlayOk) GlowButton("Overlay", { ctx.startActivity(Permissions.overlayIntent(ctx)) }, color = Warn)
                    }
                }
            }
        }

        // ---------- Limits ----------
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    SectionTitle("App limits & mindful pause")
                    Text("Limit time or add a 5-second breathing pause", fontSize = 12.sp, color = TextMuted)
                }
                FilledTonalButton(onClick = { showPicker = true }) {
                    Icon(Icons.Rounded.Add, null); Spacer(Modifier.width(4.dp)); Text("Add app")
                }
            }
        }

        if (limits.isEmpty()) {
            item { Text("No apps yet. Add the apps that steal your time.", color = TextMuted, fontSize = 13.sp) }
        }

        items(limits, key = { it.packageName }) { l ->
            val used = usage[l.packageName] ?: 0L
            val over = l.dailyLimitMin > 0 && used >= l.dailyLimitMin * 60_000L
            GlassCard(glow = if (over) Danger else null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(l.packageName)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(l.label, fontWeight = FontWeight.Medium, maxLines = 1)
                        Text(
                            "Used ${formatDuration(used)}" + if (l.dailyLimitMin > 0) " of ${l.dailyLimitMin} min" else "",
                            fontSize = 12.sp, color = if (over) Danger else TextMuted
                        )
                    }
                    IconButton(onClick = { vm.remove(l) }) { Icon(Icons.Rounded.Delete, "Remove", tint = TextMuted) }
                }
                if (l.dailyLimitMin > 0) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (used / (l.dailyLimitMin * 60_000f)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp),
                        color = if (over) Danger else Cyan,
                        trackColor = Color.White.copy(alpha = 0.08f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily limit", color = TextMuted)
                    Stepper(
                        if (l.dailyLimitMin == 0) "No limit" else "${l.dailyLimitMin} min",
                        { vm.update(l.copy(dailyLimitMin = (l.dailyLimitMin - 15).coerceAtLeast(0))) },
                        { vm.update(l.copy(dailyLimitMin = (l.dailyLimitMin + 15).coerceAtMost(480))) }
                    )
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Mindful pause before opening", Modifier.weight(1f))
                    GlowSwitch(l.mindfulPause) { vm.update(l.copy(mindfulPause = it)) }
                }
            }
        }
    }

    if (showPicker) {
        val apps by produceState<List<InstalledApp>?>(null) { value = vm.installedApps() }
        AlertDialog(
            onDismissRequest = { showPicker = false },
            containerColor = SurfaceDark,
            title = { Text("Choose an app") },
            text = {
                val list = apps
                if (list == null) {
                    CircularProgressIndicator(color = NeonGreen)
                } else {
                    LazyColumn(Modifier.heightIn(max = 380.dp)) {
                        items(list, key = { it.packageName }) { a ->
                            Row(
                                Modifier.fillMaxWidth().clickable { vm.addApp(a); showPicker = false }.padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AppIcon(a.packageName, 36.dp)
                                Spacer(Modifier.width(12.dp))
                                Text(a.label, maxLines = 1)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel", color = NeonGreen) } }
        )
    }
}
