param([switch]$Native,[switch]$Preview,[string]$Jdk='D:/Apps/JDK_21')
$ErrorActionPreference='Stop'
$root=Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $root
try {
 $out='build-kiem-tra/redesign/classes'
 $null=New-Item -ItemType Directory -Path $out -Force
 $source=@(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName)
 & (Join-Path $Jdk 'bin/javac.exe') --release 21 -encoding UTF-8 -cp 'lib/*' -d $out $source tests/KiemThuRedesignLichHen.java
 if($LASTEXITCODE -ne 0){throw 'Build failed'}
 $cp="$out;lib/*"
 if($Preview){
  & (Join-Path $Jdk 'bin/java.exe') '-Dfile.encoding=UTF-8' -cp $cp iuh.se.nhom19.gui.KiemThuRedesignLichHen --preview
 } elseif($Native){
  & (Join-Path $Jdk 'bin/java.exe') '-Dfile.encoding=UTF-8' -cp $cp iuh.se.nhom19.gui.KiemThuRedesignLichHen --native 2>&1 | Tee-Object -FilePath build-kiem-tra/redesign/native-tests.log
 } else {
  & (Join-Path $Jdk 'bin/java.exe') '-Dfile.encoding=UTF-8' '-Djava.awt.headless=true' -cp $cp iuh.se.nhom19.gui.KiemThuRedesignLichHen 2>&1 | Tee-Object -FilePath build-kiem-tra/redesign/tests.log
 }
 if($LASTEXITCODE -ne 0){throw 'UI test failed'}
} finally {Pop-Location}
