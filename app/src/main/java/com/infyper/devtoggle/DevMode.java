package com.infyper.devtoggle;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;

/** 개발자 옵션·USB 디버깅 상태 읽기·쓰기. 타일과 안내 화면이 함께 쓴다. */
final class DevMode {
    private static final String DEV = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED;
    private static final String ADB = Settings.Global.ADB_ENABLED;

    private static final String GRANT_COMMAND_PREFIX = "adb shell pm grant ";
    private static final String GRANT_COMMAND_SUFFIX = " android.permission.WRITE_SECURE_SETTINGS";

    private DevMode() {}

    static String grantCommand(Context context) {
        return GRANT_COMMAND_PREFIX + context.getPackageName() + GRANT_COMMAND_SUFFIX;
    }

    static boolean hasPermission(Context context) {
        return context.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    /** 둘 중 하나라도 켜져 있으면 켜짐으로 본다(끌 때는 둘 다 끈다). */
    static boolean isOn(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), ADB, 0) == 1
                || Settings.Global.getInt(context.getContentResolver(), DEV, 0) == 1;
    }

    static boolean isUsbDebuggingOn(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), ADB, 0) == 1;
    }

    static boolean isDeveloperOptionsOn(Context context) {
        return Settings.Global.getInt(context.getContentResolver(), DEV, 0) == 1;
    }

    /** @return 바꾼 뒤 상태. 권한이 없으면 SecurityException. */
    static boolean toggle(Context context) {
        boolean turnOn = !isOn(context);
        set(context, turnOn);
        return turnOn;
    }

    static void set(Context context, boolean on) {
        if (on) {
            Settings.Global.putInt(context.getContentResolver(), DEV, 1);
            Settings.Global.putInt(context.getContentResolver(), ADB, 1);
        } else {
            Settings.Global.putInt(context.getContentResolver(), ADB, 0);
            Settings.Global.putInt(context.getContentResolver(), DEV, 0);
        }
    }
}
