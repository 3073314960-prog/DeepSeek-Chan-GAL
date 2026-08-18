@echo off
chcp 65001 >nul
setlocal
title DeepSeek Chan GAL

echo ================================================
echo   DeepSeek Chan GAL  一键启动
echo ================================================
echo.

rem ---- 查找 Java（优先 JAVA_HOME，其次 PATH）----
set "JAVA_CMD="
if defined JAVA_HOME (
    if exist "%JAVA_HOME%\bin\java.exe" (
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    )
)
if not defined JAVA_CMD (
    where java >nul 2>nul
    if not errorlevel 1 set "JAVA_CMD=java"
)

if not defined JAVA_CMD (
    echo [错误] 没有检测到 Java。
    echo.
    echo 请先安装 JDK 21 ^(LTS^)：
    echo   1. 打开 https://adoptium.net/ 下载并安装 Temurin 21
    echo   2. 或命令行执行：winget install EclipseAdoptium.Temurin.21.JDK
    echo   3. 安装后重新打开本窗口再双击运行
    echo.
    pause
    exit /b 1
)

echo 正在启动，首次运行会自动下载 Gradle（约 130MB），请耐心等待...
echo.

call gradlew.bat run

if errorlevel 1 (
    echo.
    echo [错误] 启动失败，请把上面的错误信息截图反馈给我们。
    echo.
    pause
)

endlocal
