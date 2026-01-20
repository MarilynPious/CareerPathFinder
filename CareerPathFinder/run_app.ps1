$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:PATH = "$env:PATH;C:\Users\Dheeraj D\AppData\Local\Android\Sdk\platform-tools"

Write-Host "Building APK..."
.\gradlew.bat assembleDebug

if ($LASTEXITCODE -eq 0) {
    Write-Host "Build Successful. Installing..."
    adb install -r app\build\outputs\apk\debug\app-debug.apk
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "Launching App..."
        adb shell am start -n com.example.careerpathfinder/.MainActivity
        
        Write-Host "App Launched. showing logs... (Press Ctrl+C to stop logs)"
        adb logcat *:E
    }
    else {
        Write-Host "Installation failed. Check if device is connected."
        adb devices
    }
}
else {
    Write-Host "Build failed."
}
