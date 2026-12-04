#!/bin/bash
# Reads one prepared image with Tesseract on the PC, using the app's own language files.
# Usage: run.sh <image.png> <psm> <thresholding method>
#   psm: Tesseract's page layout (3 = automatic, what PR 3 used; 6 = one block; 11 = scattered text)
# Writes <image>-psm<psm>-t<method>.txt (the text) and .tsv (each word with its confidence) beside the image.
HERE=$(cd "$(dirname "$0")" && pwd)
T=${TESSERACT:-"/c/Program Files/Tesseract-OCR/tesseract.exe"}
img="$1"; out="${img%.png}-psm$2-t$3"
"$T" "$img" "$out" --tessdata-dir "$HERE/../../app/src/main/assets/tessdata" -l eng+spa+fra --psm "$2" \
  -c thresholding_method="$3" -c user_defined_dpi=300 -c tessedit_create_txt=1 -c tessedit_create_tsv=1 >/dev/null 2>&1
