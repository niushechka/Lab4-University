# Run as Administrator: right-click PowerShell -> Run as administrator, then:
#   Set-ExecutionPolicy -Scope Process Bypass
#   & "C:\Users\niush\OneDrive\Desktop\ipprpo\lab6\set-jenkins-port-8090.ps1"

$ErrorActionPreference = "Stop"
$newPort = 8090
$jenkinsXml = "C:\Program Files\Jenkins\jenkins.xml"
$locationXml = "C:\ProgramData\Jenkins\.jenkins\jenkins.model.JenkinsLocationConfiguration.xml"

if (-not ([Security.Principal.WindowsPrincipal][Security.Principal.WindowsIdentity]::GetCurrent()).IsInRole(
    [Security.Principal.WindowsBuiltInRole]::Administrator)) {
    throw "Run this script as Administrator."
}

if (-not (Test-Path $jenkinsXml)) {
    throw "File not found: $jenkinsXml"
}

Copy-Item $jenkinsXml "$jenkinsXml.bak-$(Get-Date -Format yyyyMMddHHmmss)" -Force
$content = Get-Content $jenkinsXml -Raw
if ($content -match "--httpPort=\d+") {
    $content = [regex]::Replace($content, "--httpPort=\d+", "--httpPort=$newPort")
} elseif ($content -match "</arguments>") {
    $content = $content -replace "</arguments>", " --httpPort=$newPort</arguments>"
} else {
    throw "Could not find <arguments> in jenkins.xml"
}
Set-Content -Path $jenkinsXml -Value $content -Encoding UTF8

@"
<?xml version='1.1' encoding='UTF-8'?>
<jenkins.model.JenkinsLocationConfiguration>
  <jenkinsUrl>http://localhost:$newPort/</jenkinsUrl>
</jenkins.model.JenkinsLocationConfiguration>
"@ | Set-Content -Path $locationXml -Encoding UTF8

Restart-Service Jenkins -Force
Start-Sleep -Seconds 5
Get-Service Jenkins | Format-List Name, Status
Write-Host "Open Jenkins: http://localhost:$newPort/"
Write-Host "Lab metrics stay on http://localhost:8081/metrics (port 8080 not used)"
