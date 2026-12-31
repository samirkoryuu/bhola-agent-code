# Building in GitHub Codespaces

Local Gradle builds are heavy on 8 GB Windows laptops, so you can build the Android APKs in a **4-core / 16 GB GitHub Codespace** (included in the GitHub Student Pack).

## 1. Create the Codespace
1. Open **https://github.com/samirkoryuu/bhola-agent-code**.
2. Click **Code** → **Codespaces** → **New codespace** (or **Create codespace on main**).
3. Make sure the machine type is **4-core / 16 GB RAM** (recommended automatically by `.devcontainer/devcontainer.json`).

## 2. Build the Debug APK
In the Codespace terminal:

```bash
./gradlew :app:assembleGithubDebug
```

If you also need the Google Play flavor:

```bash
./gradlew :app:assemblePlayDebug
```

The output APK will be at:
`app/build/outputs/apk/github/debug/app-github-debug.apk`

## 3. Download the APK to Your Windows Machine & Install on Phone
**Simplest method (no CLI needed):**
1. In the Codespace VS Code Explorer, expand `app/build/outputs/apk/github/debug/`.
2. Right-click **`app-github-debug.apk`** → **Download...** and save it to your Windows `Downloads` folder.
3. On your Windows machine (with your phone connected via USB debugging), run:

```powershell
adb install -r "$env:USERPROFILE\Downloads\app-github-debug.apk"
```
