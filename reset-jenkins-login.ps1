# Run as Administrator to temporarily disable Jenkins login
$ErrorActionPreference = "Stop"
$cfgPath = "C:\ProgramData\Jenkins\.jenkins\config.xml"

if (-not ([Security.Principal.WindowsPrincipal][Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole(
        [Security.Principal.WindowsBuiltInRole]::Administrator)) {
    throw "Run as Administrator"
}

Copy-Item $cfgPath "$cfgPath.bak-password-reset-$(Get-Date -Format yyyyMMddHHmmss)" -Force
$cfg = Get-Content $cfgPath -Raw
if ($cfg -notmatch '<useSecurity>true</useSecurity>') {
    Write-Host "Security already disabled or marker not found"
} else {
    $cfg = $cfg -replace '<useSecurity>true</useSecurity>', '<useSecurity>false</useSecurity>'
    Set-Content -Path $cfgPath -Value $cfg -Encoding UTF8
    Write-Host "Disabled Jenkins security"
}

Restart-Service Jenkins -Force
Start-Sleep -Seconds 10
Write-Host "Jenkins status: $((Get-Service Jenkins).Status)"
Write-Host "Open: http://localhost:8090/"
Write-Host "Users were: niusha / niushechka1"
Write-Host "After login: Manage Jenkins -> Security -> enable security and set a new password"
