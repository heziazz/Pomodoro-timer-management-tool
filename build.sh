#!/bin/bash
echo "正在构建项目..."
mvn clean package -DskipTests

echo "正在创建安装包..."
mvn jpackage:jpackage

echo "打包完成！"
echo "安装包位置: target/dist/"
