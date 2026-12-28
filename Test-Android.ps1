param([string]$Jdk=$env:JAVA_HOME,[string]$AndroidJar="$env:ANDROID_HOME\platforms\android-34\android.jar")
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$d="$env:LOCALAPPDATA\PagerAndroid"
$cp="$d\classes;$d\jars\*"
& "$Jdk\bin\javac.exe" -proc:none -encoding UTF-8 -d "$d\classes" -cp "$AndroidJar;$cp" src/*.java tests/android/*.java
if($LASTEXITCODE){throw 'Compilation failed'}
& "$Jdk\bin\java.exe" "-Drobolectric.dependency.dir=$d\jars" -cp $cp org.junit.runner.JUnitCore local.pager.duo.MapperTest
if($LASTEXITCODE){throw 'Regression test failed'}
