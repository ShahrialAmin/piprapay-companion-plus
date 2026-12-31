# PipraPay Companion+

Native Android companion app for [PipraPay](https://github.com/PipraPay/PipraPay) — captures MFS payment SMS (bKash, Nagad, Rocket, Upay, Tap, Cellfin, Ok Wallet, mCash, Pathao Pay, TeleCash, Ipay) on the device holding the merchant SIM and reliably delivers them to the PipraPay server's built-in companion API.

Clean-room Kotlin implementation — no code from the Apon app or the AGPL-licensed official app. MIT licensed.

## Design

The whole UI uses a MIUIX (HyperOS) style design system written in Compose:

- Flat rounded cards (20dp), capsule buttons, capsule filter tabs and round icon actions.
- Large left-aligned page titles, soft-tinted status pills, big animated switches.
- Brand colour `#5844FB` with a light grey background; dark mode is true black (AMOLED).
- Theme modes: **Auto** (follows device), **Black**, **White**.
- Icons use the official MIUIX variable symbol pack (`miuix-icons-symbol`, `MiuixIcons.Symbol.*`). One rule everywhere: **filled (max weight) = active / highlighted, outline (default weight) = normal / inactive** — bottom nav, filter tabs, status pills, chips and buttons follow it.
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

## Build

```bash
./gradlew assembleRelease     # signed APK (keystore via env: KEYSTORE_FILE etc.)
./gradlew testDebugUnitTest   # 22 unit tests incl. server-contract pins
```

CI builds on GitHub Actions (`.github/workflows/build.yml`): wrapper
validation, JDK 17, Android SDK 37.2, signed release artifact. Every build
shares one release signature (GitHub-secrets keystore) — new versions install
as updates, no uninstall needed.

## Tech stack

AGP 9.5.3 · Gradle 9.6.0 · Kotlin 2.5.0 (built-in) · KSP 2.3.16 ·
Compose BOM 2026.12.00 (Material 3 base + custom MIUIX-style design system) ·
Miuix icons symbol 0.9.5-rc07 · Room 2.8.5 · WorkManager 2.12.0 · OkHttp 5.5.1 ·
kotlinx-serialization 1.13.0 · DataStore 1.3.0 · CameraX 1.7.0 + ZXing 3.6.0 (QR) ·
compileSdk 37.2, targetSdk 34, minSdk 26

## License

MIT
