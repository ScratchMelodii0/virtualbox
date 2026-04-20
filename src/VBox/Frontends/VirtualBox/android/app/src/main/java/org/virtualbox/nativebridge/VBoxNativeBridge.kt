package org.virtualbox.nativebridge

import android.content.Context

/**
 * Thin JNI bridge for controlling native VirtualBox runtime.
 */
class VBoxNativeBridge {
    companion object {
        init {
            System.loadLibrary("vbox-android")
        }
    }

    private external fun nativeInitialize(dataDir: String)
    private external fun nativeStartEngine(configDir: String, cacheDir: String)
    private external fun nativeOnForeground()
    private external fun nativeOnBackground()
    private external fun nativeStopEngine()
    private external fun nativeShutdown()

    fun initialize(context: Context) {
        nativeInitialize(context.filesDir.absolutePath)
    }

    fun startEngine(configDir: String, cacheDir: String) {
        nativeStartEngine(configDir, cacheDir)
    }

    fun onForeground() {
        nativeOnForeground()
    }

    fun onBackground() {
        nativeOnBackground()
    }

    fun stopEngine() {
        nativeStopEngine()
    }

    fun shutdown() {
        nativeShutdown()
    }
}
