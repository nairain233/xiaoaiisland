package com.xiaoai.islandnotify;

import android.content.SharedPreferences;
import android.util.Log;

import com.xiaoai.islandnotify.modernhook.XposedBridge;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import io.github.libxposed.api.XposedInterface;
import org.junit.Test;

import static org.junit.Assert.*;

public class XposedLoggingTest {
    @Test public void disabledLoggingKeepsOnlyImportantEventsAndErrors() {
        Framework framework = new Framework();
        XposedBridge.init(framework.api);
        XposedBridge.log("notification detail");
        XposedBridge.logImportant("hook installed");
        XposedBridge.logError("operation failed");
        Throwable failure = new IllegalStateException("hook failure");
        XposedBridge.log(failure);

        assertEquals(3, framework.logs.size());
        assertEquals(Log.INFO, framework.logs.get(0)[0]);
        assertEquals("hook installed", framework.logs.get(0)[2]);
        assertEquals(Log.ERROR, framework.logs.get(1)[0]);
        assertEquals("operation failed", framework.logs.get(1)[2]);
        assertSame(failure, framework.logs.get(2)[3]);
    }

    @Test public void enabledPreferenceRestoresExistingInfoLogsOnStartup() {
        Framework framework = new Framework();
        framework.verbose = true;
        XposedBridge.init(framework.api);
        XposedBridge.log("notification detail");
        assertEquals(1, framework.logs.size());
        assertEquals(Log.INFO, framework.logs.get(0)[0]);
        assertEquals("notification detail", framework.logs.get(0)[2]);
    }

    @Test public void preferenceChangesEnableAndDisableLogsWithoutReinitializing() {
        Framework framework = new Framework();
        XposedBridge.init(framework.api);
        framework.change(true, ConfigDefaults.KEY_VERBOSE_LOGGING);
        XposedBridge.log("enabled detail");
        framework.change(false, ConfigDefaults.KEY_VERBOSE_LOGGING);
        XposedBridge.log("disabled detail");
        assertEquals(1, framework.logs.size());
        assertEquals("enabled detail", framework.logs.get(0)[2]);
    }

    @Test public void noneSuppressesEveryLogOnStartupEvenWithLegacyVerboseEnabled() {
        Framework framework = new Framework();
        framework.mode = ConfigDefaults.LOG_NONE;
        framework.verbose = true;
        XposedBridge.init(framework.api);

        XposedBridge.log("notification detail");
        XposedBridge.logImportant("hook installed");
        XposedBridge.logError("operation failed");
        XposedBridge.log(new IllegalStateException("hook failure"));

        assertTrue(framework.logs.isEmpty());
    }

    @Test public void switchingToNoneStopsWritesUntilLoggingIsReenabled() {
        Framework framework = new Framework();
        framework.mode = ConfigDefaults.LOG_VERBOSE;
        XposedBridge.init(framework.api);
        XposedBridge.log("visible detail");

        framework.changeMode(ConfigDefaults.LOG_NONE);
        XposedBridge.logError("muted error");
        framework.invalidValue = true;
        framework.changeMode(ConfigDefaults.LOG_NONE);
        XposedBridge.logImportant("still muted after read failure");

        framework.invalidValue = false;
        framework.changeMode(ConfigDefaults.LOG_VERBOSE);
        XposedBridge.log("visible again");

        assertEquals(2, framework.logs.size());
        assertEquals("visible detail", framework.logs.get(0)[2]);
        assertEquals("visible again", framework.logs.get(1)[2]);
    }

    @Test public void clearingPreferencesRestoresImportantLogging() {
        Framework framework = new Framework();
        framework.mode = ConfigDefaults.LOG_NONE;
        XposedBridge.init(framework.api);
        framework.mode = null;
        framework.change(false, null);
        XposedBridge.log("hidden after reset");
        XposedBridge.logError("still visible");
        assertEquals(1, framework.logs.size());
        assertEquals("still visible", framework.logs.get(0)[2]);
    }

