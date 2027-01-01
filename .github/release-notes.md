# PipraPay Companion+ v0.14.0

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

## Changelog (v0.14.0)

- **Offline awareness.** Reachability is tracked from sync ticks, uploads and a live connectivity monitor — the status dot on the Server row (green/red/grey; tap for a tooltip with last-checked age and "Check now") updates the moment Wi-Fi drops. A red "Server offline" or "No internet" pill appears on Home; an amber "No internet" pill shows when only the phone lost internet. The foreground notification now says "No internet — payments are queued" or "Server unreachable — payments are queued" instead of pretending all is well. Loopback (localhost) servers are always really probed, so they stay online even with mobile internet off.
- **Whitelist auto-refresh.** The 5-minute sync tick re-fetches the sender whitelist, so admin edits on the server reach the phone without a manual refresh. User toggles are preserved, removed senders drop out, and newly added senders default to ON.
- **Visible refresh feedback.** Senders-tab refresh now shows a MIUIX toast on success ("Whitelist updated from server") or failure ("No internet — can't reach the server") — failures are no longer silent.
- **MIUIX toasts.** Compact centered pills with a status icon (green check, red alert) — swipe down/left/right/up to dismiss; they stay above the keyboard and the nav bar.
- **MIUIX status tooltip.** Rounded card (theme surface, consistent in light and dark) with the status, "last checked" age and a "Check now" immediate probe.
- **Scanner refresh.** Dimmed scrim around the scan window, white corner brackets, rounded camera preview, and QR analysis cropped to the frame — codes only decode inside the brackets.
- **System back works.** Logger, Simulate payment and the message popover close with the phone's back gesture/button instead of exiting the app.
- **Debug builds side-by-side.** The debug APK ships with its own package (`com.piprapay.companionplus.debug`) and label ("PipraPay Companion+ (Debug)") — install it next to the stable release without a conflict.
- **Version bump.** 0.13.0 (versionCode 14) → 0.14.0 (versionCode 15).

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
| `PipraPay-CompanionPlus-v0.14.0.apk` | Release build (minified, optimized, stable signature) | Daily use. Smaller and faster. |
| `PipraPay-CompanionPlus-v0.14.0-debug.apk` | Debug build (package `com.piprapay.companionplus.debug`) | Testing and reporting bugs. Installs beside the release app. |

`SHA256SUMS.txt` contains the checksum of both files.

## Requirements

- Android 8.0 (API 26) or newer
- A PipraPay v5.2.3 server with the companion API
- SMS permission on the phone that holds the merchant SIM
- Battery optimization off for the app (recommended on MIUI/HyperOS)

## Build details

- Version: 0.14.0 (versionCode 15)
- Package: `com.piprapay.companionplus` (debug: `com.piprapay.companionplus.debug`)
- Built with GitHub Actions on JDK 17 and Android SDK 37.2

**Note on signing:** if the repository has the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` secrets set, all releases share one signature and install as updates. Without those secrets, each CI run uses a temporary key, so uninstall an older build before installing a new one.

## Notes

- The release APK is for sideloading. Google Play is not required.
- Always verify a payment on the PipraPay panel before releasing goods or services.
