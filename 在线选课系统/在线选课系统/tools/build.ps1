# ============================================================
#  编译 & 部署脚本（VS Code 任务调用，也可命令行直接跑）
#
#  用法：
#    powershell -ExecutionPolicy Bypass -File tools\build.ps1              # 编译 + 部署
#    powershell -ExecutionPolicy Bypass -File tools\build.ps1 -CompileOnly # 只编译
#    powershell -ExecutionPolicy Bypass -File tools\build.ps1 -AppName elective
# ============================================================
param(
    [switch]$CompileOnly,
    [string]$AppName = 'elective'
)

$ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}

# ---------- 路径 ----------
$root = Split-Path $PSScriptRoot -Parent      # 工程根目录
$srcDir     = Join-Path $root 'src'
$webDir     = Join-Path $root 'web'
$classesDir = Join-Path $webDir 'WEB-INF\classes'

$JAVA_HOME = $env:JAVA_HOME
if (-not $JAVA_HOME -or -not (Test-Path (Join-Path $JAVA_HOME 'bin\javac.exe'))) {
    $JAVA_HOME = 'D:\development tools\jdk-21'
}
$CATALINA_HOME = $env:CATALINA_HOME
if (-not $CATALINA_HOME -or -not (Test-Path (Join-Path $CATALINA_HOME 'bin\catalina.bat'))) {
    $CATALINA_HOME = 'D:\development tools\apache-tomcat-9.0.125'
}

$javac = Join-Path $JAVA_HOME 'bin\javac.exe'
if (-not (Test-Path $javac)) { throw "找不到 javac: $javac （请检查 JAVA_HOME）" }

Write-Host "工程目录 : $root"
Write-Host "JDK      : $JAVA_HOME"
Write-Host "Tomcat   : $CATALINA_HOME"

# ---------- 编译 ----------
# classpath：Servlet API 由 Tomcat 提供，编译期需要；运行时由 Tomcat 加载
$cpItems = @(
    (Join-Path $CATALINA_HOME 'lib\servlet-api.jar'),
    (Join-Path $CATALINA_HOME 'lib\jsp-api.jar'),
    (Join-Path $CATALINA_HOME 'lib\el-api.jar'),
    (Join-Path $CATALINA_HOME 'lib\mysql-connector-j-8.4.0.jar')
) | Where-Object { Test-Path $_ }
$cp = $cpItems -join ';'

if (-not (Test-Path $classesDir)) { New-Item -ItemType Directory -Path $classesDir -Force | Out-Null }

$javaFiles = @()
if (Test-Path $srcDir) {
    $javaFiles = Get-ChildItem $srcDir -Filter *.java -Recurse -File
}

if ($javaFiles.Count -eq 0) {
    Write-Host "`n[提示] src 目录下还没有 .java 文件，跳过编译。" -ForegroundColor Yellow
} else {
    Write-Host "`n编译 $($javaFiles.Count) 个 Java 文件 ..." -ForegroundColor Cyan
    # 直接把文件列表传给 javac。
    # 不要用 @argfile：argfile 按系统 ANSI 代码页(GBK)读取，工程路径含中文时会报
    # “无效文件名”，而直接传参走的是 Unicode 命令行，中文路径没问题。
    & $javac -encoding UTF-8 -d $classesDir -cp $cp $javaFiles.FullName
    if ($LASTEXITCODE -ne 0) { throw "编译失败（退出码 $LASTEXITCODE）" }
    Write-Host "编译成功 -> $classesDir" -ForegroundColor Green
}

if ($CompileOnly) { Write-Host "`n仅编译模式，结束。" -ForegroundColor Gray; exit 0 }

# ---------- 部署到 Tomcat ----------
$target = Join-Path $CATALINA_HOME "webapps\$AppName"
Write-Host "`n部署到: $target" -ForegroundColor Cyan
New-Item -ItemType Directory -Path $target -Force | Out-Null
# /MIR 镜像复制：目标里的旧文件会被清理，避免残留 class
robocopy $webDir $target /MIR /NFL /NDL /NJH /NJS /R:1 /W:1 | Out-Null
if ($LASTEXITCODE -ge 8) { throw "部署复制失败（robocopy 退出码 $LASTEXITCODE）" }

# 清掉 Tomcat 对旧 JSP 的编译缓存，保证改动立即生效
$workDir = Join-Path $CATALINA_HOME "work\Catalina\localhost\$AppName"
if (Test-Path $workDir) {
    Remove-Item $workDir -Recurse -Force -ErrorAction SilentlyContinue
    Write-Host '已清除 JSP 编译缓存' -ForegroundColor Gray
}

Write-Host "`n访问地址: http://127.0.0.1:8080/$AppName/" -ForegroundColor Green
Write-Host '（Tomcat 需处于运行状态：tools\start-tomcat.bat）' -ForegroundColor Gray
