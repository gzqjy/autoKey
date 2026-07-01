package com.example.autokey;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private static final int REQUEST_IMPORT_CONFIG = 1001;
    private FloatingAutomationController floatingController;
    private TextView scriptStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        floatingController = new FloatingAutomationController(this);
        setContentView(createContentView());
    }

    @Override
    protected void onDestroy() {
        floatingController.hide();
        super.onDestroy();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMPORT_CONFIG && resultCode == RESULT_OK && data != null) {
            importConfig(data.getData());
        }
    }

    private LinearLayout createContentView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(48, 96, 48, 48);

        TextView title = new TextView(this);
        title.setText("AutoKey 悬浮窗自动化");
        title.setTextSize(22);
        root.addView(title);

        TextView tips = new TextView(this);
        tips.setText("1. 授予悬浮窗权限\n2. 在无障碍设置启用 AutoKey 自动点击服务\n3. 导入按键配置 JSON\n4. 打开悬浮窗后点击运行配置");
        tips.setPadding(0, 32, 0, 32);
        root.addView(tips);

        scriptStatus = new TextView(this);
        scriptStatus.setText("当前配置：未导入");
        scriptStatus.setPadding(0, 0, 0, 32);
        root.addView(scriptStatus);

        Button importConfig = new Button(this);
        importConfig.setText("导入按键配置");
        importConfig.setAllCaps(false);
        importConfig.setOnClickListener(view -> openConfigPicker());
        root.addView(importConfig);

        Button overlayPermission = new Button(this);
        overlayPermission.setText("授予悬浮窗权限");
        overlayPermission.setAllCaps(false);
        overlayPermission.setOnClickListener(view -> openOverlaySettings());
        root.addView(overlayPermission);

        Button accessibilitySettings = new Button(this);
        accessibilitySettings.setText("打开无障碍设置");
        accessibilitySettings.setAllCaps(false);
        accessibilitySettings.setOnClickListener(view -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(accessibilitySettings);

        Button showOverlay = new Button(this);
        showOverlay.setText("显示自动化悬浮窗");
        showOverlay.setAllCaps(false);
        showOverlay.setOnClickListener(view -> showOverlay());
        root.addView(showOverlay);
        return root;
    }

    private void openConfigPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        startActivityForResult(intent, REQUEST_IMPORT_CONFIG);
    }

    private void importConfig(Uri uri) {
        if (uri == null) {
            return;
        }
        try {
            AutomationScript script = AutomationScript.fromJson(readText(uri));
            ScriptStore.setScript(script);
            scriptStatus.setText("当前配置：" + script.name + "（" + script.steps.size() + " 步）");
            Toast.makeText(this, "配置导入成功", Toast.LENGTH_SHORT).show();
        } catch (Exception exception) {
            scriptStatus.setText("当前配置：导入失败");
            Toast.makeText(this, "配置导入失败：" + exception.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private String readText(Uri uri) throws IOException {
        try (InputStream input = getContentResolver().openInputStream(uri);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            if (input == null) {
                throw new IOException("无法读取配置文件");
            }
            byte[] buffer = new byte[4096];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private void openOverlaySettings() {
        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()));
        startActivity(intent);
    }

    private void showOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "请先授予悬浮窗权限", Toast.LENGTH_SHORT).show();
            openOverlaySettings();
            return;
        }
        floatingController.show();
    }
}
