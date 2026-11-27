#!/usr/bin/env bash
# Source-only build. No previous .bwextension binary is used.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
: "${BITWIG_API_JAR:?Set BITWIG_API_JAR to the path of your locally obtained extension-api-25.jar}"
if [[ ! -f "$BITWIG_API_JAR" ]]; then echo "API jar not found: $BITWIG_API_JAR" >&2; exit 1; fi
for command in javac java jar; do command -v "$command" >/dev/null || { echo "Missing JDK command: $command" >&2; exit 1; }; done
rm -rf "$ROOT/build" "$ROOT/dist"
mkdir -p "$ROOT/build/classes" "$ROOT/build/test-classes" "$ROOT/dist"
find "$ROOT/src/main/java" -name '*.java' -print | sort | sed 's/^/"/;s/$/"/' > "$ROOT/build/java-sources.txt"
javac --release 17 -encoding UTF-8 -classpath "$BITWIG_API_JAR" -d "$ROOT/build/classes" "@$ROOT/build/java-sources.txt"
cp -r "$ROOT/src/main/resources/." "$ROOT/build/classes/"
mkdir -p "$ROOT/build/classes/META-INF/licenses"
cp "$ROOT/LICENSE.md" "$ROOT/build/classes/META-INF/licenses/GPL-3.0.txt"
cp "$ROOT/src/main/java/com/bitwig/extensions/LICENSE" "$ROOT/build/classes/META-INF/licenses/Bitwig-Framework-MIT.txt"
printf '%s\n' 'JamesB-VS ATOM SQ GPL-3.0 maintenance release candidate 1.1.19-rc1; source revision 850ce138276d5192c8bcaed0a9b4c2424310eb0f.' > "$ROOT/build/classes/META-INF/BUILD-NOTICE.txt"
jar --create --file "$ROOT/dist/AtomSQ_JamesB_Maintenance_1.1.19.bwextension" -C "$ROOT/build/classes" .
find "$ROOT/tests" -name '*.java' -print | sort | sed 's/^/"/;s/$/"/' > "$ROOT/build/test-sources.txt"
EXT="$ROOT/dist/AtomSQ_JamesB_Maintenance_1.1.19.bwextension"
# Compile and run tests AGAINST THE FINISHED EXTENSION, never loose compiled classes.
javac --release 17 -encoding UTF-8 -classpath "$BITWIG_API_JAR:$EXT" -d "$ROOT/build/test-classes" "@$ROOT/build/test-sources.txt"
java -Xverify:all -classpath "$BITWIG_API_JAR:$EXT:$ROOT/build/test-classes" com.presonus.compat.SourceRegression
java -Xverify:all -classpath "$BITWIG_API_JAR:$EXT:$ROOT/build/test-classes" com.presonus.compat.Smoke118
jar --list --file "$ROOT/dist/AtomSQ_JamesB_Maintenance_1.1.19.bwextension" | grep -q 'com/presonus/compat/EncoderFeedback\$1.class'
jar --list --file "$ROOT/dist/AtomSQ_JamesB_Maintenance_1.1.19.bwextension" | grep -q 'META-INF/services/com.bitwig.extension.ExtensionDefinition'
echo 'SOURCE BUILD PASSED: standalone extension in dist/'
