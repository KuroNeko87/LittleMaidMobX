<#
  Downloads the projects this port is compared with, at the exact versions that were studied. They are kept outside
  this repository, are read-only references, and nothing is ever pushed to them.

  Usage (from the repository folder):
    powershell -ExecutionPolicy Bypass -File tools\setup\fetch-references.ps1 [-Target <folder>]
#>
param(
  [string] $Target = (Join-Path $PSScriptRoot '..\..\..\LittleMaidMobX-references')
)
$ErrorActionPreference = 'Stop'
if (-not (Get-Command git -ErrorAction SilentlyContinue)) { Write-Host 'git is not on PATH.' -ForegroundColor Red; exit 2 }

$references = @(
  @{ Name = 'firis-patch';           Url = 'https://github.com/firis-games/LittleMaidReengagedFirisPatch.git';        Commit = '6148ba5f8e8c5991d742f4bad635342374abaaa0'; Use = 'may be used, with credit' }
  @{ Name = 'lmlibrary';             Url = 'https://github.com/firis-games/LMLibrary.git';                            Commit = '0e1aa4175a3aab7969a34a9cb0f7af05c71cc269'; Use = 'study only, no licence' }
  @{ Name = 'rebirth';               Url = 'https://github.com/SistrScarlet/LittleMaidReBirth-Architectury.git';      Commit = 'a90b0614cfbe2ee90390c36c9652d1cafbb2c88d'; Use = 'reference only, never copy' }
  @{ Name = 'rebirth-model-loader';  Url = 'https://github.com/SistrScarlet/LittleMaidModelLoader-Architectury.git';  Commit = '2677cea690753391ed0e6f9e249d9ed1a28d5c65'; Use = 'reference only, never copy' }
)

New-Item -ItemType Directory -Force -Path $Target | Out-Null
$Target = (Resolve-Path $Target).Path
$failed = 0
foreach ($r in $references) {
  $dir = Join-Path $Target $r.Name
  if (-not (Test-Path (Join-Path $dir '.git'))) {
    Write-Host "Downloading $($r.Name)..."
    & git clone --quiet --no-checkout $r.Url $dir
    if ($LASTEXITCODE -ne 0) { Write-Host "  download failed" -ForegroundColor Red; $failed++; continue }
  }
  & git -C $dir remote set-url --push origin DISABLED
  & git -C $dir -c advice.detachedHead=false checkout --quiet $r.Commit
  $head = (& git -C $dir rev-parse HEAD)
  if ($head -eq $r.Commit) { Write-Host "  $($r.Name) $($r.Commit.Substring(0, 10)): $($r.Use)" -ForegroundColor Green }
  else { Write-Host "  $($r.Name): expected $($r.Commit), found $head" -ForegroundColor Red; $failed++ }
}
if ($failed -gt 0) { exit 1 }
Write-Host "References are in $Target"
