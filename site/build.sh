#!/usr/bin/env bash
# Builds the website into _site/ (run from the repo root). Used by .github/workflows/pages.yml.
# The guide page is made from docs/USAGE.md, so the app's guide has one copy. Needs pandoc.
set -euo pipefail

out=_site
rm -rf "$out"
mkdir -p "$out"

cp site/index.html site/privacy.html site/style.css "$out/"
if [ -d site/images ]; then cp -r site/images "$out/"; fi

pandoc docs/USAGE.md \
    --from gfm \
    --to html5 \
    --template site/guide.template.html \
    --metadata pagetitle="Guide: Wardrobe Library" \
    --output "$out/guide.html"

echo "Built:"
ls -R "$out"
