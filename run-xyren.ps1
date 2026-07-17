$ErrorActionPreference = "Stop"

$distDirectory = Join-Path $PSScriptRoot "dist"
$jarPath = Join-Path $distDirectory "Xyren Model Editor - DevilsNerve Java17.jar"
if (-not (Test-Path -LiteralPath $jarPath)) {
    throw "Application JAR not found: $jarPath"
}

$candidates = @()
if ($env:JAVA_HOME) {
    $candidates += Join-Path $env:JAVA_HOME "bin\java.exe"
}
$candidates += @(
    "C:\Program Files\JetBrains\PhpStorm 2023.3.4\jbr\bin\java.exe",
    "C:\Program Files\Android\Android Studio\jbr\bin\java.exe",
    "C:\Program Files\Microsoft\jdk-11.0.12.7-hotspot\bin\java.exe"
)
$candidates += @(Get-Command java.exe -All -ErrorAction SilentlyContinue | ForEach-Object { $_.Source })

$java17 = $null
foreach ($candidate in $candidates | Select-Object -Unique) {
    if (-not (Test-Path -LiteralPath $candidate)) {
        continue
    }
    # `java -version` writes to stderr. Windows PowerShell turns that into a
    # terminating NativeCommandError when ErrorActionPreference is "Stop", so
    # capture both streams through Process instead of invoking Java directly.
    $versionProbe = New-Object System.Diagnostics.ProcessStartInfo
    $versionProbe.FileName = $candidate
    $versionProbe.Arguments = "-version"
    $versionProbe.UseShellExecute = $false
    $versionProbe.CreateNoWindow = $true
    $versionProbe.RedirectStandardOutput = $true
    $versionProbe.RedirectStandardError = $true
    $versionProcess = [System.Diagnostics.Process]::Start($versionProbe)
    $versionText = $versionProcess.StandardOutput.ReadToEnd() + "`n" + $versionProcess.StandardError.ReadToEnd()
    $versionProcess.WaitForExit()
    if ($versionText -match 'version\s+"(?<major>\d+)') {
        $major = [int]$Matches.major
        if ($major -ge 17) {
            $java17 = $candidate
            break
        }
    }
}

if (-not $java17) {
    throw "Java 17 or newer was not found."
}

Write-Host "Using: $java17"
Write-Host "Launching: $jarPath"
$javaOptions = @(
    "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED"
)

$logDirectory = Join-Path $distDirectory "logs"
New-Item -ItemType Directory -Path $logDirectory -Force | Out-Null
$timestamp = Get-Date -Format "yyyyMMdd-HHmmss"
$logPath = Join-Path $logDirectory "run-$timestamp.log"
$latestLogPath = Join-Path $logDirectory "latest.log"
$stdoutPath = Join-Path $logDirectory "run-$timestamp.stdout.tmp"
$stderrPath = Join-Path $logDirectory "run-$timestamp.stderr.tmp"

Write-Host "Log: $logPath"
Write-Host "The console will stay open after the editor exits."
Write-Host ""

$process = Start-Process `
    -FilePath $java17 `
    -ArgumentList ($javaOptions + @("-jar", ('"' + $jarPath + '"'))) `
    -WorkingDirectory $distDirectory `
    -NoNewWindow `
    -Wait `
    -PassThru `
    -RedirectStandardOutput $stdoutPath `
    -RedirectStandardError $stderrPath

$exitCode = $process.ExitCode
@(
    "Xyren Model Editor - by DevilsNerve launch log"
    "Time: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss zzz')"
    "Java: $java17"
    "Java options: $($javaOptions -join ' ')"
    "JAR: $jarPath"
    "Exit code: $exitCode"
    ""
    "===== STANDARD OUTPUT ====="
) | Set-Content -LiteralPath $logPath -Encoding UTF8

if (Test-Path -LiteralPath $stdoutPath) {
    Get-Content -LiteralPath $stdoutPath | Add-Content -LiteralPath $logPath -Encoding UTF8
}

"`n===== STANDARD ERROR =====" | Add-Content -LiteralPath $logPath -Encoding UTF8
if (Test-Path -LiteralPath $stderrPath) {
    Get-Content -LiteralPath $stderrPath | Add-Content -LiteralPath $logPath -Encoding UTF8
}

Copy-Item -LiteralPath $logPath -Destination $latestLogPath -Force
Remove-Item -LiteralPath $stdoutPath, $stderrPath -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "Editor exited with code $exitCode."
Write-Host "Complete log: $logPath"
Write-Host "Latest log:   $latestLogPath"
Write-Host ""
Get-Content -LiteralPath $logPath
exit $exitCode
