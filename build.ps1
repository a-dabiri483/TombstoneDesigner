# build.ps1 - helper script to build the TombstoneDesigner Android app on Windows (PowerShell)
# Usage: ./build.ps1

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $root

Write-Host "Starting build helper for TombstoneDesigner..."

if (Test-Path "./gradlew") {
    Write-Host "Using included gradlew wrapper..."
    & .\gradlew :app:assembleDebug
} else {
    Write-Host "No gradlew wrapper found. Please ensure Gradle is installed or open the project in Android Studio."
    Write-Host "If you have Gradle installed, run: gradle :app:assembleDebug"
    Write-Host "Or generate the Gradle wrapper by running: gradle wrapper"
}
