$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$envFile = Join-Path $root '.env'
if (-not (Test-Path $envFile)) {
    throw "Missing .env. Copy .env.example to .env and fill in your values."
}

Get-Content $envFile | ForEach-Object {
    $line = $_.Trim()
    if (-not $line -or $line.StartsWith('#')) { return }
    $pair = $line -split '=', 2
    if ($pair.Count -eq 2) {
        $name = $pair[0].Trim()
        $value = $pair[1].Trim()
        if ($value.StartsWith('"') -and $value.EndsWith('"')) { $value = $value.Substring(1, $value.Length - 2) }
        if ($value.StartsWith("'") -and $value.EndsWith("'")) { $value = $value.Substring(1, $value.Length - 2) }
        Set-Item -Path "Env:$name" -Value $value
    }
}

if ($env:APP_REPOSITORY_STORAGE -and -not [System.IO.Path]::IsPathRooted($env:APP_REPOSITORY_STORAGE)) {
    $env:APP_REPOSITORY_STORAGE = [System.IO.Path]::GetFullPath((Join-Path $root $env:APP_REPOSITORY_STORAGE))
}

Set-Location (Join-Path $root 'backend')
& .\mvnw.cmd spring-boot:run
