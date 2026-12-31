# PipraPay Companion+ v0.13.0

Android companion app for **PipraPay** that reads merchant payment SMS on the phone that holds the merchant SIM and sends them to your PipraPay server automatically.

## Highlights

- **Automatic payment delivery.** bKash, Nagad, Rocket, Upay, Tap, Cellfin, Ok Wallet, mCash, Pathao Pay, TeleCash and Ipay payment SMS are captured on the phone and delivered to the PipraPay companion API. No manual typing.
- **Dual capture, built to be reliable.** The app listens to the SMS broadcast and also watches the SMS inbox. If one path is blocked (common on Xiaomi/HyperOS and other aggressive battery savers), the other path still catches the payment.
- **No duplicates, no lost payments.** Each SMS is deduplicated with SHA-256 and stored in a local queue. Uploads retry with backoff. A network outage never marks a real payment as failed.
- **True status.** "Synced" means the server accepted the payment. Rejections such as recharge, cashback or OTP messages show as "Failed". Pending items keep retrying.
- **Sender whitelist + per-sender switches.** Only senders from your server's whitelist are read. You can turn each sender off from the Senders tab.
- **Secure pairing.** Pair with your server URL and one-time password, or scan the Connect-Device QR code. The token is stored encrypted with Android Keystore (AES-256-GCM).
- **MIUIX-style design.** Clean HyperOS look with light and true-black AMOLED dark themes, animated tabs, status filters and a message popover.
- **Built-in tools.** A 500-entry logger for support, and Simulate Payment to test your server end with a valid test SMS.

## Changelog (v0.13.0)

- **Icon highlight fix.** Active/selected icons no longer get an extra stroke or bold weight. Icons stay outline (default weight); active state is shown by color and the container (pill/chip) behind the icon.
- **Stable signing key.** Release APKs are now signed with a permanent keystore stored as GitHub secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`). Every release shares one signature and installs as an in-place update.
- **Version bump.** 0.12.0 (versionCode 13) → 0.13.0 (versionCode 14).
- **README.** Icon rule updated to match the new highlight behavior; logo, badges, download table and CI notes retained.
- **CI.** GitHub Actions builds debug + release APK and publishes a GitHub Release with both APKs and `SHA256SUMS.txt`.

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
| `PipraPay-CompanionPlus-v0.13.0.apk` | Release build (minified, optimized) | Daily use. Smaller and faster. |
| `PipraPay-CompanionPlus-v0.13.0-debug.apk` | Debug build | Testing and reporting bugs. |

`SHA256SUMS.txt` contains the checksum of both files.

## Requirements

- Android 8.0 (API 26) or newer
- A PipraPay v5.2.3 server with the companion API
- SMS permission on the phone that holds the merchant SIM
- Battery optimization off for the app (recommended on MIUI/HyperOS)

## Build details

- Version: 0.13.0 (versionCode 14)
- Package: `com.piprapay.companionplus`
- Built with GitHub Actions on JDK 17 and Android SDK 37.2

**Note on signing:** if the repository has the `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` secrets set, all releases share one signature and install as updates. Without those secrets, each CI run uses a temporary key, so uninstall an older build before installing a new one.

## Notes

- The release APK is for sideloading. Google Play is not required.
- Always verify a payment on the PipraPay panel before releasing goods or services.
