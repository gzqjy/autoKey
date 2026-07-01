package com.example.autokey;

import android.os.Handler;
import android.os.Looper;

final class AutomationRunner {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AutomationScript script;
    private int nextIndex;
    private boolean running;
    private Listener listener;

    void setListener(Listener listener) {
        this.listener = listener;
    }

    void start(AutomationScript script) {
        stop();
        this.script = script;
        nextIndex = 0;
        running = true;
        notifyState("开始执行：" + script.name);
        runNext();
    }

    void stop() {
        running = false;
        handler.removeCallbacksAndMessages(null);
    }

    boolean isRunning() {
        return running;
    }

    private void runNext() {
        if (!running || script == null) {
            return;
        }
        if (nextIndex >= script.steps.size()) {
            running = false;
            notifyState("脚本执行完成");
            return;
        }
        AutoClickAccessibilityService service = AutoClickAccessibilityService.getInstance();
        if (service == null) {
            running = false;
            notifyState("请先启用无障碍服务");
            return;
        }

        AutomationScript.Step step = script.steps.get(nextIndex++);
        boolean accepted;
        if ("click".equals(step.type)) {
            accepted = service.click(step.x, step.y);
        } else if ("longPress".equals(step.type)) {
            accepted = service.longPress(step.x, step.y, step.durationMs);
        } else if ("swipe".equals(step.type)) {
            accepted = service.swipe(step.x, step.y, step.endX, step.endY, step.durationMs);
        } else if ("wait".equals(step.type)) {
            accepted = true;
        } else {
            running = false;
            notifyState("不支持的步骤类型：" + step.type);
            return;
        }

        if (!accepted) {
            running = false;
            notifyState("手势发送失败：" + step.type);
            return;
        }
        long nextDelay = "wait".equals(step.type) ? step.durationMs : step.durationMs + step.delayMs;
        handler.postDelayed(this::runNext, nextDelay);
    }

    private void notifyState(String message) {
        if (listener != null) {
            listener.onRunnerMessage(message);
        }
    }

    interface Listener {
        void onRunnerMessage(String message);
    }
}
