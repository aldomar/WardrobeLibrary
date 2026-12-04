# Plan: GitHub Pages site

Status: **agreed 2026-12-04** (owner's answers below).

## Goal
A small public website for people who will use the app, starting with friends and family who test it: what it
does, how to use it, what happens to their data, and (later) how to install it.
Address: `https://aldomar.github.io/WardrobeLibrary/`. Free: GitHub Pages is free for public repositories.

## Owner's choices (2026-12-04)
- A **user guide** site, so friends and family can test the app easily when it's ready. The download section says
  "not available yet" until there's a release.
- **Plain HTML and CSS**, no site generator theme.
- **No download yet**: an APK goes on GitHub Releases once tag reading works and backup (phase 2b) exists.
- **Screenshots of sample items only**, never the owner's real closet.
- **Guide** built from `docs/USAGE.md` with pandoc, so there's one copy.
- **Look**: plain black and white like the app for now; after the app's design review, restyle the site to match
  (in `PLAN.md`).
- Pages is switched on with source "GitHub Actions" (done by the owner).

## Pages
1. **Home** (`index.html`): what the app is, what it does today, what's coming, "Get the app: not available yet".
2. **Guide** (`guide.html`): made from `docs/USAGE.md` when the site is published.
3. **Privacy** (`privacy.html`): plain words: no account, no internet, nothing collected or sent, photos stay in the
   app, no cloud backup, uninstalling deletes the closet; and what GitHub logs about visits to the site.

## How it's built
- Source in `site/` (not `docs/`, which holds our working notes and must not be published). `site/build.sh` copies
  it to `_site/` and turns `docs/USAGE.md` into `guide.html` with pandoc and `site/guide.template.html`.
- `.github/workflows/pages.yml` (GitHub's own free actions): on a pull request it **builds only**, as a check; on
  `main` it builds and publishes. Runs when `site/`, `docs/USAGE.md` or the workflow changes.
- Pandoc (GPL, free) runs only on GitHub's build machine; it isn't part of the app.
- **Private by design, like the app**: no analytics, no cookies, no JavaScript, no fonts or files from other servers.
- **Accessible (WCAG 2.2 AA)**: headings and landmarks, a "Skip to content" link, AA contrast in light and dark
  (follows the device's setting), works at 200% zoom and on a narrow phone, visible keyboard focus, underlined links.

## Not in this plan
APK download and sideloading steps (with the first release), screenshots (a small follow-up PR once the owner has
taken them from sample items), a custom domain, translations.
