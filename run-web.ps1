$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($env:TUTOR_DB_URL)) {
    $env:TUTOR_DB_URL = 'jdbc:postgresql://localhost:5432/tutor_service'
}
if ([string]::IsNullOrWhiteSpace($env:TUTOR_DB_USER)) {
    $env:TUTOR_DB_USER = 'postgres'
}

$previousStorage = $env:TUTOR_STORAGE
$promptForPassword = $null -eq $env:TUTOR_DB_PASSWORD
Push-Location -LiteralPath $PSScriptRoot
try {
    $env:TUTOR_STORAGE = 'postgresql'
    if ($promptForPassword) {
        $securePassword = Read-Host 'PostgreSQL password' -AsSecureString
        $env:TUTOR_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $securePassword).Password
    }

    .\gradlew.bat runWeb
    exit $LASTEXITCODE
} finally {
    $env:TUTOR_STORAGE = $previousStorage
    if ($promptForPassword) {
        Remove-Item Env:TUTOR_DB_PASSWORD -ErrorAction SilentlyContinue
    }
    Pop-Location
}
