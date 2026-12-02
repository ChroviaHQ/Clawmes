<p align="center"><img src="docs/logo.svg" width="96" alt="Clawmes"></p>

# Clawmes

Android app that reports the device identifiers and location signals available to any app without runtime permissions.

## Report

| Section | Contents |
|---|---|
| Identity | Android ID, Advertising ID, App Set ID, Widevine device ID, link-local IPv6 addresses |
| Installed Apps | Package count, user-installed packages |
| Region | Google Play billing country, locales, time zone, automatic time zone setting, input methods |
| IP Address | VPN state, system proxy, egress IP, per-network link properties and egress IP, global IPv6 addresses |
| SIM & Cellular | Per-slot SIM and network country, operator, carrier, roaming state |

IP geolocation is provided by [ipinfo.io](https://ipinfo.io); lookups disclose the device's egress and interface addresses to that service.

## Permissions

All permissions are granted at install time:

- `INTERNET`
- `ACCESS_NETWORK_STATE`
- `QUERY_ALL_PACKAGES`
- `com.google.android.gms.permission.AD_ID`

## Requirements

- Android 14 (API 34) or later
- Google Play services, for Advertising ID, App Set ID and billing country
- JDK 17 and Android SDK 35, to build

## Build

```sh
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Formatting is enforced by Spotless with ktlint, configured in `.editorconfig`:

```sh
./gradlew spotlessApply
```

## Release

```sh
scripts/release.sh 0.2.0
```

The script sets `versionName` in `gradle.properties`, commits, tags `v0.2.0` and pushes. The tag triggers a workflow that publishes a signed APK as a draft GitHub release.

## Structure

| Package | Contents |
|---|---|
| `com.clawmes` | Activity, view model |
| `com.clawmes.report` | Report model, section builder |
| `com.clawmes.section` | Report sections |
| `com.clawmes.source` | Platform and network data sources |
| `com.clawmes.ui` | Screen, pixel components, theme |

## License

MIT. See [LICENSE](LICENSE).

Bundled fonts are licensed under the SIL Open Font License 1.1:

| Font | License |
|---|---|
| [Silkscreen](https://github.com/googlefonts/silkscreen) | [silkscreen.txt](docs/licenses/silkscreen.txt) |
| [VT323](https://fonts.google.com/specimen/VT323) | [vt323.txt](docs/licenses/vt323.txt) |
| [Fusion Pixel Font](https://github.com/TakWolf/fusion-pixel-font) (Simplified Chinese, 12 px, rescaled) | [fusion-pixel.txt](docs/licenses/fusion-pixel.txt), [ark-pixel.txt](docs/licenses/ark-pixel.txt), [cubic-11.txt](docs/licenses/cubic-11.txt), [galmuri.txt](docs/licenses/galmuri.txt) |
