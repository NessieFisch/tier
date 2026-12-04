#!/usr/bin/env bash
# Builds every jar into ./dist.  Needs Gradle 9.6+ (or run `gradle wrapper` once) and the matching JDKs
# (Java 21 for 1.21.11, Java 25 for 26.x); Gradle can auto-download them via toolchains if foojay is available.
set -euo pipefail
G=./gradlew; [ -x "$G" ] || G=gradle
mkdir -p dist
$G :fabric:build -Ploader=fabric -PfabricFamily=1.21.11 && cp fabric/build/libs/echotiers-fabric-mc1.21.11-*[0-9].jar dist/
$G :fabric:build -Ploader=fabric -PfabricFamily=26      && cp fabric/build/libs/echotiers-fabric-mc26.1-26.3-*[0-9].jar dist/
for mc in 1.21.11 26.1.2 26.2 26.3; do
  $G :neoforge:build -Ploader=neoforge -Pmc=$mc && cp neoforge/build/libs/echotiers-neoforge-mc$mc-*[0-9].jar dist/
done
ls -l dist
