#!/bin/sh
# Runs the same cases in every language and checks that all outputs match the Python reference.
# Needs: python3, g++, go, java 11+, node, tsc. Author: Amer Karim.
set -e
cd "$(dirname "$0")"
mkdir -p build
python3 python/projectile.py cases.txt > build/python.txt
g++ -O2 -o build/projectile cpp/projectile.cpp && build/projectile cases.txt > build/cpp.txt
(cd go && go run main.go ../cases.txt) > build/go.txt
java java/Projectile.java cases.txt > build/java.txt
node js/projectile.js cases.txt > build/js.txt
tsc --target es2020 --module commonjs --outDir build/ts ts/projectile.ts && node build/ts/projectile.js cases.txt > build/ts.txt
ok=1
for l in cpp go java js ts; do
  if diff -q build/python.txt build/$l.txt >/dev/null; then echo "$l: matches python"; else echo "$l: DIFFERENT"; ok=0; fi
done
cat build/python.txt
[ $ok = 1 ] && echo "ALL LANGUAGES AGREE"
