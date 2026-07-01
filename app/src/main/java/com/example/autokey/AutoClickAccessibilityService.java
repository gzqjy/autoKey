package com.example.autokey;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;

public class AutoClickAccessibilityService extends AccessibilityService {
    private static AutoClickAccessibilityService instance;

    static AutoClickAccessibilityService getInstance() {
        return instance;
    }

    @Override
    protected void onServiceConnected() {
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // 手势由悬浮窗按钮主动触发，这里不监听具体事件。
    }

    @Override
    public void onInterrupt() {
        // 无持续任务需要中断。
    }

    @Override
    public boolean onUnbind(android.content.Intent intent) {
        if (instance == this) {
            instance = null;
        }
        return super.onUnbind(intent);
    }

    boolean click(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);
        return dispatch(path, 0, 80);
    }

    boolean longPress(float x, float y) {
        return longPress(x, y, 600);
    }

    boolean longPress(float x, float y, long durationMs) {
        Path path = new Path();
        path.moveTo(x, y);
        return dispatch(path, 0, durationMs);
    }

    boolean swipe(float startX, float startY, float endX, float endY, long durationMs) {
        Path path = new Path();
        path.moveTo(startX, startY);
        path.lineTo(endX, endY);
        return dispatch(path, 0, durationMs);
    }

    private boolean dispatch(Path path, long startDelayMs, long durationMs) {
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, startDelayMs, durationMs))
                .build();
        return dispatchGesture(gesture, null, null);
    }
}
