# AutoKey

AutoKey 是一个原生 Android 示例应用，演示如何通过悬浮窗触发无障碍手势，实现类似“按键精灵”的自动点击、滑动、长按、等待和循环执行。

## 使用流程

1. 安装并打开应用。
2. 点击“授予悬浮窗权限”，允许应用显示在其他应用上层。
3. 点击“打开无障碍设置”，启用“AutoKey 自动点击服务”。
4. 点击“导入按键配置”，选择一个 JSON 配置文件。
5. 回到应用后点击“显示自动化悬浮窗”。
6. 在悬浮窗中选择“运行配置”执行导入的脚本，也可以手动执行“点击中心”、“上滑”或“长按中心”。
7. 需要中断脚本时点击“停止脚本”。

## 配置格式

配置文件使用 JSON，根节点包含 `name` 和 `steps`。支持的步骤类型：

- `click`：点击坐标，字段为 `x`、`y`。
- `swipe`：滑动，字段为 `x`、`y`、`endX`、`endY`、可选 `durationMs`。
- `longPress`：长按，字段为 `x`、`y`、可选 `durationMs`。
- `wait`：等待，字段为 `durationMs`。
- `repeat`：循环执行子步骤，字段为 `count` 和 `steps`。

示例：

```json
{
  "name": "签到流程",
  "steps": [
    { "type": "click", "x": 540, "y": 960 },
    { "type": "wait", "durationMs": 800 },
    { "type": "swipe", "x": 540, "y": 1500, "endX": 540, "endY": 500, "durationMs": 450 },
    {
      "type": "repeat",
      "count": 3,
      "steps": [
        { "type": "click", "x": 900, "y": 1600 },
        { "type": "wait", "durationMs": 300 }
      ]
    }
  ]
}
```

## 实现要点

- `SYSTEM_ALERT_WINDOW` 用于显示可拖动悬浮窗。
- `AccessibilityService.dispatchGesture` 用于发送点击、滑动和长按手势。
- 主界面通过系统文件选择器导入 JSON，悬浮窗中的“运行配置”会按顺序执行导入脚本。
- 默认手动按钮坐标以 1080x1920 屏幕中心附近为目标，可在 `FloatingAutomationController` 中调整。
