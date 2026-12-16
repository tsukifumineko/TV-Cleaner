# Generates the Windows desktop runner (if missing) and brands it:
# title "TV-Cleaner", phone-like window size, product names, icon.
# Safe to run again. Used by CI (.github/workflows/windows.yml) and locally:
#   powershell -ExecutionPolicy Bypass -File tools\windows_setup.ps1
$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)

if (-not (Test-Path 'windows\runner\main.cpp')) {
  flutter create --platforms=windows --org com.tvcleanzer --project-name tvcleanzer .
  if ($LASTEXITCODE -ne 0) { throw 'flutter create failed' }
}

function Edit-File($path, [scriptblock]$fn) {
  $t = [IO.File]::ReadAllText($path)
  $n = & $fn $t
  if ($n -cne $t) { [IO.File]::WriteAllText($path, $n, (New-Object Text.UTF8Encoding($true))) }
}

Edit-File 'windows\runner\main.cpp' {
  param($t)
  $t = $t -replace 'Win32Window::Size size\(\d+, \d+\);', 'Win32Window::Size size(480, 900);'
  $t -replace 'window\.Create\(L"[^"]*"', 'window.Create(L"TV-Cleaner"'
}

Edit-File 'windows\runner\Runner.rc' {
  param($t)
  $t = $t -replace 'VALUE "CompanyName", "[^"]*"', 'VALUE "CompanyName", "TV-Cleaner"'
  $t = $t -replace 'VALUE "FileDescription", "[^"]*"', 'VALUE "FileDescription", "TV-Cleaner"'
  $t = $t -replace 'VALUE "ProductName", "[^"]*"', 'VALUE "ProductName", "TV-Cleaner"'
  $t = $t -replace 'VALUE "InternalName", "[^"]*"', 'VALUE "InternalName", "TV-Cleaner"'
  $t -replace 'VALUE "OriginalFilename", "[^"]*"', 'VALUE "OriginalFilename", "TV-Cleaner.exe"'
}

Edit-File 'windows\CMakeLists.txt' {
  param($t)
  $t -replace 'set\(BINARY_NAME "[^"]*"\)', 'set(BINARY_NAME "TV-Cleaner")'
}

flutter pub get
if ($LASTEXITCODE -ne 0) { throw 'pub get failed' }
& "$PSScriptRoot/windows_icon.ps1"
Edit-File 'windows\runner\main.cpp' {
  param($t)
  if ($t.Contains('WM_SETICON')) { return $t }
  if (-not $t.Contains('window.SetQuitOnClose(true);')) { throw 'Unexpected Flutter Windows runner' }
  $icons = @'
  // Load both sizes directly from the multi-resolution resource.
  HWND hwnd = window.GetHandle();
  const auto loadIconSize = [](int size) {
    return reinterpret_cast<LPARAM>(LoadImageW(GetModuleHandleW(nullptr),
        MAKEINTRESOURCEW(IDI_APP_ICON), IMAGE_ICON, size, size, 0));
  };
  SendMessageW(hwnd, WM_SETICON, ICON_SMALL, loadIconSize(GetSystemMetrics(SM_CXSMICON)));
  SendMessageW(hwnd, WM_SETICON, ICON_BIG, loadIconSize(GetSystemMetrics(SM_CXICON)));
'@
  "#include `"resource.h`"`n" + $t.Replace('window.SetQuitOnClose(true);', "window.SetQuitOnClose(true);`n$icons")
}
Write-Host 'Windows runner ready.'
