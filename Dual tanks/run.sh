#!/bin/sh
# Compile et lance Dual Tanks (nécessite un JDK 8 ou plus récent)
cd "$(dirname "$0")" || exit 1
mkdir -p bin
javac -encoding UTF-8 -d bin src/*.java || exit 1
exec java -cp bin Main
