# Yeraltı 3D

Native Android foundation for a camera-assisted 3D scanning workflow.

## Current version: 0.2.0

### Implemented
- Native Android application shell
- CameraX back-camera preview
- Runtime camera permission request
- Manual photo capture saved to the device gallery under `Pictures/Yeralti3D`
- Basic scan-session start/stop state and capture counter
- GitHub Actions workflow that builds a debug APK and uploads it as an artifact

### Not implemented yet
This is **not yet a complete 3D scanner**. The session button currently tracks the session state; it does not perform automatic capture or 3D reconstruction. Feature tracking, camera pose estimation, depth processing / photogrammetry, point-cloud or mesh generation, model preview, STL/OBJ export, Bluetooth device integration, and physical-device validation remain future work.

## Build

Open the repository in Android Studio, or run the **Android APK** workflow from the Actions tab. The workflow uses JDK 17 and Gradle 8.9, runs `gradle assembleDebug`, and uploads `app/build/outputs/apk/debug/app-debug.apk` as the `yeralti3d-debug-apk` artifact.

## Android details
- Application ID: `com.yeralti3d.app`
- Minimum Android: API 23
- Compile SDK: 35
- Version: 0.2.0 (versionCode 2)
- Camera library: AndroidX CameraX 1.4.2
