#!/bin/bash
# Compiles Score.kt with the app's tag text parser and prints the table.
# Uses the Kotlin compiler already in the Gradle cache (no install needed), run with Android Studio's Java.
# Usage: tools/ocr-eval/score.sh <work dir> [photo:config]
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
REPO=$(cd "$HERE/../.." && pwd)
JAVA=${JAVA:-"/d/Android/Android Studio/jbr/bin/java"}
C=~/.gradle/caches/modules-2/files-2.1
jar() { cygpath -w "$(find "$C/$1" -name '*.jar' ! -name '*sources*' ! -name '*javadoc*' | sort -V | tail -1)"; }
COMPILER="$(jar org.jetbrains.kotlin/kotlin-compiler-embeddable);$(jar org.jetbrains.kotlin/kotlin-stdlib);$(jar org.jetbrains.kotlin/kotlin-daemon-embeddable);$(jar org.jetbrains.kotlin/kotlin-script-runtime);$(jar org.jetbrains.kotlinx/kotlinx-coroutines-core-jvm);$(jar org.jetbrains/annotations);$(jar org.jetbrains.kotlin/kotlin-reflect)"
# The parser's model files carry @Serializable (for saved data), so that library is needed to compile them.
STDLIB="$(jar org.jetbrains.kotlin/kotlin-stdlib);$(jar org.jetbrains.kotlinx/kotlinx-serialization-core-jvm)"
OUT="$1/classes"
rm -rf "$OUT"
"$JAVA" -cp "$COMPILER" org.jetbrains.kotlin.cli.jvm.K2JVMCompiler -no-reflect -no-stdlib -cp "$STDLIB" -nowarn \
  -d "$OUT" "$HERE/Score.kt" "$REPO"/app/src/main/java/com/wardrobelibrary/model/*.kt
"$JAVA" -cp "$OUT;$STDLIB" ScoreKt "$1" "$REPO/app/src/test/resources/tags" "${@:2}"
