$ErrorActionPreference = "Stop"

$ProjectRoot = Split-Path -Parent $PSScriptRoot
& (Join-Path $PSScriptRoot "build.ps1")
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

function Resolve-JavaTool($toolName) {
    if ($env:JAVA_HOME) {
        $candidate = Join-Path $env:JAVA_HOME "bin\$toolName.exe"
        if (Test-Path $candidate) { return $candidate }
    }
    $jdk21 = "C:\Program Files\Java\jdk-21.0.6\bin\$toolName.exe"
    if (Test-Path $jdk21) { return $jdk21 }
    $cmd = Get-Command $toolName -ErrorAction SilentlyContinue
    if ($cmd) { return $cmd.Source }
    throw "Could not find $toolName."
}

$Java = Resolve-JavaTool "java"
$OutDir = Join-Path $ProjectRoot "out"
$LibDir = Join-Path $ProjectRoot "lib"

$Classpath = $OutDir
if (Test-Path $LibDir) {
    $Classpath = "$OutDir;$LibDir\*"
}

Push-Location $ProjectRoot
try {
    & $Java -cp $Classpath com.cognizant.payroll.Main @args
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
