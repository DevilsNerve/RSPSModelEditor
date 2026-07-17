[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"

$version = "3.24.0"
$expectedSha256 = "6B4829EB01051741F65A6B668B3DE9FF60403AC2B683F45C5D466A84327FC36A"
$toolsDirectory = Join-Path $PSScriptRoot "tools"
$target = Join-Path $toolsDirectory "ecj-$version.jar"
$temporary = "$target.download"
$uri = "https://repo1.maven.org/maven2/org/eclipse/jdt/ecj/$version/ecj-$version.jar"

New-Item -ItemType Directory -Force -Path $toolsDirectory | Out-Null

if (Test-Path -LiteralPath $target) {
    $currentHash = (Get-FileHash -LiteralPath $target -Algorithm SHA256).Hash
    if ($currentHash -eq $expectedSha256) {
        Write-Host "Pinned Eclipse compiler is already installed: $target"
        exit 0
    }
    throw "Existing compiler has the wrong SHA-256: $currentHash"
}

try {
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    Write-Host "Downloading Eclipse Compiler for Java $version..."
    Invoke-WebRequest -UseBasicParsing -Uri $uri -OutFile $temporary
    $downloadedHash = (Get-FileHash -LiteralPath $temporary -Algorithm SHA256).Hash
    if ($downloadedHash -ne $expectedSha256) {
        throw "Compiler SHA-256 mismatch. Expected $expectedSha256, received $downloadedHash."
    }
    Move-Item -LiteralPath $temporary -Destination $target
    Write-Host "Installed and verified: $target"
}
finally {
    Remove-Item -LiteralPath $temporary -Force -ErrorAction SilentlyContinue
}
