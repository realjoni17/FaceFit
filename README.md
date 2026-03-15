# FaceFit AR – Real-Time Face Filter Android Application

## Overview

FaceFit AR is a high-performance native Android application that applies real-time face filters using Google ML Kit facial detection and landmark tracking, built entirely with **Kotlin + Jetpack Compose**.

---

## ScreenShots
|           Screen 1             |         Screen 2          |         Screen 3          |
|:------------------------------:|:------------------------------:|:-----------------------------:|
| <img src = "/assets/pic1.jpg"> | <img src = "/assets/pic2.jpg"> | <img src = "assets/pic3.jpg"> |


## Architecture

```
MVVM + Hilt Dependency Injection

┌────────────────────────────────────────────────────────┐
│                     UI Layer                           │
│  SplashScreen → AuthScreen → CameraScreen             │
│  Jetpack Compose + Navigation + Compose Canvas         │
├────────────────────────────────────────────────────────┤
│                  ViewModel Layer                       │
│  AuthViewModel         CameraViewModel                │
│  (authState/uiState)   (faces/filter/capture state)   │
├────────────────────────────────────────────────────────┤
│                 Repository Layer                       │
│  AuthRepository        FilterRepository               │
│  (Firebase Auth)       (ML Kit + Firestore)           │
├────────────────────────────────────────────────────────┤
│              Infrastructure / Utils                    │
│  FaceDetectionAnalyzer   ImageCaptureHelper           │
│  (CameraX Analyzer)      (MediaStore saving)          │
└────────────────────────────────────────────────────────┘
```

---

## Technology Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 1.9 |
| UI | Jetpack Compose (BOM 2024.02) |
| Camera | CameraX 1.3.1 |
| Face Detection | Google ML Kit Face Detection |
| Authentication | Firebase Auth (Email/Password) |
| Database | Firebase Firestore |
| DI | Hilt (Dagger) |
| Navigation | Jetpack Navigation Compose |
| Permissions | Accompanist Permissions |
| Architecture | MVVM + Repository pattern |

---

## Available Filters

| ID | Name | Anchor | Description |
|----|------|--------|-------------|
| `none` | None | – | No filter |
| `rose_crown` | Rose Crown | Forehead | Colorful rose garland above head |
| `cat_ears` | Cat Ears | Forehead | Pink triangular cat ears |
| `dog_ears` | Dog Ears | Forehead | Floppy brown dog ears |
| `glasses` | Cool Glasses | Eyes | Circular lens sunglasses |
| `heart_glasses` | Heart Glasses | Eyes | Heart-shaped pink lenses |
| `rainbow` | Rainbow | Forehead | Arched rainbow above head |
| `star_mask` | Star Mask | Full Face | Decorative gold star overlays |

---

## Key Implementation Details

### Face Detection Pipeline
```
CameraX ImageProxy
       ↓
FaceDetectionAnalyzer (ImageAnalysis.Analyzer)
       ↓ ML Kit Face Detection (PERFORMANCE_MODE_FAST)
List<DetectedFace>  (bounding box + 7 landmarks)
       ↓
CameraViewModel.onFacesDetected()
       ↓
FaceFilterOverlay (Canvas) — scales ML Kit coords → screen coords
```

### Filter Overlay Coordinate Mapping
The ML Kit returns coordinates in the camera image's pixel space.  
The overlay Canvas maps these to screen coordinates via:
```kotlin
val scaleX = canvasWidth / imageWidth.toFloat()
val scaleY = canvasHeight / imageHeight.toFloat()
```
Front-camera mirroring is handled by:
```kotlin
val faceCenterX = if (isFrontCamera) canvasWidth - rawX else rawX
```

### Performance Optimizations
- `STRATEGY_KEEP_ONLY_LATEST` — drops frames under load, never queues
- `PERFORMANCE_MODE_FAST` — ML Kit lite model, real-time capable
- Tracking enabled → stable filter anchoring across frames
- Canvas drawing uses no Bitmap allocation (pure DrawScope)
- Compose `key` on filter list items for efficient recomposition

---

## Firebase Setup

1. Create a Firebase project at [console.firebase.google.com](https://console.firebase.google.com)
2. Add an Android app with package name `com.facefit.ar`
3. Download `google-services.json` → place in `app/`
4. Enable **Email/Password** under Authentication → Sign-in methods
5. Create a **Firestore** database (start in test mode for dev)

### Firestore Schema

```
users/{uid}
  ├── email: string
  ├── displayName: string
  ├── createdAt: long
  ├── lastFilter: string          ← persisted filter preference
  └── captures/{auto-id}
        ├── filterId: string
        ├── filePath: string
        └── timestamp: long
```

---

## Build & Run

```bash
# 1. Clone and open in Android Studio Hedgehog or later
# 2. Place google-services.json in app/
# 3. Sync Gradle
# 4. Run on physical device (camera required)

./gradlew assembleDebug
```

**Minimum SDK:** API 26 (Android 8.0)  
**Target SDK:** API 34 (Android 14)

---


## Screens

| Screen | Description |
|--------|-------------|
| **Splash** | Animated logo, auto-navigates based on auth state |
| **Auth** | Email/password sign-in & sign-up with input validation |
| **Camera** | Full-screen preview + filter overlay + carousel + capture |

---


