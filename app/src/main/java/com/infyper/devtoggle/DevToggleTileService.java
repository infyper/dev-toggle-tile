package com.infyper.devtoggle;

import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/**
 * 빠른 설정 타일 하나로 개발자 옵션 + USB 디버깅을 함께 켜고 끈다.
 * WRITE_SECURE_SETTINGS 는 PC 에서 adb 로 한 번 부여해야 한다.
 */
public class DevToggleTileService extends TileService {
    private static final String DEV = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED;
    private static final String ADB = Settings.Global.ADB_ENABLED;

    @Override
    public void onStartListening() {
        render();
    }

    @Override
    public void onClick() {
        boolean on = isOn();
        try {
            if (on) {
                Settings.Global.putInt(getContentResolver(), ADB, 0);
                Settings.Global.putInt(getContentResolver(), DEV, 0);
            } else {
                Settings.Global.putInt(getContentResolver(), DEV, 1);
                Settings.Global.putInt(getContentResolver(), ADB, 1);
            }
        } catch (SecurityException e) {
            Toast.makeText(this, "권한 없음: PC 에서 adb 로 WRITE_SECURE_SETTINGS 를 부여하세요", Toast.LENGTH_LONG).show();
        }
        render();
    }

    private boolean isOn() {
        return Settings.Global.getInt(getContentResolver(), ADB, 0) == 1
                || Settings.Global.getInt(getContentResolver(), DEV, 0) == 1;
    }

    private void render() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean on = isOn();
        tile.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel("개발 모드");
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(on ? "USB 디버깅 켜짐" : "꺼짐");
        }
        tile.updateTile();
    }
}
