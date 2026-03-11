param()

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$aiDir = Join-Path $root "services\\ai"
$venvDir = Join-Path $aiDir ".venv"

if (-not (Test-Path $venvDir)) {
    Write-Host "Creating venv..."
    python -m venv $venvDir
}

Write-Host "Installing AI dependencies..."
& "$venvDir\\Scripts\\python.exe" -m pip install --upgrade pip
& "$venvDir\\Scripts\\python.exe" -m pip install -r "$aiDir\\requirements.txt"

Write-Host "Done. Run AI server with:"
Write-Host "$venvDir\\Scripts\\python.exe -m uvicorn app.main:app --reload --app-dir $aiDir --host 0.0.0.0 --port 8001"
