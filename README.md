# Dev Mode Tile

One Quick Settings tile to turn **Developer options** and **USB debugging** on or off together.
Turning it off switches both off.

빠른 설정 타일 하나로 **개발자 옵션**과 **USB 디버깅**을 함께 켜고 끕니다. 끌 때는 둘 다 끕니다.

## Setup (once) · 처음 한 번 설정

Android does not let apps request `WRITE_SECURE_SETTINGS` with a dialog, so grant it once from a computer:

1. Turn on Developer options and USB debugging on the phone.
2. Connect the phone to a computer with [adb](https://developer.android.com/tools/adb).
3. Run:

```bash
adb shell pm grant com.infyper.devtoggle android.permission.WRITE_SECURE_SETTINGS
```

4. Open the app and tap **Add tile to Quick Settings** (Android 13+), or add the "Dev mode" tile from the Quick Settings edit screen.

The permission survives reboots and app updates. Re-grant only after reinstalling.

권한은 재부팅·앱 업데이트 뒤에도 유지됩니다. 앱을 지웠다 다시 깔 때만 다시 부여하면 됩니다.

## Privacy · 개인정보

No network access, no data collection. The app only reads and writes two system settings
(`development_settings_enabled`, `adb_enabled`).

인터넷 권한이 없고 아무 정보도 수집하지 않습니다.

## Caution · 주의

Leaving USB debugging on lowers your phone's security. Turn it off when you are done.

## Build

```bash
./gradlew assembleDebug
```

Release signing reads `~/.config/infyper/devtoggle/signing.properties`
(`storeFile`, `storePassword`, `keyAlias`, `keyPassword`), or a path given with `-Pdevtoggle.signing=<file>`.
Without it, the release build is unsigned.

Requires Android 8.0 (API 26) or later.

## License

[MIT](LICENSE)
