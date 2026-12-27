# PipraPay Companion+

Native Android companion app for [PipraPay](https://github.com/PipraPay/PipraPay) — receives MFS payment SMS (bKash, Nagad, Rocket, Upay, Tap, Cellfin, Ok Wallet, mCash, Pathao Pay, TeleCash, Ipay) on a device with the merchant SIM and reliably delivers them to the PipraPay server's built-in companion API (`action-companion` endpoints).

Clean-room Kotlin implementation. No code from the Apon app or the AGPL-licensed official app.

## Status

- [x] Build system scaffold: AGP 9.5.3, Gradle 9.6.0, Kotlin 2.5.0 (built-in), KSP 2.3.16, Compose BOM 2026.12.00
- [x] Server contract test (sms_list JSON shape)
- [ ] Pairing (OTP login → token)
- [ ] SMS capture (broadcast + ContentObserver)
- [ ] Offline queue (Room) + WorkManager retry
- [ ] Whitelist pull (`sms-transmit-sender`)
- [ ] Heartbeat (`account-information`)
- [ ] History / purge (`account-information`, `delete-sms-data`)

## Build

```bash
./gradlew assembleDebug   # APK at app/build/outputs/apk/debug/
./gradlew testDebugUnitTest
```

CI builds on GitHub Actions — see `.github/workflows/build.yml`.

## Server contract

The app speaks the PipraPay companion protocol (form POSTs to the server root):

| Action | Purpose |
|---|---|
| `login` | OTP pairing → long-lived token |
| `sms-transmit-bulk` | Upload captured SMS as `sms_list` JSON |
| `sms-transmit-sender` | Fetch the 11-provider sender whitelist at runtime |
| `account-information` | History + 5-min heartbeat |
| `delete-sms-data` | Server-side purge |

Full research/version notes: `~/PipraPay-companion-research.md` (local).

## License

MIT
