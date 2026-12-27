param(
    [ValidateSet("build", "run", "test", "benchmark")]
    [string]$Task = "build",
    [string]$Map = "data/city.txt"
)
$ErrorActionPreference = "Stop"
Push-Location $PSScriptRoot
try {
    New-Item -ItemType Directory -Force build/classes | Out-Null
    $sources = @(Get-ChildItem src -Recurse -Filter *.java | ForEach-Object { $_.FullName })
    $compilerArgs = @("--release", "17", "-encoding", "UTF-8", "-cp", "lib/algs4.jar", "-d", "build/classes") + $sources
    & javac @compilerArgs
    if ($LASTEXITCODE -ne 0) { throw "Compilation failed." }
    $classpath = "build/classes;lib/algs4.jar"
    switch ($Task) {
        "run" { & java -cp $classpath city.Main $Map }
        "test" { & java -cp $classpath city.CityTests }
        "benchmark" { & java -Xmx512m -cp $classpath city.Benchmark }
    }
    if ($LASTEXITCODE -ne 0) { throw "Java command failed." }
} finally {
    Pop-Location
}
