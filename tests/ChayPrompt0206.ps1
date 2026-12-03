param([switch]$SQL,[string]$Jdk='D:/Apps/JDK_21')
$ErrorActionPreference='Stop'
$duAn=Split-Path -Parent $PSScriptRoot
Push-Location -LiteralPath $duAn
try {
 $dauRa=Join-Path $duAn 'build-kiem-tra/prompt0206/classes'
 $null=New-Item -ItemType Directory -Path $dauRa -Force
 $nguon=@(Get-ChildItem src,tests -Recurse -Filter '*.java' | ForEach-Object FullName)
 & (Join-Path $Jdk 'bin/javac.exe') --release 21 -encoding UTF-8 -cp 'lib/*' -d $dauRa $nguon
 if($LASTEXITCODE -ne 0){throw 'Build failed'}
 $cp="$dauRa;lib/*"
 foreach($lop in @('KiemThuGUIPrompt01','KiemThuPrompt02','KiemThuPrompt03','KiemThuPrompt04','KiemThuPrompt05','KiemThuPrompt06','iuh.se.nhom19.bus.KiemThuXepCa')) {
  & (Join-Path $Jdk 'bin/java.exe') '-Dfile.encoding=UTF-8' '-Djava.awt.headless=true' -cp $cp $lop 2>&1 | Tee-Object -FilePath "build-kiem-tra/prompt0206/$lop.log"
  if($LASTEXITCODE -ne 0){throw "FAIL $lop"}
 }
 if($SQL){
  & (Join-Path $Jdk 'bin/java.exe') '-Dfile.encoding=UTF-8' -cp $cp KiemThuSQLPrompt0206 2>&1 | Tee-Object -FilePath 'build-kiem-tra/prompt0206/sql.log'
  if($LASTEXITCODE -ne 0){throw 'SQL temporary table tests failed'}
 }
} finally {Pop-Location}
