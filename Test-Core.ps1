param([string]$Jdk=$env:JAVA_HOME)
$ErrorActionPreference='Stop'
if (!$Jdk) { throw 'Set JAVA_HOME to JDK 21' }
$out=Join-Path ([IO.Path]::GetTempPath()) ("duokey-tests-"+[guid]::NewGuid())
New-Item -ItemType Directory -Path $out | Out-Null
Push-Location $PSScriptRoot
try {
    $files=@('Actions','Geometry','Hid','Keys','Plan','Press') | ForEach-Object { "src/$_.java" }
    $tests=Get-ChildItem tests -Filter '*Test.java'
    $sources=$files+$tests.FullName
    & "$Jdk/bin/javac" -encoding UTF-8 -d $out @sources
    if ($LASTEXITCODE) { throw 'Compilation failed' }
    foreach ($test in $tests) {
        & "$Jdk/bin/java" -ea -cp $out "local.pager.duo.$($test.BaseName)"
        if ($LASTEXITCODE) { throw "$($test.Name) failed" }
    }
} finally { Pop-Location }
