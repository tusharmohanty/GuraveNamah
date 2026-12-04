#!/usr/bin/env bash
# Fetch the pinned Swiss Ephemeris release, build it unmodified, and link the JNI bridge.
# Usage: native/build.sh [output-dir]   (default: ephemeris-service/build/native)
# Output: <out>/libswejni.so and <out>/ephe/{sepl_18,semo_18,seas_18}.se1 (1800-2400 CE)
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
# shellcheck source=/dev/null
source "$here/swisseph.version"
out="${1:-$here/../build/native}"
mkdir -p "$out"
out="$(cd "$out" && pwd)"
src="$out/swisseph-src"

if [ ! -d "$src/.git" ]; then
  git -c advice.detachedHead=false clone --quiet --depth 1 --branch "$SWISSEPH_TAG" "$SWISSEPH_REPO" "$src"
fi
actual="$(git -C "$src" rev-parse HEAD)"
if [ "$actual" != "$SWISSEPH_COMMIT" ]; then
  echo "Swiss Ephemeris checkout is $actual, expected $SWISSEPH_COMMIT ($SWISSEPH_TAG)" >&2
  exit 1
fi
if [ -n "$(git -C "$src" status --porcelain --untracked-files=no)" ]; then
  echo "Swiss Ephemeris source has local modifications; refusing to build" >&2
  exit 1
fi

java_home="${JAVA_HOME:-$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")}"
os="$(uname -s | tr '[:upper:]' '[:lower:]')"
objdir="$out/obj"
mkdir -p "$objdir"
CFLAGS="-O2 -fPIC -Wall"
for f in swedate swehouse swejpl swemmoon swemplan sweph swephlib swecl swehel; do
  cc $CFLAGS -c "$src/$f.c" -o "$objdir/$f.o"
done
cc $CFLAGS -I"$src" -I"$java_home/include" -I"$java_home/include/$os" \
  -c "$here/swe_jni.c" -o "$objdir/swe_jni.o"
ext=so; [ "$os" = darwin ] && ext=dylib
cc -shared -o "$out/libswejni.$ext" "$objdir"/*.o -lm

mkdir -p "$out/ephe"
for f in sepl_18.se1 semo_18.se1 seas_18.se1; do cp "$src/ephe/$f" "$out/ephe/"; done
echo "Built $out/libswejni.$ext against Swiss Ephemeris $SWISSEPH_TAG ($SWISSEPH_COMMIT)"
