param([string]$Destination = 'windows/runner/resources/app_icon.ico')
$ErrorActionPreference = 'Stop'
# Preserve the original artwork for each Windows display scale.
Copy-Item -LiteralPath "$PSScriptRoot/app_icon.ico" -Destination $Destination -Force
