package com.redaddphone.app

import android.Manifest
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.redaddphone.app.service.StepCounterService
import com.redaddphone.app.ui.RedAddRoot
import com.redaddphone.app.ui.theme.RedAddTheme
import com.redaddphone.app.util.Permissions

class MainActivity : ComponentActivity() {
    private val notifPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= 33 && !Permissions.notifications(this)) {
            notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        StepCounterService.startIfEnabled(this)
        setContent { RedAddTheme { RedAddRoot() } }
    }
}
