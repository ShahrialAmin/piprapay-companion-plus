<p align="center">
  <img src="piprapay-plus.svg" alt="PipraPay Companion+" width="140" />
</p>

<h1 align="center">PipraPay Companion+</h1>

<p align="center">
  <a href="https://github.com/ShahrialAmin/piprapay-companion-plus/releases/latest"><img src="https://img.shields.io/github/v/release/ShahrialAmin/piprapay-companion-plus?label=release" alt="Latest release" /></a>
  <a href="https://github.com/ShahrialAmin/piprapay-companion-plus/actions/workflows/build.yml"><img src="https://github.com/ShahrialAmin/piprapay-companion-plus/actions/workflows/build.yml/badge.svg" alt="Build + Release APK" /></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ShahrialAmin/piprapay-companion-plus" alt="MIT license" /></a>
</p>

Native Android companion app for [PipraPay](https://github.com/PipraPay/PipraPay) — captures MFS payment SMS (bKash, Nagad, Rocket, Upay, Tap, Cellfin, Ok Wallet, mCash, Pathao Pay, TeleCash, Ipay) on the device holding the merchant SIM and reliably delivers them to the PipraPay server's built-in companion API.

No manual entry. The payment SMS reaches your PipraPay server within seconds. Free, open source (MIT), no ads, no analytics, no third-party server.

## Why this app

PipraPay checks MFS payments from the SMS on the merchant's phone. Without this app, the merchant reads the SMS and types the TrxID, amount and sender on the PipraPay panel. That is slow and easy to get wrong. This app turns the merchant phone into a dependable relay between the mobile wallet SMS and your PipraPay server.

- **No missed payments.** Every whitelisted payment SMS is delivered, so orders match on time.
- **No manual typing mistakes.** The app reads the amount and TrxID from the SMS.
- **Works on MIUI/HyperOS.** Dual capture and WorkManager retries keep it alive.
- **Clear status.** Pending, Stored, Synced or Failed for every SMS, plus a built-in logger.
- **Private.** SMS go only to your own PipraPay server. Public servers must use HTTPS.

Clean-room Kotlin implementation — no code from the Apon app or the AGPL-licensed official app. MIT licensed.

## Design

The whole UI uses a MIUIX (HyperOS) style design system written in Compose:

- Flat rounded cards (20dp), capsule buttons, capsule filter tabs and round icon actions.
- Large left-aligned page titles, soft-tinted status pills, big animated switches.
- Brand colour `#5844FB` with a light grey background; dark mode is true black (AMOLED).
- Theme modes: **Auto** (follows device), **Black**, **White**.
- Icons use the official MIUIX variable symbol pack (`miuix-icons-symbol`, `MiuixIcons.Symbol.*`). One rule everywhere: **outline (default weight) = normal / inactive, filled (max weight) = status pills, error and success indicators only** — active / highlighted states are shown by color and the container (pill / chip) behind the icon, never by thickening the icon's stroke.
- SIM slot is read from the inbox `sub_id` (subscription → slot) for both the observer and inbox import, so dual-SIM balance verification gets the real `1`/`2` slot.
- Plain `http://` is accepted only for local/private hosts (LAN, Termux, emulator); public servers must use `https://`.
- Motion: animated tab transitions, pressed-state scaling on buttons and cards, slide-in overlays, animated list items and an expanding message popover.
- The `piprapay-plus.svg` logo is converted to vector drawables: adaptive launcher icon (foreground, background, Android 13+ monochrome) and the in-app `BrandMark` used on headers, pairing and Settings.

## Screens

| Tab | What it shows |
|---|---|
| **Home** | Top row: brand logo, greeting with the server admin name under it, and a filled Sync icon button. Capsule filter tabs `Pending · Stored · Error`, each with an icon and live counter. Compact actions: **Import**, **Retry**, **Upload**. SMS cards show sender + status pill, ৳ amount, time, message preview and SIM row. Tap a card for the **message popover** — a floating card that scales in and expands to the full message, Time, SIM, Sender, TrxID, From and **Copy message**. Long-press a card to copy. |
| **Senders** | Large title with a refresh icon action, short `x of y active` count, then one grouped card of whitelisted senders with big switches. Toggles are saved on the phone and kept after refresh. |
| **Summary** | Large title, brand-purple hero card with total received and synced count, then one grouped card of senders with payment count, last time and sum. Synced payments only. |
| **Settings** | Profile card, **Sync** switch, **Device** info (Server, Device, Version), **Appearance** theme segments, **Advanced** (**Logger**, **Simulate payment**), **Account** (**Unpair this device** with confirmation dialog). |

Other screens:

- **Pair** — brand mark, title, borderless Server URL and One-time password fields, capsule **Pair device** button (shows an in-button loader with "Pairing..."), an **OR** divider, then the **Scan QR** button.
- **Scanner** — rounded camera viewport with QR decoding, gallery image picker, camera permission prompt.
- **Logger** — top bar with Copy and Clear icon actions; newest-first event cards with level icons.
- **Simulate payment** — sender dropdown, amount and payer fields, message preview, result banner.
- **Loading** — centred brand mark with a small spinner.

## How it works

```
SMS_RECEIVED broadcast + inbox observer (dual capture, MIUI-proof)
   → whitelist gate (server-defined senders only — everything else is ignored)
   → per-sender toggle gate (user choice)
   → SHA-256 dedup → Room queue
   → WorkManager upload (1 SMS per request, exponential backoff)
   → PipraPay companion API (form POST to the server root)
   → status: Synced (accepted or duplicate) / Failed (rejected) / Pending
```

- **Pairing**: Base URL + admin One-Time Password, or scan the Connect-Device QR
  (camera or gallery image). Token is stored AES-256-GCM encrypted in Android Keystore.
- **Whitelist**: pulled from `sms-transmit-sender` at pairing; only whitelisted
  senders are ever captured.
- **Master switch**: `PipraPay sync` off = capture, upload, heartbeat and the
  foreground-service notification all stop; the app fully idles.
- **Status semantics**: Synced strictly means the server accepted the payment
  (including "already exists" duplicates). Rejections (recharge/cashback/OTP
  messages — Code 101) are Failed. Transport errors and network outages never
  fail a payment: it stays Pending and WorkManager keeps retrying.
- **Logger**: 500-entry ring buffer (capture, upload, service, app events) —
  Settings → Advanced → Logger. Copy-all button; on a crash the log is
  dumped to clipboard + `files/crash/` automatically.
- **Simulate payment**: compose a valid bKash-style message (random TrxID) and
  push it through the real pipeline to test the server end.

## Server protocol (PipraPay v5.2.3 companion API)

| Action | Purpose |
|---|---|
| `login` | OTP pairing → long-lived token |
| `sms-transmit-bulk` | Upload one captured SMS (`sms_list` JSON) |
| `sms-transmit-sender` | Fetch the 11-provider sender whitelist |
| `account-information` | Heartbeat (keeps Devices page "Connected") + admin identity |
| `delete-sms-data` | Server-side purge (planned) |

## Download

Get the latest APK from [Releases](https://github.com/ShahrialAmin/piprapay-companion-plus/releases/latest):

| File | What it is | Use it for |
|---|---|---|
| `PipraPay-CompanionPlus-vX.Y.Z.apk` | Release build (minified, optimized) | Daily use. |
| `PipraPay-CompanionPlus-vX.Y.Z-debug.apk` | Debug build | Testing and reporting bugs. |

`SHA256SUMS.txt` has the checksum of both files. Android 8.0 (API 26) or newer is required.

## Build

```bash
./gradlew assembleRelease     # signed APK (keystore via env: KEYSTORE_FILE etc.)
./gradlew testDebugUnitTest   # 22 unit tests incl. server-contract pins
```

CI runs on GitHub Actions (`.github/workflows/build.yml`): wrapper
validation, JDK 17, Android SDK 37.2, debug + release APK, unit tests.

- Push to `main` or open a PR: build and test, no release.
- Push a `v*` tag or run the workflow by hand: build, then create or update a GitHub Release with both APKs and the notes in `.github/release-notes.md`.

Every release shares one signature when the repository secrets
`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` are set,
so new versions install as updates without an uninstall. Without those secrets
the workflow signs the release APK with a temporary key for that run only.

## Tech stack

AGP 9.5.3 · Gradle 9.6.0 · Kotlin 2.5.0 (built-in) · KSP 2.3.16 ·
Compose BOM 2026.12.00 (Material 3 base + custom MIUIX-style design system) ·
Miuix icons symbol 0.9.5-rc07 · Room 2.8.5 · WorkManager 2.12.0 · OkHttp 5.5.1 ·
kotlinx-serialization 1.13.0 · DataStore 1.3.0 · CameraX 1.7.0 + ZXing 3.6.0 (QR) ·
compileSdk 37.2, targetSdk 34, minSdk 26

## License

MIT
