# Preventive Maintenance Android App

This Android application serves as the mobile interface for the Preventive Maintenance Web App developed according to the operational requirements of TOMSWORLD. It is designed to provide technicians and engineers with a fast, reliable, and user-friendly way to access maintenance tasks, submit reports, and monitor equipment status directly from their mobile devices.

The app integrates seamlessly with the existing web-based system, ensuring synchronized data, streamlined workflows, and improved field efficiency. By bringing the core features of the Preventive Maintenance platform into a mobile environment, TOMSWORLD personnel can perform inspections, log findings, and track maintenance activities anytime and anywhere.

## App Details

- **Application ID:** `com.tomsworld.preventive_maintenance`
- **Current Version:** `1.1` (`versionCode = 2`)
- **Min SDK:** `21` (Android 5.0)
- **Compile / Target SDK:** `34` (Android 14)
- **Gradle / AGP:** Gradle `8.13` / Android Gradle Plugin `8.13.2`

### Configured Web App URLs (Automatic Fallback)

On launch, `MainActivity` loads the primary URL and automatically falls back to the next URL if the initial load fails (network error, HTTP 5xx, or SSL error):

1. `https://www.epmsystem.online` (primary)
2. `https://epmsystem.online` (fallback 1)
3. `https://v2.epmsystem.online` (fallback 2)

---

## Prerequisites

Before building the `.apk`, ensure you have:

1. **Java Development Kit (JDK) 17 or 21**
   - **Important:** This project uses Gradle `8.13`, which supports **Java 8 through Java 23**. Java 24/25 is not compatible with Gradle `8.13`.
2. **Android SDK (API Level 34)**
   - Install via Android Studio (**Settings → Languages & Frameworks → Android SDK** → install **Android 14.0 (API 34)** and Android SDK Build-Tools).
   - Ensure either `local.properties` in the project root defines `sdk.dir=<path-to-android-sdk>` (Android Studio creates this automatically) or the `ANDROID_HOME` environment variable is set.
3. **Android Studio** (optional if building from the command line, recommended for generating signed release APKs).

---

## How to Build the `.apk`

### Option 1: Build with Android Studio (Recommended)

#### 1. Configure the Project
1. Open this repository folder in **Android Studio**.
2. Verify the Gradle JDK is **JDK 17** or **JDK 21**:
   - Go to **File → Settings** (Windows/Linux) or **Android Studio → Settings** (macOS).
   - Navigate to **Build, Execution, Deployment → Build Tools → Gradle**.
   - Set **Gradle JDK** to **JDK 17** or **JDK 21**, then click **OK**.
3. Wait for **Gradle Sync** to finish (or click **File → Sync Project with Gradle Files**).

#### 2. Build a Debug APK (for testing)
1. In the top menu, go to **Build → Generate App Bundles or APKs → Generate APKs** (or **Build → Build Bundle(s) / APK(s) → Build APK(s)** in older Android Studio versions).
2. When the build finishes, click **locate** in the notification or open:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

#### 3. Build a Signed Release APK (for production / direct installation)
1. In the top menu, go to **Build → Generate Signed App Bundle / APK...**.
2. Select **APK** and click **Next**.
3. Under **Key store path**, choose an existing `.jks` keystore or click **Create new...** to create one.
4. Enter the **Key store password**, **Key alias**, and **Key password**, then click **Next**.
5. Select the **release** build variant and click **Create** (or **Finish**).
6. Once complete, the signed APK is output to the selected destination folder (typically `app/release/app-release.apk`).

> **Tip:** To build a Google Play release bundle instead, choose **Android App Bundle** in step 2 to produce `app/release/app-release.aab`.

---

### Option 2: Build from the Command Line (Gradle Wrapper)

Open a terminal in the project root directory.

#### 1. Ensure `JAVA_HOME` Uses JDK 17 or 21

**Windows (PowerShell):**
```powershell
$env:JAVA_HOME = "C:\Path\To\jdk-21"
```

**macOS / Linux:**
```bash
export JAVA_HOME=/path/to/jdk-21
```

#### 2. Build a Debug APK

**Windows (PowerShell / CMD):**
```powershell
.\gradlew.bat :app:assembleDebug
```

**macOS / Linux:**
```bash
./gradlew :app:assembleDebug
```

Output path:
```text
app/build/outputs/apk/debug/app-debug.apk
```

#### 3. Build a Release APK (Unsigned)

**Windows (PowerShell / CMD):**
```powershell
.\gradlew.bat :app:assembleRelease
```

**macOS / Linux:**
```bash
./gradlew :app:assembleRelease
```

Output path:
```text
app/build/outputs/apk/release/app-release-unsigned.apk
```

> **Note:** Android devices will refuse to install an unsigned release APK. To sign it from the command line, align and sign it with `zipalign` and `apksigner` from the Android SDK Build-Tools (or configure a `signingConfigs` block in `app/build.gradle.kts`, or use Android Studio's **Generate Signed App Bundle / APK** wizard above):
>
> ```bash
> zipalign -v -p 4 app/build/outputs/apk/release/app-release-unsigned.apk app-release-aligned.apk
> apksigner sign --ks my-release-key.jks --ks-key-alias my-key-alias --out app-release-signed.apk app-release-aligned.apk
> ```

#### 4. Run Unit Tests (Optional)
```powershell
.\gradlew.bat :app:testDebugUnitTest
```

---

## Installing the APK on an Android Device

- **Using ADB (USB debugging enabled):**
  ```bash
  adb install -r app/build/outputs/apk/debug/app-debug.apk
  ```
- **Manual installation:**
  Copy the `.apk` file to the Android device, tap it in the file manager, and allow **Install unknown apps** if prompted.

---

## Updating App URLs or Version

- **Web URLs:** Edit the `APP_URLS` array in `app/src/main/java/com/example/preventive_maintenance/MainActivity.java`.
- **App Version:** Increment `versionCode` and update `versionName` in `app/build.gradle.kts` before generating a new release build.

---

## Troubleshooting

- **`Incompatible Gradle JVM version` (e.g., JDK 25 selected):**
  Gradle `8.13` supports Java `8–23`. Switch Android Studio's **Gradle JDK** (or `JAVA_HOME` in the terminal) to **JDK 17** or **JDK 21**.
- **`SDK location not found`:**
  Create a `local.properties` file in the project root with your Android SDK path, for example:
  ```properties
  sdk.dir=C\:\\Users\\<YourUsername>\\AppData\\Local\\Android\\Sdk
  ```
- **Clean build after configuration changes:**
  Run `.\gradlew.bat clean :app:assembleDebug` (Windows) or `./gradlew clean :app:assembleDebug` (macOS/Linux).
