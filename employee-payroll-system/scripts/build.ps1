$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
$OutDir = Join-Path $ProjectRoot "out"

function Resolve-JavaTool($toolName) {
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\$toolName.exe"
        if (Test-Path $candidate) { return $candidate }
    }
    $jdk21 = "C:\Program Files\Java\jdk-21.0.6\bin\$toolName.exe"
    if (Test-Path $jdk21) { return $jdk21 }
    $cmd = Get-Command $toolName -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    throw "Could not find $toolName. Ensure JDK 17+ is installed or JAVA_HOME is set."
}

$Javac = Resolve-JavaTool "javac"

if (Test-Path $OutDir) {
    Remove-Item -Recurse -Force $OutDir
}
New-Item -ItemType Directory -Path $OutDir | Out-Null

$Sources = @()
$Sources += Get-ChildItem -Path (Join-Path $ProjectRoot "src") -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }
$Sources += Get-ChildItem -Path (Join-Path $ProjectRoot "test") -Filter "*.java" -Recurse | ForEach-Object { $_.FullName }

& $Javac -encoding UTF-8 -d $OutDir $Sources
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

Write-Output "Compiled $($Sources.Count) Java source files into $OutDir"
