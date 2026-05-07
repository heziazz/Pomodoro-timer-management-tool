@echo off
chcp 65001 >nul
setlocal enabledelayedexpansion

echo ========================================
echo 番茄时钟任务管理工具 - 一键打包脚本
echo ========================================
echo.

:: 检查Java环境
echo [1/3] 检查Java环境...
java -version >nul 2>&1
if errorlevel 1 (
    echo 错误: 未找到Java，请安装JDK 17或更高版本
    pause
    exit /b 1
)
for /f "tokens=3" %%g in ('java -version 2^>^&1 ^| findstr /i "version"') do (
    set JAVA_VERSION=%%g
)
set JAVA_VERSION=%JAVA_VERSION:"=%
echo Java版本: %JAVA_VERSION%

:: 检查Maven环境
echo [2/3] 检查Maven环境...
mvn -version >nul 2>&1
if errorlevel 1 (
    echo 错误: 未找到Maven，请安装Maven 3.6或更高版本
    pause
    exit /b 1
)
echo Maven已就绪

:: 清理并打包
echo [3/3] 清理并编译项目...
call mvn clean package -DskipTests
if errorlevel 1 (
    echo 错误: 编译失败
    pause
    exit /b 1
)

echo.
echo ========================================
echo 打包完成！
echo JAR文件位置: target\pomodoro-task-manager-1.0.0.jar
echo.
echo 运行命令: java -jar target\pomodoro-task-manager-1.0.0.jar
echo ========================================
echo.
pause