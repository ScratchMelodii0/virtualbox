package org.virtualbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.virtualbox.nativebridge.VBoxNativeBridge

/**
 * Android entry activity for the VirtualBox frontend bootstrap.
 *
 * Lifecycle mapping:
 * - onCreate: UI + native library wiring.
 * - onStart: start native engine.
 * - onResume: notify foreground.
 */
class MainActivity : ComponentActivity() {
    private val nativeBridge: VBoxNativeBridge = VBoxNativeBridge()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        nativeBridge.initialize(applicationContext)

        setContent {
            VBoxAppShell()
        }
    }

    override fun onStart() {
        super.onStart()
        nativeBridge.startEngine(filesDir.absolutePath, cacheDir.absolutePath)
    }

    override fun onResume() {
        super.onResume()
        nativeBridge.onForeground()
    }

    override fun onPause() {
        nativeBridge.onBackground()
        super.onPause()
    }

    override fun onStop() {
        nativeBridge.stopEngine()
        super.onStop()
    }

    override fun onDestroy() {
        nativeBridge.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun VBoxAppShell() {
    MaterialTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(title = { Text("VirtualBox") })
            }
        ) {
            Text(text = "VirtualBox Android bootstrap initialized")
        }
    }
}
