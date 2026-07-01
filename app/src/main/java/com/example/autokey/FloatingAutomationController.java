package com.example.autokey;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

final class FloatingAutomationController {
    private final Context context;
    private final WindowManager windowManager;
    private final AutomationRunner runner = new AutomationRunner();
    private View overlay;

    FloatingAutomationController(Context context) {
        this.context = context.getApplicationContext();
        this.windowManager = (WindowManager) this.context.getSystemService(Context.WINDOW_SERVICE);
        runner.setListener(message -> Toast.makeText(this.context, message, Toast.LENGTH_SHORT).show());
    }

    void show() {
        if (overlay != null) {
            return;
        }
        LinearLayout panel = new LinearLayout(context);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(16, 16, 16, 16);
        panel.setBackgroundColor(0xCC222222);
        addButton(panel, "点击中心", () -> withService(service -> service.click(540, 960)));
        addButton(panel, "上滑", () -> withService(service -> service.swipe(540, 1500, 540, 500, 450)));
        addButton(panel, "长按中心", () -> withService(service -> service.longPress(540, 960)));
        addButton(panel, "运行配置", this::runImportedScript);
        addButton(panel, "停止脚本", runner::stop);
        addButton(panel, "关闭", this::hide);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 40;
        params.y = 180;
        panel.setOnTouchListener(new DragTouchListener(params));
        overlay = panel;
        windowManager.addView(overlay, params);
    }

    void hide() {
        runner.stop();
        if (overlay == null) {
            return;
        }
        windowManager.removeView(overlay);
        overlay = null;
    }

    private int overlayType() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        }
        return WindowManager.LayoutParams.TYPE_PHONE;
    }

    private void addButton(LinearLayout panel, String text, Runnable action) {
        Button button = new Button(context);
        button.setText(text);
        button.setAllCaps(false);
        button.setOnClickListener(view -> action.run());
        panel.addView(button);
    }

    private void runImportedScript() {
        AutomationScript script = ScriptStore.getScript();
        if (script == null) {
            Toast.makeText(context, "请先在主界面导入配置", Toast.LENGTH_SHORT).show();
            return;
        }
        if (runner.isRunning()) {
            Toast.makeText(context, "脚本正在执行", Toast.LENGTH_SHORT).show();
            return;
        }
        runner.start(script);
    }

    private void withService(ServiceAction action) {
        AutoClickAccessibilityService service = AutoClickAccessibilityService.getInstance();
        if (service == null) {
            Toast.makeText(context, "请先在系统设置中启用无障碍服务", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean accepted = action.run(service);
        Toast.makeText(context, accepted ? "手势已发送" : "手势发送失败", Toast.LENGTH_SHORT).show();
    }

    private interface ServiceAction {
        boolean run(AutoClickAccessibilityService service);
    }

    private final class DragTouchListener implements View.OnTouchListener {
        private final WindowManager.LayoutParams params;
        private int startX;
        private int startY;
        private float downRawX;
        private float downRawY;

        private DragTouchListener(WindowManager.LayoutParams params) {
            this.params = params;
        }

        @Override
        public boolean onTouch(View view, MotionEvent event) {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    startX = params.x;
                    startY = params.y;
                    downRawX = event.getRawX();
                    downRawY = event.getRawY();
                    return false;
                case MotionEvent.ACTION_MOVE:
                    params.x = startX + Math.round(event.getRawX() - downRawX);
                    params.y = startY + Math.round(event.getRawY() - downRawY);
                    windowManager.updateViewLayout(view, params);
                    return true;
                default:
                    return false;
            }
        }
    }
}
