# PipraPay Companion+

Native Android companion app for [PipraPay](https://github.com/PipraPay/PipraPay) — captures MFS payment SMS (bKash, Nagad, Rocket, Upay, Tap, Cellfin, Ok Wallet, mCash, Pathao Pay, TeleCash, Ipay) on the device holding the merchant SIM and reliably delivers them to the PipraPay server's built-in companion API.

Clean-room Kotlin implementation — no code from the Apon app or the AGPL-licensed official app. MIT licensed.

## Screens

| Tab | What it shows |
|---|---|
| **Messages** | Captured SMS as cards — ৳ amount, payer number, TrxID, SIM slot, time, status (Pending / Synced / Failed). Filter chips `All · Synced · Queue · Failed` with live counts. Long-press a card to copy the message. **Import inbox** backfills existing messages; **Sync now** drains the queue on demand. |
| **Senders** | The server's sender whitelist with per-sender on/off switches. Refresh re-pulls the list after the admin edits it; your toggles are preserved. |
| **Totals** | Total received per sender (from synced payments), grand total, payment count. |
| **Settings** | Admin identity (from the server), master **PipraPay sync** switch, theme picker (Auto / AMOLED black / White), server/device/version info, **Logger**, **Simulate payment**, unpair with confirmation. |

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
  messages — Code 101) are Failed. Transport errors stay Pending with retry.
- **Logger**: 500-entry ring buffer (capture, upload, service, app events) —
  Settings → Advanced → View logger. Copy-all button; on a crash the log is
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
validation, JDK 17, Android SDK 37.1, signed release artifact. Every build
shares one release signature (GitHub-secrets keystore) — new versions install
as updates, no uninstall needed.

## Tech stack

AGP 9.5.3 · Gradle 9.6.0 · Kotlin 2.5.0 (built-in) · KSP 2.3.16 ·
Compose BOM 2026.12.00 (Material 3) · Room 2.8.5 · WorkManager 2.12.0 ·
OkHttp 5.5.1 · kotlinx-serialization 1.13.0 · DataStore 1.3.0 ·
CameraX 1.7.0 + ZXing 3.6.0 (QR) · compileSdk 37.1, targetSdk 34, minSdk 26

## License

MIT
