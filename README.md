<p align="center"><img src="icons/icon-192.png" width="96" alt="Himma icon"></p>
<h1 align="center">Himma · همة</h1>
<p align="center">A calm, private home-training log. Push-ups, squats, plank and walks.<br>No accounts, no ads. Your data stays on your phone.</p>

## What it does
- **Today:** training day or walk day, the week at a glance, and how many sessions you've done this week.
- **Guided session:** 3 sets each of push-ups, squats and plank. It counts your reps, runs the plank timer and the rest timer between sets.
- **Beat your last time:** each set shows what you did last time and a goal one step higher.
- **How to do it:** three form tips for each exercise.
- **Walk days:** a 30-minute walk timer, or mark it done. You can also take a rest day.
- **Log:** every session by week, your best numbers, **Copy this week** (to paste to Claude) and **Export CSV**.
- **Settings:** training days (Tue/Thu/Sat to start), rest time, sound, vibration.

## Install
**Android:** [Download Himma.apk](https://github.com/AbuelgasimMohamedSaeed/Himma/releases/latest/download/Himma.apk) (Android 11 or newer). If the phone blocks it, run `tools/Install Himma on phone.bat` on the laptop with the phone plugged in.

**No install:** open https://abuelgasimmohamedsaeed.github.io/Himma/ in Chrome and choose **Add to Home screen**.

## How updates work
- The app itself is `index.html` on GitHub Pages. Pushing to `main` updates every phone the next time it opens online.
- A change under `android/` makes GitHub Actions build a signed APK and release it (`app-vN`). The installed app offers the update.
- Signing key: GitHub secrets `HIMMA_KEYSTORE` and `HIMMA_KEY_PASSWORD`.

## Files
```
index.html            the whole app (no build step)
manifest.webmanifest  install info
sw.js                 offline support
icons/                app icons
android/              the Android app around the page: vibration, screen on, CSV to Downloads, self-update
.github/workflows/    builds and releases the APK
tools/                install from the laptop over USB
```
