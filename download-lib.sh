#!/usr/bin/env bash
set -e
mkdir -p lib
JAR_URL="https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.46.1.0/sqlite-jdbc-3.46.1.0.jar"
echo "Mengunduh sqlite-jdbc-3.46.1.0.jar ke folder lib/ ..."
wget -q --show-progress -O lib/sqlite-jdbc-3.46.1.0.jar "$JAR_URL"
echo "Selesai! Driver SQLite siap digunakan."
