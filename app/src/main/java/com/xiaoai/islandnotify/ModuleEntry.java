package com.xiaoai.islandnotify;

import androidx.annotation.NonNull;

import com.xiaoai.islandnotify.hook.MainHook;
import com.xiaoai.islandnotify.hook.DeskClockHook;
import com.xiaoai.islandnotify.hook.SystemUiHook;
import com.xiaoai.islandnotify.hook.WakeupHook;
import com.xiaoai.islandnotify.hook.ShiguangHook;

import com.xiaoai.islandnotify.modernhook.XposedBridge;

import io.github.libxposed.api.XposedModule;

public class ModuleEntry extends XposedModule {

    private static final String TAG = "IslandNotifyModule";

    private final MainHook mainHook = new MainHook();
    private final DeskClockHook deskClockHook = new DeskClockHook();
    private final SystemUiHook systemUiHook = new SystemUiHook();
    private final WakeupHook wakeupHook = new WakeupHook();
    private final ShiguangHook shiguangHook = new ShiguangHook();
    private volatile String processName = "";

    @Override
    public void onModuleLoaded(@NonNull ModuleLoadedParam param) {
        processName = param.getProcessName();
        XposedBridge.init(this);
        XposedBridge.logImportant(TAG + ": onModuleLoaded process=" + processName);
    }

    @Override
    public void onPackageLoaded(@NonNull PackageLoadedParam param) {
        XposedBridge.init(this);
        String packageName = param.getPackageName();
        String resolvedProcessName = processName == null || processName.isEmpty()
                ? packageName
                : processName;
        ClassLoader classLoader = param.getDefaultClassLoader();
        dispatchHooks(packageName, resolvedProcessName, classLoader);
    }

    private void dispatchHooks(String packageName, String resolvedProcessName, ClassLoader classLoader) {
        try {
            mainHook.handleLoadPackage(packageName, resolvedProcessName, classLoader);
        } catch (Throwable t) {
            XposedBridge.logError(TAG + ": MainHook failed -> " + t.getMessage());
            XposedBridge.log(t);
        }

        try {
            deskClockHook.handleLoadPackage(packageName, classLoader);
        } catch (Throwable t) {
            XposedBridge.logError(TAG + ": DeskClockHook failed -> " + t.getMessage());
            XposedBridge.log(t);
        }

        try {
            systemUiHook.handleLoadPackage(packageName, classLoader);
        } catch (Throwable t) {
            XposedBridge.logError(TAG + ": SystemUiHook failed -> " + t.getMessage());
            XposedBridge.log(t);
        }

        try {
            wakeupHook.handleLoadPackage(packageName, resolvedProcessName, classLoader);
        } catch (Throwable t) {
            XposedBridge.logError(TAG + ": WakeupHook failed -> " + t.getMessage());
            XposedBridge.log(t);
        }

        try {
            shiguangHook.handleLoadPackage(packageName, resolvedProcessName, classLoader);
        } catch (Throwable t) {
            XposedBridge.logError(TAG + ": ShiguangHook failed -> " + t.getMessage());
            XposedBridge.log(t);
        }
    }
}
