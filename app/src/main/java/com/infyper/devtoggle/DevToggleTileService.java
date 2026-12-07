package com.infyper.devtoggle;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/**
 * 빠른 설정 타일 하나로 개발자 옵션 + USB 디버깅을 함께 켜고 끈다.
 * 끌 때는 둘 다 끈다. WRITE_SECURE_SETTINGS 가 없으면 안내 화면을 연다.
 */
public class DevToggleTileService extends TileService {

    @Override
    public void onStartListening() {
        render();
    }

    @Override
    public void onClick() {
        if (!DevMode.hasPermission(this)) {
            openSetup();
            return;
        }
        try {
            DevMode.toggle(this);
        } catch (SecurityException e) {
            openSetup();
            return;
        }
        render();
    }

    @SuppressLint("StartActivityAndCollapseDeprecated")
    private void openSetup() {
        Intent intent = new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pi = PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            startActivityAndCollapse(pi);
        } else {
            startActivityAndCollapse(intent);
        }
    }

    private void render() {
        Tile tile = getQsTile();
        if (tile == null) return;
        boolean granted = DevMode.hasPermission(this);
        boolean on = DevMode.isOn(this);
        tile.setState(!granted ? Tile.STATE_INACTIVE : on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_label));
        if (Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(getString(!granted ? R.string.tile_sub_need_setup
                    : on ? R.string.tile_sub_on : R.string.tile_sub_off));
        }
        tile.updateTile();
    }
}
