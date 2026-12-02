package com.redaddphone.app.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.redaddphone.app.ui.theme.NeonGreen
import com.redaddphone.app.ui.theme.TextMuted
import com.redaddphone.app.util.Permissions

private data class PermRow(val title: String, val why: String, val granted: Boolean, val grant: () -> Unit)

/** Live checklist of every special permission; refreshes while visible so returning from Settings updates it. */
@Composable
fun PermissionsPanel() {
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    RepeatWhileStarted(1_500) { tick++ }

    val notif = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }
    val activity = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }

    val rows = remember(tick) {
        listOf(
            PermRow("Usage access", "Reads screen time & unlocks", Permissions.usageAccess(ctx)) { ctx.startActivity(Permissions.usageIntent()) },
            PermRow("Accessibility service", "Detects app launches for limits & pause", Permissions.accessibility(ctx)) { ctx.startActivity(Permissions.accessibilityIntent()) },
            PermRow("Display over other apps", "Shows the block / breathing screen", Permissions.overlay(ctx)) { ctx.startActivity(Permissions.overlayIntent(ctx)) },
            PermRow("Physical activity", "Counts your steps", Permissions.activityRecognition(ctx)) { activity.launch(Manifest.permission.ACTIVITY_RECOGNITION) },
            PermRow("Notifications", "Timers and reminders", Permissions.notifications(ctx)) {
                if (Build.VERSION.SDK_INT >= 33) notif.launch(Manifest.permission.POST_NOTIFICATIONS)
            },
            PermRow("Do Not Disturb access", "Silences alerts in Focus mode", Permissions.dnd(ctx)) { ctx.startActivity(Permissions.dndIntent()) }
        )
    }

    GlassCard {
        SectionTitle("Permissions")
        Spacer(Modifier.height(8.dp))
        rows.forEach { r ->
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(r.title, fontWeight = FontWeight.Medium)
                    Text(r.why, fontSize = 12.sp, color = TextMuted)
                }
                if (r.granted) Icon(Icons.Rounded.CheckCircle, "Granted", tint = NeonGreen)
                else TextButton(onClick = r.grant) { Text("Grant", color = NeonGreen) }
            }
        }
    }
}
