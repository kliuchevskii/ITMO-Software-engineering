#!/bin/sh
set -eu
: "${JBOSS_HOME:?Укажите путь к WildFly с поддержкой Jakarta EE 10}"
api=$(find "$JBOSS_HOME/modules" -name 'jakarta.servlet-api-*.jar' | head -n 1)
[ -f "$api" ] || { echo 'В модулях не найден Jakarta Servlet API' >&2; exit 1; }
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
cp -R src/main/webapp/. "$stage/"
mkdir -p "$stage/WEB-INF/classes" target
javac --release 17 -encoding UTF-8 -cp "$api" -d "$stage/WEB-INF/classes" src/main/java/lab/*.java
jar cf target/lab3.war -C "$stage" .