    @Test public void repeatedInitializationDoesNotRegisterDuplicateListeners() {
        Framework framework = new Framework();
        XposedBridge.init(framework.api);
        XposedBridge.init(framework.api);
        assertEquals(1, framework.registrations);
    }

    @Test public void unavailablePreferencesStayQuietAndRetryAtNextInitialization() {
        Framework framework = new Framework();
        framework.unavailable = true;
        XposedBridge.init(framework.api);
        XposedBridge.log("hidden while unavailable");
        assertEquals(1, framework.logs.size());
        assertEquals(Log.ERROR, framework.logs.get(0)[0]);

        framework.unavailable = false;
        framework.verbose = true;
        XposedBridge.init(framework.api);
        XposedBridge.log("available again");
        assertEquals(2, framework.logs.size());
        assertEquals("available again", framework.logs.get(1)[2]);
    }

    @Test public void invalidPreferenceDisablesDetailsAndPreservesErrorReporting() {
        Framework framework = new Framework();
        framework.verbose = true;
        XposedBridge.init(framework.api);
        framework.invalidValue = true;
        framework.change(true, ConfigDefaults.KEY_VERBOSE_LOGGING);
        XposedBridge.log("hidden after read failure");
        assertEquals(1, framework.logs.size());
        assertEquals(Log.ERROR, framework.logs.get(0)[0]);
    }

    @Test public void loggingPreferenceParticipatesInBackupAndDefaultsToDisabled() {
        assertTrue(ConfigDefaults.isConfigKey(ConfigDefaults.KEY_LOGGING_MODE));
        assertTrue(ConfigDefaults.isConfigKey(ConfigDefaults.KEY_VERBOSE_LOGGING));
        assertFalse(ConfigDefaults.boolDefault(ConfigDefaults.KEY_VERBOSE_LOGGING, true));
    }

    private static final class Framework {
        final List<Object[]> logs = new ArrayList<>();
        Integer mode;
        boolean verbose;
        boolean unavailable;
        boolean invalidValue;
        int registrations;
        SharedPreferences.OnSharedPreferenceChangeListener listener;
        final SharedPreferences prefs = (SharedPreferences) Proxy.newProxyInstance(
                SharedPreferences.class.getClassLoader(), new Class<?>[]{SharedPreferences.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getInt":
                            assertEquals(ConfigDefaults.KEY_LOGGING_MODE, args[0]);
                            if (invalidValue) throw new ClassCastException("invalid preference");
                            return mode == null ? args[1] : mode;
                        case "getBoolean":
                            assertEquals(ConfigDefaults.KEY_VERBOSE_LOGGING, args[0]);
                            assertEquals(false, args[1]);
                            if (invalidValue) throw new ClassCastException("invalid preference");
                            return verbose;
                        case "registerOnSharedPreferenceChangeListener":
                            registrations++;
                            listener = (SharedPreferences.OnSharedPreferenceChangeListener) args[0];
                            return null;
                        case "unregisterOnSharedPreferenceChangeListener":
                            listener = null;
                            return null;
                        default:
                            throw new AssertionError("Unexpected preference call: " + method);
                    }
                });
        final XposedInterface api = (XposedInterface) Proxy.newProxyInstance(
                XposedInterface.class.getClassLoader(), new Class<?>[]{XposedInterface.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getRemotePreferences":
                            assertEquals("island_custom", args[0]);
                            if (unavailable) throw new IllegalStateException("service unavailable");
                            return prefs;
                        case "log":
                            logs.add(args.clone());
                            return null;
                        default:
                            throw new AssertionError("Unexpected framework call: " + method);
                    }
                });

        void change(boolean value, String key) {
            verbose = value;
            listener.onSharedPreferenceChanged(prefs, key);
        }

        void changeMode(int value) {
            mode = value;
            listener.onSharedPreferenceChanged(prefs, ConfigDefaults.KEY_LOGGING_MODE);
        }
    }
}
