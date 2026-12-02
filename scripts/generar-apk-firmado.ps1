# Genera app-release.apk firmado con el keystore del equipo.
# La contrasena se pide al ejecutar y solo vive en este proceso: no se guarda en archivos.
#
# Uso, desde la carpeta del proyecto:
#   powershell -ExecutionPolicy Bypass -File scripts\generar-apk-firmado.ps1
#   powershell -ExecutionPolicy Bypass -File scripts\generar-apk-firmado.ps1 -Keystore "C:\ruta\dlog-release"

param(
    [string]$Keystore = (Join-Path ([Environment]::GetFolderPath("Desktop")) "dlog-release")
)

$proyecto = Split-Path -Parent $PSScriptRoot

if (-not (Test-Path $Keystore)) {
    $Keystore = Read-Host "No encontre el keystore. Escribe su ruta completa"
    if (-not (Test-Path $Keystore)) { Write-Host "El archivo no existe: $Keystore" -ForegroundColor Red; exit 1 }
}
$Keystore = (Resolve-Path $Keystore).Path
Write-Host "Keystore: $Keystore"

# Si la variable ya existe (por ejemplo en una terminal preparada), no se pregunta.
if ($env:DLOG_RELEASE_STORE_PASSWORD) {
    $clave = $env:DLOG_RELEASE_STORE_PASSWORD
} else {
    $segura = Read-Host "Contrasena del keystore" -AsSecureString
    $clave = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
        [Runtime.InteropServices.Marshal]::SecureStringToBSTR($segura))
}
$env:DLOG_RELEASE_STORE_PASSWORD = $clave
$env:DLOG_RELEASE_KEY_PASSWORD = $clave

try {
    # 1. Leer el alias de la llave (keytool viene con el JDK).
    #    -storepass:env evita escribir la contrasena en la linea de comandos.
    $listado = & keytool -list -keystore $Keystore -storepass:env DLOG_RELEASE_STORE_PASSWORD 2>&1 | Out-String
    if ($LASTEXITCODE -ne 0) {
        Write-Host "keytool no pudo abrir el keystore. Revisa la contrasena." -ForegroundColor Red
        Write-Host $listado
        exit 1
    }
    $entrada = ($listado -split "`r?`n") | Where-Object { $_ -match "PrivateKeyEntry" } | Select-Object -First 1
    if (-not $entrada) { Write-Host "El keystore no tiene una llave privada." -ForegroundColor Red; exit 1 }
    $alias = ($entrada -split ",")[0].Trim()
    Write-Host "Alias: $alias"

    # 2. Compilar el release. build.gradle.kts lee estas variables.
    $env:DLOG_RELEASE_KEYSTORE = $Keystore
    $env:DLOG_RELEASE_KEY_ALIAS = $alias

    Push-Location $proyecto
    try {
        & .\gradlew.bat :app:assembleRelease
        if ($LASTEXITCODE -ne 0) { Write-Host "La compilacion fallo." -ForegroundColor Red; exit 1 }
    } finally {
        Pop-Location
    }

    # 3. Verificar la firma con apksigner (viene con el SDK de Android).
    $apk = Join-Path $proyecto "app\build\outputs\apk\release\app-release.apk"
    $sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA "Android\Sdk" }
    $buildTools = Get-ChildItem (Join-Path $sdk "build-tools") -Directory |
        Sort-Object { [version]($_.Name -replace "[^0-9.]", "") } | Select-Object -Last 1
    & (Join-Path $buildTools.FullName "apksigner.bat") verify --print-certs $apk
    if ($LASTEXITCODE -ne 0) { Write-Host "El APK no quedo firmado correctamente." -ForegroundColor Red; exit 1 }

    Write-Host ""
    Write-Host "APK firmado listo: $apk" -ForegroundColor Green
} finally {
    $clave = $null
    Remove-Item Env:DLOG_RELEASE_STORE_PASSWORD, Env:DLOG_RELEASE_KEY_PASSWORD -ErrorAction SilentlyContinue
}
