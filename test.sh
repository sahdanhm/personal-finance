#!/usr/bin/env bash
set -e
if [ ! -f lib/sqlite-jdbc-3.46.1.0.jar ] && [ -z "$(ls lib/*.jar 2>/dev/null)" ]; then
    echo "Driver SQLite belum ada. Menjalankan download-lib.sh..."
    bash download-lib.sh
fi
mkdir -p build
echo "Mengompilasi source code Java..."
find src -name "*.java" > sources.txt
javac -cp "lib/*" -d build @sources.txt
rm -f sources.txt
echo "Menjalankan Pengujian Otomatis (TC-01 s.d. TC-11 + NFR-04)..."
java -cp "build:lib/*" com.financesim.test.PengujianOtomatis
