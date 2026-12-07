package com.infyper.devtoggle;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.service.quicksettings.TileService;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

/** 첫 실행 안내: 권한 상태 · 부여 명령 복사 · 타일 추가 · 바로 켜고 끄기. */
public class MainActivity extends Activity {

    private TextView permissionStatus;
    private TextView modeStatus;
    private View grantSection;
    private Button toggleButton;
    private TextView addTileResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        permissionStatus = findViewById(R.id.permission_status);
        modeStatus = findViewById(R.id.mode_status);
        grantSection = findViewById(R.id.grant_section);
        toggleButton = findViewById(R.id.toggle_button);
        addTileResult = findViewById(R.id.add_tile_result);

        ((TextView) findViewById(R.id.grant_command)).setText(DevMode.grantCommand(this));
        findViewById(R.id.copy_button).setOnClickListener(v -> copyCommand());
        findViewById(R.id.recheck_button).setOnClickListener(v -> refresh());
        findViewById(R.id.add_tile_button).setOnClickListener(v -> addTile());
        findViewById(R.id.open_dev_options).setOnClickListener(v -> openDeveloperOptions());
        toggleButton.setOnClickListener(v -> toggle());

        if (Build.VERSION.SDK_INT < 33) {
            ((TextView) findViewById(R.id.add_tile_hint)).setText(manualTileHint());
            findViewById(R.id.add_tile_button).setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean granted = DevMode.hasPermission(this);
        boolean on = DevMode.isOn(this);
        permissionStatus.setText(granted ? R.string.permission_granted : R.string.permission_missing);
        permissionStatus.setTextColor(getColor(granted ? R.color.ok : R.color.warn));
        grantSection.setVisibility(granted ? View.GONE : View.VISIBLE);
        modeStatus.setText(DevMode.isUsbDebuggingOn(this) ? R.string.mode_on
                : on ? R.string.mode_dev_only : R.string.mode_off);
        toggleButton.setEnabled(granted);
        toggleButton.setText(on ? R.string.turn_off : R.string.turn_on);
        TileService.requestListeningState(this, tileComponent());
    }

    private void copyCommand() {
        ClipboardManager cm = getSystemService(ClipboardManager.class);
        cm.setPrimaryClip(ClipData.newPlainText("adb", DevMode.grantCommand(this)));
        if (Build.VERSION.SDK_INT < 33) {
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
        }
    }

    private void toggle() {
        try {
            DevMode.toggle(this);
        } catch (SecurityException e) {
            Toast.makeText(this, R.string.permission_missing, Toast.LENGTH_LONG).show();
        }
        refresh();
    }

    private void addTile() {
        if (Build.VERSION.SDK_INT < 33) return;
        StatusBarManager sbm = getSystemService(StatusBarManager.class);
        sbm.requestAddTileService(tileComponent(), getString(R.string.tile_label),
                Icon.createWithResource(this, R.drawable.ic_tile), getMainExecutor(), result -> {
                    int msg;
                    switch (result) {
                        case StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED:
                            msg = R.string.tile_added; break;
                        case StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED:
                            msg = R.string.tile_already; break;
                        case StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED:
                            msg = R.string.tile_not_added; break;
                        default:
                            msg = 0; break;
                    }
                    addTileResult.setText(msg == 0 ? manualTileHint() : getString(msg));
                    addTileResult.setVisibility(View.VISIBLE);
                });
    }

    private String manualTileHint() {
        return getString(R.string.add_tile_manual, getString(R.string.tile_label));
    }

    /** 개발자 옵션이 아직 없으면 휴대전화 정보(빌드 번호 7번 누르기)로 보낸다. */
    private void openDeveloperOptions() {
        String action = DevMode.isDeveloperOptionsOn(this)
                ? Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
                : Settings.ACTION_DEVICE_INFO_SETTINGS;
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private ComponentName tileComponent() {
        return new ComponentName(this, DevToggleTileService.class);
    }
}
