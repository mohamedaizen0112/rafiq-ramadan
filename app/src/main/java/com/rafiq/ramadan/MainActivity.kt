package com.rafiq.ramadan

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.rafiq.ramadan.ui.RafiqApp

class MainActivity : ComponentActivity() {

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { Content.load(this) } catch (t: Throwable) { }
        try { Notifier.ensureChannel(this) } catch (t: Throwable) { }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        val store = Store(this)
        try { Notifier.scheduleNext(this, store, 8) } catch (t: Throwable) { }

        setContent {
            RafiqApp(store = store)
        }
    }

    override fun onResume() {
        super.onResume()
        try { Notifier.scheduleNext(this, Store(this), 8) } catch (t: Throwable) { }
    }
}
