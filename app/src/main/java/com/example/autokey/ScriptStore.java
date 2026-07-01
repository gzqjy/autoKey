package com.example.autokey;

final class ScriptStore {
    private static AutomationScript script;

    private ScriptStore() {
    }

    static void setScript(AutomationScript newScript) {
        script = newScript;
    }

    static AutomationScript getScript() {
        return script;
    }
}
