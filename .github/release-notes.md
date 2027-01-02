# PipraPay Companion+ v0.14.1

Android companion app for **PipraPay** that reads merchant payment SMS on the phone that holds the merchant SIM and sends them to your PipraPay server automatically.

## Highlights

- **Automatic payment delivery.** bKash, Nagad, Rocket, Upay, Tap, Cellfin, Ok Wallet, mCash, Pathao Pay, TeleCash and Ipay payment SMS are captured on the phone and delivered to the PipraPay companion API. No manual typing.
- **Dual capture, built to be reliable.** The app listens to the SMS broadcast and also watches the SMS inbox. If one path is blocked (common on Xiaomi/HyperOS and other aggressive battery savers), the other path still catches the payment.
- **No duplicates, no lost payments.** Each SMS is deduplicated with SHA-256 and stored in a local queue. Uploads retry with backoff. A network outage never marks a real payment as failed.
- **True status.** "Synced" means the server accepted the payment. Rejections such as recharge, cashback or OTP messages show as "Failed". Pending items keep retrying.
- **Offline-aware.** The app knows exactly what is down — the phone's internet or the server — and says so: a live status dot on the Server row, status pills on Home and honest notifications. A localhost server stays "online" even when mobile internet is off.
- **Sender whitelist + per-sender switches.** Only senders from your server's whitelist are read. You can turn each sender off from the Senders tab. The whitelist auto-refreshes, so admin edits on the server reach the phone without a manual refresh.
- **Secure pairing.** Pair with your server URL and one-time password, or scan the Connect-Device QR code. The token is stored encrypted with Android Keystore (AES-256-GCM).
- **MIUIX-style design.** Clean HyperOS look with light and true-black AMOLED dark themes, animated tabs, status filters, a message popover, and status tooltips and toasts that stay theme-consistent in both modes.
- **Built-in tools.** A 500-entry logger for support, and Simulate Payment to test your server end with a valid test SMS.

## Changelog (v0.14.1)

- **Fixed duplicate payment capture.** The two capture paths (SMS broadcast + inbox observer) see the same SMS with different timestamps, and the old dedupe key included the timestamp — so one payment could be queued twice, and "Retry" then uploaded both copies. Now the content hash ignores the timestamp AND a TrxID-level dedupe keeps exactly one row per payment, regardless of timestamp or encoding differences. The server's Duplicate (Code 103) mapping stays as the last safety net. Covered by four new unit-test scenarios.
- **Toast slides as a whole pill.** The swipe gesture used to move only the text inside a static background; now the entire toast (background included) follows the finger in any direction and dismisses past ~48dp.
- **Toast padding.** The pill now carries 16dp horizontal padding, matching every other component's padding language. (Builds before v0.14.0 had none.)
- **Hold-to-copy in the message popover.** Long-press the Sender, TrxID or From row to copy that value straight to the clipboard — with haptic feedback and a green-check confirmation. A subtle copy icon on each row makes the gesture discoverable.
- **Version bump.** 0.14.0 (versionCode 15) → 0.14.1 (versionCode 16).

## Why was this app made?

PipraPay verifies MFS payments from the SMS that arrives on the merchant's phone. Before this app, that meant reading the SMS manually and entering the transaction (TrxID, amount, sender) on the PipraPay panel. That is slow, and it is easy to make a mistake.

PipraPay Companion+ closes that gap. It turns the merchant phone into a small, dependable relay between the mobile wallet SMS and the PipraPay server.

## What problem does it solve?

- **Manual entry is slow and error-prone.** The app removes manual typing. The payment reaches the server within seconds of the SMS.
- **Missed payments and fake screenshots.** If the payment SMS is not matched, the order stays unpaid even though the customer paid. The app delivers every whitelisted payment SMS to the server so orders are matched on time.
- **Unreliable SMS on MIUI and other phones.** Many SMS forwarder apps stop working when the system kills them. The dual capture path, foreground service and WorkManager retries keep the app working.
- **No visibility.** The status of each SMS is clear: Pending, Stored, Synced or Failed. The logger shows why something failed.
- **Security.** Only whitelisted senders are captured. Traffic leaves the phone only to your own PipraPay server. Public servers must use HTTPS; plain HTTP is accepted only for local or private addresses (LAN, emulator, Termux).

## Why should you use it?

- **Free and open source.** MIT license. No ads, no analytics, no third-party server. Your SMS go only to your PipraPay server.
- **Light and private.** All data stays on the phone in a local Room database. Nothing is sent anywhere else.
- **Works with your server.** Built for the PipraPay v5.2.3 companion API (`login`, `sms-transmit-bulk`, `sms-transmit-sender`, `account-information`).
- **Simple setup.** Install, pair once, done. One switch turns capture on or off completely.

## Downloads

| File | What it is | Use it for |
|---|---|---|
| `PipraPay-CompanionPlus-v0.14.1.apk` | Release build (minified, optimized, stable signature) | Daily use. Smaller and faster. |
| `PipraPay-CompanionPlus-v0.14.1-debug.apk` | Debug build (package `com.piprapay.companionplus.debug`) | Testing and reporting bugs. Installs beside the release app. |

`SHA256SUMS.txt` contains the checksum of both files.

## Requirements

- Android 8.0 (API 26) or newer
- A PipraPay v5.2.3 server with the companion API
- SMS permission on the phone that holds the merchant SIM
- Battery optimization off for the app (recommended on MIUI/HyperOS)

## Build details

- Version: 0.14.1 (versionCode 16)
- Package: `com.piprapay.companionplus` (debug: `com.piprapay.companionplus.debug`)
- Built with GitHub Actions on JDK 17 and Android SDK 37.2

**Note on signing:** if the repository has the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` secrets set, all releases share one signature and install as updates. Without those secrets, each CI run uses a temporary key, so uninstall an older build before installing a new one.

## Notes

- The release APK is for sideloading. Google Play is not required.
- Always verify a payment on the PipraPay panel before releasing goods or services.
