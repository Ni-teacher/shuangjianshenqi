param(
 [string]$Jdk=$env:JAVA_HOME,
 [string]$Tools="$env:ANDROID_HOME\build-tools\34.0.0",
 [string]$AndroidJar="$env:ANDROID_HOME\platforms\android-34\android.jar"
)
$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
$env:JAVA_HOME=$Jdk
$env:Path="$Jdk\bin;$Tools;$env:Path"
function Invoke-Checked {param($exe)
 & $exe @args
 if($LASTEXITCODE -ne 0){throw "$exe failed $LASTEXITCODE"}
}
$work=Join-Path $env:TEMP ("duobuild-"+[guid]::NewGuid())
New-Item -ItemType Directory "$work\classes","$work\dex" | Out-Null
Invoke-Checked "$Tools\aapt2.exe" compile --dir res -o "$work\res.zip"
Invoke-Checked "$Tools\aapt2.exe" link -I $AndroidJar --manifest AndroidManifest.xml -o "$work\raw.apk" "$work\res.zip"
$files=(Get-ChildItem src -Filter '*.java').FullName
Invoke-Checked "$Jdk\bin\javac.exe" -parameters -encoding UTF-8 -source 8 -target 8 -bootclasspath "$AndroidJar;$Tools\core-lambda-stubs.jar" "-Xlint:-options" -d "$work\classes" @files
Invoke-Checked "$Jdk\bin\jar.exe" cf "$work\app.jar" -C "$work\classes" .
Invoke-Checked "$Jdk\bin\java.exe" -cp "$Tools\lib\d8.jar" com.android.tools.r8.D8 --min-api 29 --lib $AndroidJar --output "$work\dex" "$work\app.jar"
Invoke-Checked "$Jdk\bin\jar.exe" uf "$work\raw.apk" -C "$work\dex" classes.dex
Invoke-Checked "$Tools\zipalign.exe" -f 4 "$work\raw.apk" "$work\aligned.apk"
$keys="$env:USERPROFILE\.android\duo-local"
New-Item -ItemType Directory -Force $keys | Out-Null
if(!(Test-Path "$keys\pager.p12")){
 [guid]::NewGuid().ToString('N') | Set-Content -Encoding ascii "$keys\pass"
 Invoke-Checked "$Jdk\bin\keytool.exe" -genkeypair -keystore "$keys\pager.p12" "-storepass:file" "$keys\pass" -alias pager -keyalg RSA -keysize 3072 -validity 9000 -dname "CN=Local Pager"
}
Invoke-Checked "$Jdk\bin\java.exe" -jar "$Tools\lib\apksigner.jar" sign --ks "$keys\pager.p12" --ks-pass "file:$keys\pass" --out "$work\Pager.apk" "$work\aligned.apk"
Invoke-Checked "$Jdk\bin\java.exe" -jar "$Tools\lib\apksigner.jar" verify --verbose "$work\Pager.apk"
Copy-Item "$work\Pager.apk" . -Force
Get-FileHash Pager.apk
