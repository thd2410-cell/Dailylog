param()

$ErrorActionPreference = "Continue"

function Test-Cmd {
    param(
        [string]$Name,
        [string]$Command
    )
    try {
        $null = Invoke-Expression $Command
        Write-Host "[OK] $Name"
    } catch {
        Write-Host "[MISSING] $Name"
    }
}

Write-Host "DailyLog Environment Doctor"
Write-Host "----------------------------"
Test-Cmd -Name "Node.js" -Command "node -v"
Test-Cmd -Name "npm" -Command "npm -v"
Test-Cmd -Name "Java" -Command "java -version"
Test-Cmd -Name "Gradle" -Command "gradle -v"
Test-Cmd -Name "Python" -Command "python --version"
Test-Cmd -Name "Docker" -Command "docker --version"
Test-Cmd -Name "kubectl" -Command "kubectl version --client"

$jdk17Path = "C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot\bin\java.exe"
if (Test-Path $jdk17Path) {
    Write-Host "[OK] JDK17 (Temurin)"
} else {
    Write-Host "[MISSING] JDK17 (Temurin)"
}

$androidSdk = "C:\Users\$env:USERNAME\AppData\Local\Android\Sdk"
if (Test-Path $androidSdk) {
    Write-Host "[OK] Android SDK"
} else {
    Write-Host "[MISSING] Android SDK"
}

$adbExe = Join-Path $androidSdk "platform-tools\adb.exe"
if (Test-Path $adbExe) {
    Write-Host "[OK] ADB"
} else {
    Write-Host "[MISSING] ADB"
}

if (Test-Path "apps\mobile\gradlew.bat") {
    Write-Host "[OK] Mobile Gradle Wrapper"
} else {
    Write-Host "[MISSING] Mobile Gradle Wrapper"
}
