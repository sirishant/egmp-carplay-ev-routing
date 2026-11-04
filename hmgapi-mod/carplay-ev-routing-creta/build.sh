#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-or-later
# Builds the Creta package from this repository's shared sources into <package dir>.
# HMG-API's tools/mkmodpkg.sh runs it from the HMG-API checkout (after ./build.sh there):
#   tools/mkmodpkg.sh <this folder> <author key>
set -e
PKG=${1:?usage: build.sh <package dir>}
R=$(cd -P "$(dirname "$0")/../.." && pwd)
. ./tools/env.sh
[ -d out/classes ] || { echo "build HMG-API first"; exit 1; }
JH=${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}
W=$(mktemp -d); trap 'rm -rf "$W"' EXIT
mkdir -p "$W/stubs" "$W/classes" "$PKG/files" "$PKG/recipes" "$PKG/profiles"
# Java: hooks.jar (the car's iAP2 classes are compile-only stubs)
javac --release 8 -Xlint:-options -nowarn -cp "$ANDROID_JAR" -d "$W/stubs" $(find "$R/stubs" -name '*.java')
javac --release 8 -Xlint:-options -nowarn -cp "$ANDROID_JAR:out/classes:$W/stubs" -d "$W/classes" $(find "$R/src/java" -name '*.java')
"$D8" --release --min-api 19 --lib "$ANDROID_JAR" --classpath out/classes --classpath "$W/stubs" \
    --output "$PKG/hooks.jar" $(find "$W/classes" -name '*.class')
# Native: libcarplayev.so, linked against a stand-in libdl (the car's own is used at run time)
ARM="--target=armv7a-linux-androideabi -mthumb -march=armv7-a -mfloat-abi=soft -Os -ffreestanding -fno-builtin -fno-stack-protector -fno-unwind-tables -fno-asynchronous-unwind-tables"
echo 'void *dlopen(const char *p,int f){return 0;} void *dlsym(void *h,const char *s){return 0;}' > "$W/dl.c"
clang $ARM -fPIC -c "$W/dl.c" -o "$W/dl.o" && ld.lld -shared -soname libdl.so -o "$W/libdl.so" "$W/dl.o"
clang $ARM -fPIC -fvisibility=hidden -I"$R/src/native/compat" -I"$JH/include" -I"$JH/include/linux" -Wall -Wextra -Werror \
    -c "$R/src/native/bridge_jni.c" -o "$W/bridge_jni.o"
ld.lld -shared --no-undefined --hash-style=sysv -z now -soname libcarplayev.so --build-id=none \
    -o "$PKG/files/libcarplayev.so" "$W/bridge_jni.o" "$W/libdl.so"
cp "$R/recipes/native-fc7.recipe" "$PKG/recipes/"
cp "$R/vehicles/hyundai/creta-electric/ind-51kwh/profile.json" "$PKG/profiles/creta.json"
cp "$R/LICENSE" "$R/NOTICE.md" "$PKG/"
