#!/bin/bash
# The whole check: prepares every photo listed in crops.txt, reads every version with Tesseract, then scores.
# Usage: tools/ocr-eval/eval.sh [photos dir] [work dir]
# Defaults: testdata-local/tag-photos (the owner's photos, never in git) and testdata-local/ocr-eval-out.
set -e
HERE=$(cd "$(dirname "$0")" && pwd)
REPO=$(cd "$HERE/../.." && pwd)
PHOTOS=${1:-$REPO/testdata-local/tag-photos}
WORK=${2:-$REPO/testdata-local/ocr-eval-out}
JAVA=${JAVA:-"/d/Android/Android Studio/jbr/bin/java"}

# crops.txt: photo name, turn, crop x y width height, crop turn (see Prep.java)
while read -r name turn x y w h cropTurn; do
  [ -z "$name" ] && continue
  "$JAVA" "$HERE/Prep.java" "$PHOTOS/$name.jpg" "$WORK/$name" "$turn" "$x" "$y" "$w" "$h" "$cropTurn"
  for img in "$WORK/$name"/*.png; do
    for psm in 3 6 11; do "$HERE/run.sh" "$img" "$psm" 0; done
  done
done < "$HERE/crops.txt"

"$HERE/score.sh" "$WORK"
