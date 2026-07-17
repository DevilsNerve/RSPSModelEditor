[CmdletBinding()]
param(
    [string]$OriginalJar = "",
    [string]$OutputJar = ""
)

$ErrorActionPreference = "Stop"

$buildRoot = $PSScriptRoot
$sourceRoot = Join-Path $buildRoot "src\main\java\editor"
$resourceRoot = Join-Path $buildRoot "src\main\resources"
$compilerJar = Join-Path $buildRoot "tools\ecj-3.24.0.jar"
$classesRoot = Join-Path $buildRoot "build\classes"
$distRoot = Join-Path $buildRoot "dist"

if ([string]::IsNullOrWhiteSpace($OriginalJar)) {
    $OriginalJar = Join-Path $buildRoot "original\Suics Editor.jar"
}
if ([string]::IsNullOrWhiteSpace($OutputJar)) {
    $OutputJar = Join-Path $distRoot "Xyren Model Editor - DevilsNerve.jar"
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
if (-not (Test-Path -LiteralPath $OriginalJar)) {
    throw "Original JAR not found: $OriginalJar"
}
if (-not (Test-Path -LiteralPath $compilerJar)) {
    throw "Pinned Eclipse compiler not found: $compilerJar. Run .\setup-tools.ps1 first."
}

$sources = @(
    (Join-Path $sourceRoot "StartWindowApplication.java"),
    (Join-Path $sourceRoot "ModelApplication.java"),
    (Join-Path $sourceRoot "model\definition\TextureDefs.java"),
    (Join-Path $sourceRoot "model\definition\ItemDefs.java"),
    (Join-Path $sourceRoot "loaders\codec\decode\impl\ItemDefinitionDecoder317.java"),
    (Join-Path $sourceRoot "controllers\ModelController.java"),
    (Join-Path $sourceRoot "controllers\StartWindowController.java"),
    (Join-Path $sourceRoot "loaders\Cache.java"),
    (Join-Path $sourceRoot "scenes\StageManager.java")
)
$startWindowResource = Join-Path $resourceRoot "fxml\startwindow.fxml"
$modelSceneResource = Join-Path $resourceRoot "fxml\modelscene.fxml"
foreach ($source in $sources) {
    if (-not (Test-Path -LiteralPath $source)) {
        throw "Source file not found: $source"
    }
}
foreach ($source in $sources[0..1]) {
    $sourceText = Get-Content -LiteralPath $source -Raw
    if ($sourceText -notmatch [regex]::Escape("Xyren Model Editor - by DevilsNerve")) {
        throw "Expected DevilsNerve title is missing from: $source"
    }
}
$textureSourceText = Get-Content -LiteralPath $sources[2] -Raw
if ($textureSourceText -notmatch 'RSTexture\.decode\(var3, var9\.getId\(\), 0, false\)') {
    throw "Expected standard 317 texture decoding fix is missing from: $($sources[2])"
}
$itemSourceText = Get-Content -LiteralPath $sources[3] -Raw
if ($itemSourceText -notmatch 'archive\.file\("obj\.dat"\)') {
    throw "Expected 317 item definition loader is missing from: $($sources[3])"
}
$itemDecoderSourceText = Get-Content -LiteralPath $sources[4] -Raw
if ($itemDecoderSourceText -notmatch 'case 121:') {
    throw "Expected Trinity item opcode support is missing from: $($sources[4])"
}
$controllerSourceText = Get-Content -LiteralPath $sources[5] -Raw
if ($controllerSourceText -notmatch 'contains\(query\)') {
    throw "Expected name-search fix is missing from: $($sources[5])"
}
if ($controllerSourceText -notmatch 'loadCacheMenuItem' -or $controllerSourceText -notmatch 'saveModel\(\)') {
    throw "Expected File menu wiring is missing from: $($sources[5])"
}
$startControllerSourceText = Get-Content -LiteralPath $sources[6] -Raw
if ($startControllerSourceText -notmatch 'LAST_CACHE_PATH_KEY') {
    throw "Expected remembered cache path support is missing from: $($sources[6])"
}
if (-not (Test-Path -LiteralPath $startWindowResource)) {
    throw "Start window resource not found: $startWindowResource"
}
if (-not (Test-Path -LiteralPath $modelSceneResource)) {
    throw "Model scene resource not found: $modelSceneResource"
}
$modelSceneResourceText = Get-Content -LiteralPath $modelSceneResource -Raw
if ($modelSceneResourceText -notmatch 'fx:id="loadCacheMenuItem"' -or $modelSceneResourceText -notmatch 'fx:id="settingsMenuItem"') {
    throw "Expected File menu resource IDs are missing from: $modelSceneResource"
}

if (Test-Path -LiteralPath $classesRoot) {
    Remove-Item -LiteralPath $classesRoot -Recurse -Force
}
New-Item -ItemType Directory -Force -Path $classesRoot, $distRoot | Out-Null

$compilerArguments = @(
    "-jar", $compilerJar,
    "-15", "--enable-preview",
    "-encoding", "UTF-8",
    "-classpath", $OriginalJar,
    "-d", $classesRoot
) + $sources

Write-Host "Compiling modified Java 15 preview classes..."
& $javaTool @compilerArguments
if ($LASTEXITCODE -ne 0) {
    throw "Compilation failed with exit code $LASTEXITCODE."
}

$startWindowResourceTarget = Join-Path $classesRoot "fxml\startwindow.fxml"
New-Item -ItemType Directory -Force -Path (Split-Path -Parent $startWindowResourceTarget) | Out-Null
Copy-Item -LiteralPath $startWindowResource -Destination $startWindowResourceTarget -Force
$modelSceneResourceTarget = Join-Path $classesRoot "fxml\modelscene.fxml"
Copy-Item -LiteralPath $modelSceneResource -Destination $modelSceneResourceTarget -Force

$compiledClasses = @(
    (Join-Path $classesRoot "editor\StartWindowApplication.class"),
    (Join-Path $classesRoot "editor\ModelApplication.class"),
    (Join-Path $classesRoot "editor\model\definition\TextureDefs.class"),
    (Join-Path $classesRoot "editor\model\definition\ItemDefs.class"),
    (Join-Path $classesRoot "editor\loaders\codec\decode\impl\ItemDefinitionDecoder317.class"),
    (Join-Path $classesRoot "editor\controllers\ModelController.class"),
    (Join-Path $classesRoot "editor\controllers\ModelController`$1.class"),
    (Join-Path $classesRoot "editor\controllers\StartWindowController.class"),
    (Join-Path $classesRoot "editor\loaders\Cache.class"),
    (Join-Path $classesRoot "editor\scenes\StageManager.class"),
    (Join-Path $classesRoot "editor\scenes\StageManager`$StageData.class")
)
foreach ($compiledClass in $compiledClasses) {
    if (-not (Test-Path -LiteralPath $compiledClass)) {
        throw "Expected class was not produced: $compiledClass"
    }
}

Copy-Item -LiteralPath $OriginalJar -Destination $OutputJar -Force

Push-Location $classesRoot
try {
    & $jarTool "uf" $OutputJar `
        "editor/StartWindowApplication.class" `
        "editor/ModelApplication.class" `
        "editor/model/definition/TextureDefs.class" `
        "editor/model/definition/ItemDefs.class" `
        "editor/loaders/codec/decode/impl/ItemDefinitionDecoder317.class" `
        "editor/controllers/ModelController.class" `
        'editor/controllers/ModelController$1.class' `
        "editor/controllers/StartWindowController.class" `
        "editor/loaders/Cache.class" `
        "editor/scenes/StageManager.class" `
        'editor/scenes/StageManager$StageData.class' `
        "fxml/startwindow.fxml" `
        "fxml/modelscene.fxml"
    if ($LASTEXITCODE -ne 0) {
        throw "JAR update failed with exit code $LASTEXITCODE."
    }
}
finally {
    Pop-Location
}

$verification = & $javapTool -classpath $OutputJar -c editor.StartWindowApplication editor.ModelApplication 2>&1
if ($LASTEXITCODE -ne 0) {
    throw "Bytecode verification failed."
}
$verificationText = $verification -join "`n"
if ($verificationText -notmatch [regex]::Escape("Xyren Model Editor - by DevilsNerve")) {
    throw "The rebuilt JAR does not contain the expected title."
}
$rejectedBrand = "Cracked By " + "Masque"
if ($verificationText -match [regex]::Escape($rejectedBrand)) {
    throw "The rebuilt classes still contain the old title."
}

$outputHash = Get-FileHash -LiteralPath $OutputJar -Algorithm SHA256
Write-Host "Build complete: $OutputJar"
Write-Host "SHA-256: $($outputHash.Hash)"
