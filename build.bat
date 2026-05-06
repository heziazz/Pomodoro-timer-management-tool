@echo off
chcp 936 >nul
echo ========================================
echo 番茄时钟任务管理工具 - 打包脚本
echo ========================================
echo.

echo [1/3] 正在清理项目...
call mvn clean
if %errorlevel% neq 0 (
    echo 清理失败！请检查Maven是否正确安装。
    pause
    exit /b 1
)

echo.
echo [2/3] 正在打包项目...
call mvn package -DskipTests
if %errorlevel% neq 0 (
    echo 打包失败！请检查Java和Maven是否正确安装。
    pause
    exit /b 1
)

echo.
echo [3/3] 正在创建EXE安装包...
call mvn jpackage:jpackage
if %errorlevel% neq 0 (
    echo 创建安装包失败！请检查JDK版本是否为17+。
    pause
    exit /b 1
)

echo.
echo ========================================
echo 打包完成！
echo 安装包位置: target\dist\
echo ========================================
pause
