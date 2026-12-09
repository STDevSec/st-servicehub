# Crea .env con contraseñas aleatorias. No toca un .env existente.
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if (Test-Path .env) { Write-Output '.env ya existe; no se modificó.'; exit 0 }
$lines = Get-Content .env.example -Encoding UTF8 | ForEach-Object {
    if ($_ -match '^[A-Z_]+PASSWORD=$') {
        $bytes = New-Object byte[] 16
        $random = [Security.Cryptography.RandomNumberGenerator]::Create()
        $random.GetBytes($bytes)
        $random.Dispose()
        $_ + [BitConverter]::ToString($bytes).Replace('-', '').ToLower()
    } else { $_ }
}
[IO.File]::WriteAllLines((Join-Path (Get-Location) '.env'), $lines)
Write-Output '.env creado. Sigue: docker compose up -d --build'
