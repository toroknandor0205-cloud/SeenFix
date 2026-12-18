# SeenFix

AI-powered messaging analysis Android application.

Rates messages with a chess-inspired system (**Brilliant!!** → **Blunder**) using live screen capture + OCR or manual paste.

## Status

| Phase | Status |
|-------|--------|
| 1 Foundation + CI APK | Done |
| 2 UI/UX | Done |
| 3 MediaProjection capture | Done |
| 4 OCR (ML Kit) | Done |
| 5 AI engine (local heuristic + provider hooks) | Done |
| 6 Rating system polish | In progress |
| 7 History persistence (Room) | Next |
| 8–9 Polish + release | Pending |

## Install APK (no Android Studio)

1. Open [Actions](https://github.com/toroknandor0205-cloud/SeenFix/actions)
2. Open the latest **Android CI** run
3. Download **SeenFix-Android-APK**
4. Install on your phone (allow unknown sources if needed)

## How live analysis works

1. Open SeenFix → **Live** → **Start**
2. Accept Android’s screen-capture dialog
3. Grant **Display over other apps** when prompted
4. Switch to WhatsApp / Messenger / Telegram / etc.
5. New visible text is OCR’d, analyzed, and shown as a floating rating card

## Privacy

- Capture only after explicit user consent
- Frames are processed in memory and discarded
- History is local; no automatic upload
- API keys (when configured) are not embedded in the APK

## Package

`com.seenfix.app` · Min API 29 · Target API 35
