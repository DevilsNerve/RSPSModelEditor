[CmdletBinding()]
param(
    [string]$OriginalJar = "",
    [string]$OutputJar = ""
)

$ErrorActionPreference = "Stop"

$buildRoot = $PSScriptRoot
$distRoot = Join-Path $buildRoot "dist"
$java15Jar = Join-Path $distRoot "Xyren Model Editor - DevilsNerve.jar"
if ([string]::IsNullOrWhiteSpace($OutputJar)) {
    $OutputJar = Join-Path $distRoot "Xyren Model Editor - DevilsNerve Java17.jar"
}
$java17Jar = $OutputJar
$workRoot = Join-Path $buildRoot "build\java17-classes"

$buildArguments = @{}
if (-not [string]::IsNullOrWhiteSpace($OriginalJar)) {
    $buildArguments.OriginalJar = $OriginalJar
}
& (Join-Path $buildRoot "build.ps1") @buildArguments
if ($LASTEXITCODE -ne 0) {
    throw "The Java 15 source compilation stage failed."
}

$javaCandidates = @()
if ($env:JAVA_HOME) {
    $javaCandidates += Join-Path $env:JAVA_HOME "bin\java.exe"
}
$javaCandidates += @(Get-Command java.exe -All -ErrorAction SilentlyContinue | ForEach-Object { $_.Source })
$javaCandidates += @(
    "C:\Program Files\Microsoft\jdk-11.0.12.7-hotspot\bin\java.exe",
    "C:\Program Files\JetBrains\PhpStorm 2023.3.4\jbr\bin\java.exe"
)
$javaTool = $javaCandidates | Select-Object -Unique | Where-Object {
    if (-not (Test-Path -LiteralPath $_)) {
        return $false
    }
    $candidateBin = Split-Path -Parent $_
    return (Test-Path -LiteralPath (Join-Path $candidateBin "jar.exe")) -and
        (Test-Path -LiteralPath (Join-Path $candidateBin "javap.exe"))
} | Select-Object -First 1
$javaBin = if ($javaTool) { Split-Path -Parent $javaTool } else { $null }
$jarTool = if ($javaBin) { Join-Path $javaBin "jar.exe" } else { $null }
$javapTool = if ($javaBin) { Join-Path $javaBin "javap.exe" } else { $null }
if (-not $javaTool -or -not (Test-Path -LiteralPath $jarTool) -or -not (Test-Path -LiteralPath $javapTool)) {
    throw "A Java toolchain containing java, jar, and javap is required."
}

if (Test-Path -LiteralPath $workRoot) {
    Remove-Item -LiteralPath $workRoot -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $workRoot | Out-Null
Push-Location $workRoot
try {
    & $jarTool "xf" $java15Jar "editor"
    if ($LASTEXITCODE -ne 0) {
        throw "Could not extract application classes from the Java 15 build."
    }
}
finally {
    Pop-Location
}

$patched = 0
$classFiles = Get-ChildItem -LiteralPath (Join-Path $workRoot "editor") -Recurse -File -Filter "*.class"
foreach ($classFile in $classFiles) {
    $bytes = [IO.File]::ReadAllBytes($classFile.FullName)
    if ($bytes.Length -ge 8 -and
        $bytes[4] -eq 255 -and $bytes[5] -eq 255 -and
        $bytes[6] -eq 0 -and $bytes[7] -eq 59) {
        # Java 15 marked every class as preview because records were enabled.
        # Java 17 supports records as a finalized feature, so normalize the
        # preview-only minor version while preserving the original bytecode.
        $bytes[4] = 0
        $bytes[5] = 0
        [IO.File]::WriteAllBytes($classFile.FullName, $bytes)
        $patched++
    }
}

if ($patched -ne 216) {
    throw "Expected to normalize 216 application classes, but normalized $patched."
}

Copy-Item -LiteralPath $java15Jar -Destination $java17Jar -Force

Push-Location $workRoot
try {
    $entries = Get-ChildItem -LiteralPath ".\editor" -Recurse -File -Filter "*.class" |
        ForEach-Object { $_.FullName.Substring($workRoot.Length + 1).Replace("\", "/") }
    & $jarTool "uf" $java17Jar $entries
    if ($LASTEXITCODE -ne 0) {
        throw "Could not update the Java 17-compatible JAR."
    }
}
finally {
    Pop-Location
}

$versions = & $javapTool -verbose -classpath $java17Jar editor.StartWindowApplication editor.ModelApplication 2>&1
$versionText = $versions -join "`n"
if ($versionText -notmatch "minor version:\s+0" -or $versionText -notmatch "major version:\s+59") {
    throw "The Java 17 compatibility metadata was not written correctly."
}

$hash = Get-FileHash -LiteralPath $java17Jar -Algorithm SHA256
Write-Host "Java 17 build complete: $java17Jar"
Write-Host "Normalized application classes: $patched"
Write-Host "SHA-256: $($hash.Hash)"
