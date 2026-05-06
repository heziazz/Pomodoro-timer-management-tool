@echo off
echo 正在构建项目...
call mvn clean package -DskipTests

echo 正在创建EXE安装包...
call mvn jpackage:jpackage

echo 打包完成！
echo 安装包位置: target/dist/
pause
