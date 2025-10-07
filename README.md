TombstoneDesigner

Skeleton Android app (Kotlin + Jetpack Compose) for designing tombstone inscriptions.

What is included:
- Gradle Kotlin DSL project
- `app` module with Compose `MainActivity` and a minimal UI

How to open:
1. Open the `TombstoneDesigner` folder in Android Studio.
2. Let Gradle sync and install required SDKs (compileSdk 34).

Next steps to implement:
- Add a drawing canvas with movable text and shapes
- Export designs to SVG and PDF for CorelDRAW import
- Add sharing and save/load

Notes about Corel:
- CorelDRAW doesn't accept `.cdr` generation programmatically easily. We'll export SVG or PDF which Corel can import.

SVG path export and Corel import
- This project attempts to export text as SVG <path> elements (not just <text>) to avoid font-substitution issues when opening in Corel.
- The conversion uses Android's Paint.getTextPath to build a path for each text item and then approximates the path as SVG commands.
- For highest fidelity in Corel, consider embedding fonts or converting text to outlines in a desktop tool if precision is required.

How to import into CorelDRAW:
1. Transfer the exported `design.svg` to your PC.
2. Open CorelDRAW and choose File → Import, then select the SVG file.
3. If text appears incorrectly, try the following:
	- Use the exported path version (this app tries to export paths by default).
	- Or embed the TTF in the PDF export (future enhancement).


PowerShell commands (if using command line):

```powershell
# Build the app
./gradlew :app:assembleDebug

# Run unit tests
./gradlew test
```
 
Windows helper script

If you are on Windows, you can use the included `build.ps1` helper. From PowerShell in the project root run:

```powershell
./build.ps1
```

If you don't have the Gradle wrapper (`gradlew`) in the repo, open the project in Android Studio to generate/sync it, or install Gradle and run `gradle wrapper`.

Requirements:
- Android SDK with API level 34 installed
- Java 17 (matching compileOptions in Gradle)
- Android Studio recommended for first-time setup

CI/CD: build via GitHub Actions

If you prefer not to build locally, push this repository to GitHub and the included GitHub Actions workflow will build a debug APK automatically on push to `main` or `master`.

Steps:
1. Create a new GitHub repository and push this project to it (replace origin URL):

```powershell
git init
git add .
git commit -m "Initial TombstoneDesigner"
git remote add origin https://github.com/<your-username>/<repo>.git
git branch -M main
git push -u origin main
```

2. After pushing, open the repository on GitHub → Actions and wait for the workflow `Build Android Debug APK` to finish.
3. Go to the workflow run and download the `app-debug-apk` artifact (contains `app-debug.apk`).

Step-by-step to check Actions and download APK:
1. Open your repository on GitHub.
2. Click the `Actions` tab.
3. Select the latest run of `Build Android Debug APK`.
4. If the run failed, open the failed job and copy/log the error and paste it here so I can help.
5. If the run succeeded, scroll to the bottom of the run summary and find `Artifacts` → click `app-debug-apk` → `Download`.

If you want, after downloading I can help with how to install the APK on an Android device or side-load it to an emulator.


