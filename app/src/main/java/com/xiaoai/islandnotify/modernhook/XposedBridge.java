package com.xiaoai.islandnotify.modernhook;

import android.content.SharedPreferences;
import android.util.Log;

import com.xiaoai.islandnotify.ConfigDefaults;
import com.xiaoai.islandnotify.PrefsAccess;

import java.lang.reflect.Executable;
import java.lang.reflect.Member;
import java.util.List;

import io.github.libxposed.api.XposedInterface;

public final class XposedBridge {

    private static volatile XposedInterface sXposed;
    private static SharedPreferences sLoggingPrefs;
    private static volatile int sLoggingMode = ConfigDefaults.LOG_IMPORTANT;
    // 强引用监听器，保证所有宿主进程都能收到日志选项和 clear() 的变更。
    private static final SharedPreferences.OnSharedPreferenceChangeListener LOGGING_LISTENER =
            (prefs, key) -> {
                if (key == null || ConfigDefaults.KEY_LOGGING_MODE.equals(key)
                        || ConfigDefaults.KEY_VERBOSE_LOGGING.equals(key)) {
                    refreshLoggingPreference(prefs);
                }
            };

    private XposedBridge() {
    }

    public static synchronized void init(XposedInterface xposedInterface) {
        if (sXposed == xposedInterface && sLoggingPrefs != null) return;
        if (sLoggingPrefs != null) {
            sLoggingPrefs.unregisterOnSharedPreferenceChangeListener(LOGGING_LISTENER);
            sLoggingPrefs = null;
        }
        sXposed = xposedInterface;
        sLoggingMode = ConfigDefaults.LOG_IMPORTANT;
        try {
            SharedPreferences prefs = xposedInterface.getRemotePreferences("island_custom");
            prefs.registerOnSharedPreferenceChangeListener(LOGGING_LISTENER);
            refreshLoggingPreference(prefs);
            sLoggingPrefs = prefs;
        } catch (RuntimeException e) {
            // 配置不可用时保持精简输出，下次初始化会重试，不影响 Hook 安装。
            logError("Unable to initialize logging preferences: " + e);
        }
    }

    private static synchronized void refreshLoggingPreference(SharedPreferences prefs) {
        try {
            sLoggingMode = PrefsAccess.readLoggingMode(prefs);
        } catch (RuntimeException e) {
            if (sLoggingMode != ConfigDefaults.LOG_NONE) {
                sLoggingMode = ConfigDefaults.LOG_IMPORTANT;
            }
            logError("Unable to read logging preferences: " + e);
        }
    }

    /** 高频运行细节仅在打开详细日志时输出，保持原有 INFO 级别。 */
    public static void log(String text) {
        writeLog(ConfigDefaults.LOG_VERBOSE, Log.INFO, text, null);
    }

    /** 精简和详细模式记录模块加载、Hook 初始化等关键事件。 */
    public static void logImportant(String text) {
        writeLog(ConfigDefaults.LOG_IMPORTANT, Log.INFO, text, null);
    }

    public static void logError(String text) {
        writeLog(ConfigDefaults.LOG_IMPORTANT, Log.ERROR, text, null);
    }

    public static void log(Throwable t) {
        writeLog(ConfigDefaults.LOG_IMPORTANT, Log.ERROR, "Hook exception", t);
    }

    private static void writeLog(int minimumMode, int priority, String text, Throwable t) {
        if (sLoggingMode < minimumMode) return;
        XposedInterface api = sXposed;
        String message = text == null ? "null" : text;
        if (api != null) {
            if (t == null) {
                api.log(priority, "IslandNotify", message);
            } else {
                api.log(priority, "IslandNotify", message, t);
            }
        } else if (t != null) {
            Log.e("IslandNotify", message, t);
        } else {
            Log.println(priority, "IslandNotify", message);
        }
    }

    public static SharedPreferences getRemotePreferences(String group) {
        XposedInterface api = sXposed;
        if (api == null) {
            throw new IllegalStateException("Xposed API context is not initialized");
        }
        return api.getRemotePreferences(group);
    }

    public static XC_MethodHook.Unhook hookMethod(Member method, XC_MethodHook callback) {
        XposedInterface api = sXposed;
        if (api == null) {
            throw new IllegalStateException("Xposed API context is not initialized");
        }
        if (!(method instanceof Executable)) {
            throw new IllegalArgumentException("Only Method/Constructor can be hooked");
        }
        Executable executable = (Executable) method;
        Object handle = api.hook(executable).intercept(chain -> {
            XC_MethodHook.MethodHookParam param = new XC_MethodHook.MethodHookParam();
            param.method = method;
            param.thisObject = chain.getThisObject();
            List<Object> chainArgs = chain.getArgs();
            param.args = chainArgs.toArray(new Object[0]);

            callback.beforeHookedMethod(param);

            if (!param.isReturnEarly()) {
                try {
                    param.setResultNoEarly(chain.proceed(param.args));
                } catch (Throwable t) {
                    param.setThrowable(t);
                }
            }

            callback.afterHookedMethod(param);

            if (param.hasThrowable()) {
                throw param.getThrowable();
            }
            return param.getResult();
        });
        return callback.new Unhook(method, handle);
    }
}
