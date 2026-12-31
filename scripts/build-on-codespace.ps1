<#
.SYNOPSIS
    Builds the Android debug APK on a GitHub Codespace, copies it locally,
    installs it via adb if a device is connected, and stops the Codespace.

.PARAMETER KeepRunning
    Skip stopping the Codespace after the build finishes.
#>
param(
    [switch]$KeepRunning,
    [string]$Repo = "samirkoryuu/bhola-agent-code",
    [string]$Branch = "main"
)

$ErrorActionPreference = "Stop"

function Write-Step($num, $msg) {
    Write-Host "`n[$num/5] $msg" -ForegroundColor Cyan
}

# 0. Preflight
if (-not (Get-Command gh -ErrorAction SilentlyContinue)) {
    Write-Error "GitHub CLI (gh) is not installed or not on PATH. Install it from https://cli.github.com/ and run 'gh auth login'."
}
gh auth status | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Error "GitHub CLI is not authenticated. Run 'gh auth login' first."
}

# 1. Find or create Codespace
Write-Step 1 "Checking for an existing Codespace on $Repo..."
$existingJson = gh codespace list --repo $Repo --json name,state
if ($LASTEXITCODE -ne 0) { Write-Error "Failed to list codespaces." }

$codespaces = $existingJson | ConvertFrom-Json
$cs = $codespaces | Where-Object { $_.state -ne "Deleted" -and $_.state -ne "Deleting" } | Select-Object -First 1

if ($cs) {
    $csName = $cs.name
    Write-Host "Reusing existing Codespace: $csName (state: $($cs.state))" -ForegroundColor Green
} else {
    Write-Host "No existing Codespace found. Creating a new one on branch '$Branch'..." -ForegroundColor Yellow
    $csName = (gh codespace create --repo $Repo --branch $Branch --display-name "bhola-android-build").Trim()
    if ($LASTEXITCODE -ne 0 -or [string]::IsNullOrWhiteSpace($csName)) {
        Write-Error "Failed to create Codespace."
    }
    Write-Host "Created Codespace: $csName" -ForegroundColor Green
}

try {
    # 2. Run Gradle build inside Codespace
    Write-Step 2 "Building :app:assembleGithubDebug in Codespace ($csName)..."
    gh codespace ssh --codespace $csName -- "bash -l -c 'export JAVA_HOME=`$(dirname `$(dirname `$(readlink -f `$(command -v java || find /usr/lib/jvm /usr/local /opt -maxdepth 4 -name java -type f 2>/dev/null | head -n1)))); export PATH=`"`$JAVA_HOME/bin:`$PATH`"; cd /workspaces/bhola-agent-code && ./gradlew :app:assembleGithubDebug'"
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Gradle build failed inside Codespace."
    }

    # 3. Copy APK back to local ./build-output/
    Write-Step 3 "Copying APK to ./build-output/..."
    $outDir = Join-Path (Get-Location) "build-output"
    if (-not (Test-Path $outDir)) {
        New-Item -ItemType Directory -Path $outDir | Out-Null
    }
    $localApk = Join-Path $outDir "app-github-debug.apk"
    $remoteApk = "remote:/workspaces/bhola-agent-code/app/build/outputs/apk/github/debug/app-github-debug.apk"

    gh codespace cp --codespace $csName $remoteApk $localApk
    if ($LASTEXITCODE -ne 0 -or -not (Test-Path $localApk)) {
        Write-Error "Failed to copy APK from Codespace."
    }
    Write-Host "APK saved to: $localApk" -ForegroundColor Green

    # 4. Install via adb if a device is connected
    Write-Step 4 "Checking for connected Android device via adb..."
    if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
        Write-Host "adb not found on PATH — skipping install. APK is ready at: $localApk" -ForegroundColor Yellow
    } else {
        $devices = adb devices | Select-String -Pattern "\tdevice$"
        if ($devices) {
            Write-Host "Device found. Installing $localApk..." -ForegroundColor Green
            adb install -r $localApk
            if ($LASTEXITCODE -ne 0) {
                Write-Error "adb install failed."
            }
            Write-Host "Installed on device successfully!" -ForegroundColor Green
        } else {
            Write-Host "No Android device connected — skipping install. APK is ready at: $localApk" -ForegroundColor Yellow
        }
    }
} finally {
    # 5. Stop Codespace unless -KeepRunning is set
    Write-Step 5 "Codespace cleanup..."
    if ($KeepRunning) {
        Write-Host "Keeping Codespace '$csName' running (-KeepRunning)." -ForegroundColor Yellow
    } else {
        Write-Host "Stopping Codespace '$csName' to save core-hours..."
        gh codespace stop --codespace $csName
        if ($LASTEXITCODE -eq 0) {
            Write-Host "Codespace stopped." -ForegroundColor Green
        } else {
            Write-Warning "Could not stop Codespace '$csName'. Stop it manually if needed."
        }
    }
}

Write-Host "`nDone! APK: $localApk" -ForegroundColor Green
