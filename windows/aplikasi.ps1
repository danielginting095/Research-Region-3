# Research Agronomy Region 3 - aplikasi offline (pasang / buka / hapus)
param([ValidateSet('pasang','buka','hapus')][string]$Mode = 'buka')
$ErrorActionPreference = 'Stop'
$Nama    = 'Research Agronomy Region 3'
$Halaman = 'Research Agronomy Region 3.html'
$Tujuan  = Join-Path $env:LOCALAPPDATA "Programs\$Nama"
$Desktop = [Environment]::GetFolderPath('Desktop')
$Start   = Join-Path ([Environment]::GetFolderPath('Programs')) $Nama
$Sumber  = $PSScriptRoot

function Cari-Browser {
  $pf86 = ${env:ProgramFiles(x86)}; $pf = $env:ProgramFiles; $la = $env:LOCALAPPDATA
  $c = @(
    "$pf86\Microsoft\Edge\Application\msedge.exe",
    "$pf\Microsoft\Edge\Application\msedge.exe",
    "$la\Microsoft\Edge\Application\msedge.exe",
    "$pf\Google\Chrome\Application\chrome.exe",
    "$pf86\Google\Chrome\Application\chrome.exe",
    "$la\Google\Chrome\Application\chrome.exe")
  foreach ($p in $c) { if (-not $p.StartsWith('\') -and (Test-Path -LiteralPath $p)) { return $p } }
  return $null
}
function Url-Halaman([string]$folder) {
  $f = Join-Path $folder $Halaman
  return ([System.Uri]$f).AbsoluteUri
}
function Argumen([string]$folder) {
  return '--app="' + (Url-Halaman $folder) + '" --start-maximized --no-first-run'
}
function Jalankan([string]$folder) {
  $b = Cari-Browser
  if ($b) { Start-Process -FilePath $b -ArgumentList (Argumen $folder) -WorkingDirectory $folder }
  else { Start-Process -FilePath (Join-Path $folder $Halaman) }
}
function Buat-Pintasan([string]$lnk, [string]$folder) {
  $sh = New-Object -ComObject WScript.Shell
  $s = $sh.CreateShortcut($lnk)
  $b = Cari-Browser
  if ($b) { $s.TargetPath = $b; $s.Arguments = (Argumen $folder) }
  else { $s.TargetPath = (Join-Path $folder $Halaman) }
  $s.WorkingDirectory = $folder
  $s.IconLocation = (Join-Path $folder 'ikon.ico') + ',0'
  $s.Description = 'Dashboard riset agronomi Region 3 (offline)'
  $s.Save()
}

try {
  switch ($Mode) {
    'buka' {
      Jalankan $Sumber
    }
    'pasang' {
      Write-Host "Memasang $Nama ..."
      if ((Resolve-Path -LiteralPath $Sumber).Path.TrimEnd('\') -ne $Tujuan.TrimEnd('\')) {
        if (Test-Path -LiteralPath $Tujuan) { Remove-Item -LiteralPath $Tujuan -Recurse -Force }
        New-Item -ItemType Directory -Path $Tujuan -Force | Out-Null
        Copy-Item -Path (Join-Path $Sumber '*') -Destination $Tujuan -Recurse -Force
      }
      Get-ChildItem -LiteralPath $Tujuan -Recurse -File | Unblock-File -ErrorAction SilentlyContinue
      New-Item -ItemType Directory -Path $Start -Force | Out-Null
      Buat-Pintasan (Join-Path $Desktop "$Nama.lnk") $Tujuan
      Buat-Pintasan (Join-Path $Start "$Nama.lnk") $Tujuan
      Write-Host ''
      Write-Host "Selesai. Aplikasi terpasang di: $Tujuan"
      Write-Host "Ikon '$Nama' ada di Desktop dan menu Start."
      if (-not (Cari-Browser)) { Write-Host 'Catatan: Microsoft Edge/Chrome tidak ditemukan; aplikasi dibuka di browser bawaan.' }
      Jalankan $Tujuan
    }
    'hapus' {
      Write-Host "Menghapus $Nama ..."
      foreach ($p in @((Join-Path $Desktop "$Nama.lnk"), $Start, $Tujuan)) {
        if (Test-Path -LiteralPath $p) { Remove-Item -LiteralPath $p -Recurse -Force }
      }
      Write-Host 'Aplikasi dan ikonnya sudah dihapus. Folder data D:\Research Region 3 tidak disentuh.'
    }
  }
} catch {
  Write-Host ''
  Write-Host ('GAGAL: ' + $_.Exception.Message) -ForegroundColor Red
  exit 1
}
