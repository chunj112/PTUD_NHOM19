param(
    [switch]$SQL,
    [string]$Jdk = 'D:/Apps/JDK_21'
)

$ErrorActionPreference = 'Stop'
$duAn = Split-Path -Parent $PSScriptRoot
$dauRa = Join-Path $duAn 'build-kiem-tra/prompt01/classes'
$null = New-Item -ItemType Directory -Path $dauRa -Force
Push-Location -LiteralPath $duAn
try {
    $nguon = @(Get-ChildItem src -Recurse -Filter '*.java' | ForEach-Object FullName)
    $kiemThu = @('tests/KiemThuGUIPrompt01.java', 'tests/KiemThuSQLPrompt01.java')
    & (Join-Path $Jdk 'bin/javac.exe') --release 21 -encoding UTF-8 -cp 'lib/*' -d $dauRa $nguon $kiemThu
    if ($LASTEXITCODE -ne 0) { throw 'Biên dịch thất bại.' }
    $classpath = "$dauRa;lib/*"
    & (Join-Path $Jdk 'bin/java.exe') '-Dfile.encoding=UTF-8' '-Djava.awt.headless=true' -cp $classpath KiemThuGUIPrompt01
    if ($LASTEXITCODE -ne 0) { throw 'Kiểm thử Swing thất bại.' }
    if ($SQL) {
        & (Join-Path $Jdk 'bin/java.exe') '-Dfile.encoding=UTF-8' -cp $classpath KiemThuSQLPrompt01
        if ($LASTEXITCODE -ne 0) { throw 'Kiểm thử bảng tạm SQL thất bại.' }
    }
} finally {
    Pop-Location
}
