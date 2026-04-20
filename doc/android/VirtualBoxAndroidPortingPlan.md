# VirtualBox Android Porting Plan

## Scope

This document defines a first-pass technical blueprint for porting VirtualBox from a Windows-centric desktop application model to a native Android application package (`.apk`) with a Kotlin UI layer and a C++ native runtime layer.

The plan focuses on:

1. Mapping Windows-specific dependencies to Android equivalents.
2. Refactoring process entry points to Android lifecycle hooks.
3. Translating desktop interaction patterns to Android UX primitives.
4. Replacing host-virtualization assumptions with Android-capable abstraction seams.

## 1. API Mapping (Windows -> Android)

| Windows-specific area | Typical VirtualBox usage pattern | Android replacement | Notes |
|---|---|---|---|
| Win32 windowing (`HWND`, message loop, `CreateWindowEx`, `DispatchMessage`) | UI event pump and desktop window hierarchy | `Activity` + `Fragment` lifecycle, Jetpack Compose recomposition, `Handler`/`Looper` for thread-affine callbacks | Replace central message pump with lifecycle-aware state model. |
| `WinMain` startup contract | Process bootstrap and argument parsing | `MainActivity` (`onCreate` / `onStart` / `onResume`) + `Application` class | Android controls process startup. No direct `main` for UI entry. |
| Windows Registry (`RegOpenKeyEx`, `RegQueryValueEx`) | Persistent host config storage | Jetpack DataStore (preferences/proto), `SharedPreferences`, or app-private SQLite/Room | Map machine-global settings to app-sandbox storage. |
| NTFS/Win path conventions (`C:\...`, `\\?\`) | VM config and media path resolution | `Context.getFilesDir()`, Storage Access Framework URIs, app-specific external storage APIs | Avoid raw absolute host paths. Use `content://` where user-selected media is required. |
| Windows file APIs (`CreateFile`, overlapped I/O, security descriptors) | Device/media open and async I/O | POSIX APIs in NDK (`open`, `pread`, `pwrite`, `fcntl`, `epoll`) + Android scoped storage mediation | For user files, bridge Java URI streams to native FDs via `ParcelFileDescriptor`. |
| Windows threading (`CreateThread`, `CRITICAL_SECTION`, SRW locks, TLS APIs) | Worker pools and synchronization | `pthread`, `std::thread`, `std::mutex`, `std::condition_variable`, C11 atomics; Java `Executor` for framework tasks | Keep core runtime in portable IPRT abstractions where possible. |
| COM / XPCOM service activation on Windows builds | Component activation for frontend/backend seams | JNI bridge + Binder/Service only for Android-bound operations | Keep VM core native; expose narrow JNI surface. |
| Windows services / SCM integration | Background host services | Foreground Service / WorkManager (only if policy-compliant) | Must comply with Android background execution limits. |
| WMI/SetupAPI hardware discovery | Host capability probing | Android framework feature checks (`PackageManager`), `Build.SUPPORTED_ABIS`, vendor HAL/AIDL if available | Expect limited host introspection vs desktop Windows. |
| Hyper-V / WHP interfaces | Hardware virtualization backend access | Android Virtualization Framework (AVF), KVM/device backends where available, vendor HAL bridge | Requires capability gating and OEM/device validation. |

### Storage and configuration policy

- Keep VM metadata in app-private storage.
- For imported/exported media, use Storage Access Framework URIs and persist URI permissions.
- Add a storage adapter in native code that canonicalizes Java-provided FDs/URIs into internal I/O handles.

### Threading policy

- UI-affine operations remain on the Android main thread.
- Native engine runs on dedicated worker threads started from JNI.
- Use lifecycle cancellation (for example `LifecycleOwner` + coroutine scope) to avoid orphaned operations.

## 2. Lifecycle Refactoring

The desktop entry point should be split:

- **Android UI process entry:** `MainActivity.onCreate` initializes UI shell and loads JNI layer.
- **Engine startup:** called from `onStart` after runtime permission/state checks.
- **Foreground resume handling:** `onResume` rebinds UI state streams and telemetry/log sinks.
- **Pause/stop hooks:** propagate suspend hints to native runtime to reduce resource pressure.

Recommended mapping:

- `WinMain` argument parsing -> Intent extras + persisted app configuration.
- global singleton initialization -> `Application` scoped container.
- message pump startup -> Compose `setContent {}` and lifecycle observers.

## 3. GUI Transition Strategy

Desktop UI modules should be decomposed into Android screens:

- VM list/dashboard -> Compose `LazyColumn` screen.
- VM details/settings -> Navigation destination with tabs.
- Console controls -> Top App Bar actions + overflow menu.
- legacy menu bar -> Navigation Drawer + Top App Bar action items.

UX conversion guide:

| Desktop pattern | Android pattern |
|---|---|
| Menu bar (`File`, `Machine`, `Help`) | Navigation Drawer sections + Top App Bar menu |
| Multi-window dialogs | Modal bottom sheets / dialog destinations |
| Status bar indicators | Snackbar + persistent card/pill indicators |
| Toolbar buttons | `TopAppBar` actions + floating action button where appropriate |

## 4. Hardware Abstraction and Virtualization

A direct one-to-one replacement for Windows virtualization APIs is not guaranteed on Android devices.

Introduce a host virtualization abstraction layer:

- `IHostVirtProvider` interface in native core.
- Providers:
  - `HostVirtProviderWindows` (existing path)
  - `HostVirtProviderAndroidAvf` (new path)
  - `HostVirtProviderStub` (fallback/no-acceleration)

Android provider responsibilities:

- Discover virtualization support and required privilege level.
- Validate ABI/ISA compatibility (primarily ARM64 host constraints).
- Negotiate memory and CPU feature exposure conservatively.
- Fail closed with explicit capability error reporting.

## 5. Proposed Refactored Directory Structure

```text
src/VBox/Frontends/VirtualBox/
  android/
    settings.gradle.kts
    build.gradle.kts
    app/
      build.gradle.kts
      src/main/
        AndroidManifest.xml
        java/org/virtualbox/
          MainActivity.kt
          nativebridge/VBoxNativeBridge.kt
          ui/
            VBoxApp.kt
            screens/
              VmListScreen.kt
              VmDetailsScreen.kt
        cpp/
          CMakeLists.txt
          vbox_android_jni.cpp
          host/
            HostVirtProviderAndroidAvf.cpp
            HostStorageProviderAndroid.cpp
        res/
          values/strings.xml
          drawable/
          navigation/
```

## 6. Core Bootstrap Flow

1. `MainActivity` loads `libvbox-android.so`.
2. Activity creates a `VBoxNativeBridge` instance.
3. `onStart` calls `nativeStartEngine(configPath, cachePath)`.
4. Native bridge initializes core runtime and starts engine thread(s).
5. `onStop` calls `nativeStopEngine()`.
6. `onDestroy` calls `nativeShutdown()` for deterministic cleanup.

## 7. Risk Notes

- Android background execution and foreground-service policy can limit long-running VM tasks.
- Device/OEM virtualization capability is fragmented; comprehensive runtime gating is mandatory.
- Scoped storage changes assumptions for disk-image access workflows.
- Host USB passthrough and certain low-level device models may not be portable in first milestones.
