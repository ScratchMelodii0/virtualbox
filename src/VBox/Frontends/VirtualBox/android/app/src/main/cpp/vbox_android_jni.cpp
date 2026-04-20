#include <jni.h>
#include <atomic>

namespace
{
    static std::atomic<bool> g_fEngineRunning{false};
}

extern "C" JNIEXPORT void JNICALL
Java_org_virtualbox_nativebridge_VBoxNativeBridge_nativeInitialize(JNIEnv *pEnv, jobject pThis,
                                                                   jstring jDataDir)
{
    (void)pEnv;
    (void)pThis;
    (void)jDataDir;

    /*
     * TODO: Wire to VirtualBox runtime initialization (IPRT + frontend service graph).
     * Keep Android-specific state initialization narrow and delegate the rest to shared C++ code.
     */
}

extern "C" JNIEXPORT void JNICALL
Java_org_virtualbox_nativebridge_VBoxNativeBridge_nativeStartEngine(JNIEnv *pEnv, jobject pThis,
                                                                    jstring jConfigDir, jstring jCacheDir)
{
    (void)pEnv;
    (void)pThis;
    (void)jConfigDir;
    (void)jCacheDir;

    g_fEngineRunning.store(true, std::memory_order_release);

    /* TODO: Start engine worker threads and host virtualization provider selection. */
}

extern "C" JNIEXPORT void JNICALL
Java_org_virtualbox_nativebridge_VBoxNativeBridge_nativeOnForeground(JNIEnv *pEnv, jobject pThis)
{
    (void)pEnv;
    (void)pThis;

    /* TODO: Resume UI-bound telemetry channels if needed. */
}

extern "C" JNIEXPORT void JNICALL
Java_org_virtualbox_nativebridge_VBoxNativeBridge_nativeOnBackground(JNIEnv *pEnv, jobject pThis)
{
    (void)pEnv;
    (void)pThis;

    /* TODO: Throttle/suspend non-critical host activity. */
}

extern "C" JNIEXPORT void JNICALL
Java_org_virtualbox_nativebridge_VBoxNativeBridge_nativeStopEngine(JNIEnv *pEnv, jobject pThis)
{
    (void)pEnv;
    (void)pThis;

    g_fEngineRunning.store(false, std::memory_order_release);

    /* TODO: Request orderly shutdown of engine worker threads. */
}

extern "C" JNIEXPORT void JNICALL
Java_org_virtualbox_nativebridge_VBoxNativeBridge_nativeShutdown(JNIEnv *pEnv, jobject pThis)
{
    (void)pEnv;
    (void)pThis;

    /* TODO: Final cleanup for native subsystem singletons. */
}
