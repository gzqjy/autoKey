package com.example.autokey;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

final class AutomationScript {
    final String name;
    final List<Step> steps;

    private AutomationScript(String name, List<Step> steps) {
        this.name = name;
        this.steps = steps;
    }

    static AutomationScript fromJson(String json) throws JSONException {
        JSONObject root = new JSONObject(json);
        String name = root.optString("name", "未命名脚本");
        JSONArray array = root.getJSONArray("steps");
        List<Step> steps = new ArrayList<>();
        parseSteps(array, steps, 1);
        if (steps.isEmpty()) {
            throw new JSONException("steps 不能为空");
        }
        return new AutomationScript(name, steps);
    }

    private static void parseSteps(JSONArray array, List<Step> out, int repeat) throws JSONException {
        for (int r = 0; r < repeat; r++) {
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                String type = item.getString("type");
                if ("repeat".equals(type)) {
                    parseSteps(item.getJSONArray("steps"), out, item.optInt("count", 1));
                } else {
                    out.add(new Step(
                            type,
                            item.optInt("x", 0),
                            item.optInt("y", 0),
                            item.optInt("endX", 0),
                            item.optInt("endY", 0),
                            item.optLong("durationMs", defaultDuration(type)),
                            item.optLong("delayMs", 120)));
                }
            }
        }
    }

    private static long defaultDuration(String type) {
        if ("longPress".equals(type)) {
            return 650;
        }
        if ("swipe".equals(type)) {
            return 450;
        }
        return 80;
    }

    static final class Step {
        final String type;
        final int x;
        final int y;
        final int endX;
        final int endY;
        final long durationMs;
        final long delayMs;

        Step(String type, int x, int y, int endX, int endY, long durationMs, long delayMs) {
            this.type = type;
            this.x = x;
            this.y = y;
            this.endX = endX;
            this.endY = endY;
            this.durationMs = durationMs;
            this.delayMs = delayMs;
        }
    }
}
