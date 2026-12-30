package com.xiaoai.islandnotify.hook;

import com.xiaoai.islandnotify.modernhook.XC_MethodHook;
import com.xiaoai.islandnotify.modernhook.XposedBridge;

import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import io.github.libxposed.api.XposedInterface;

import static org.junit.Assert.*;

public class SystemUiHookTest {
    @Test public void recognizesPluginDexPathsButIgnoresRegularApps() {
        assertTrue(SystemUiHook.isPluginDexPath("/system/priv-app/MiuiSystemUIPlugin/MiuiSystemUIPlugin.apk"));
        assertTrue(SystemUiHook.isPluginDexPath("/product/app/Plugin/SystemUIPlugin.apk"));
        assertTrue(SystemUiHook.isPluginDexPath("/data/app/miui.systemui.plugin-123/base.apk"));
        assertTrue(SystemUiHook.isPluginDexPath("/data/user_de/0/com.android.systemui/sysui_component/base.apk"));
        assertFalse(SystemUiHook.isPluginDexPath("/system/priv-app/SystemUI/SystemUI.apk"));
        assertFalse(SystemUiHook.isPluginDexPath("/data/app/example/base.apk"));
    }

    public static class Holder {
        public void bind() {}
        public void bind(String text) {}
    }
    public static class ChildHolder extends Holder {}

    @Test public void sharedParentMethodsRegisterOnceAndFailuresCanRetry() throws Exception {
        List<Method> attempts = new ArrayList<>();
        XposedBridge.init((XposedInterface) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class<?>[]{XposedInterface.class}, (proxy, method, args) -> {
                    if ("getRemotePreferences".equals(method.getName())) throw new IllegalStateException();
                    if ("log".equals(method.getName())) return null;
                    assertEquals("hook", method.getName());
                    attempts.add((Method) args[0]);
                    if (attempts.size() == 1) throw new IllegalStateException("安装失败");
                    return Proxy.newProxyInstance(getClass().getClassLoader(),
                            new Class<?>[]{method.getReturnType()}, (builder, call, values) -> null);
                }));

        XC_MethodHook callback = new XC_MethodHook() {};
        Method bind = Holder.class.getMethod("bind");
        Method overload = Holder.class.getMethod("bind", String.class);
        assertThrows(IllegalStateException.class, () -> SystemUiHook.hookViewMethodOnce(bind, callback));
        SystemUiHook.hookViewMethodOnce(bind, callback);
        SystemUiHook.hookViewMethodOnce(ChildHolder.class.getMethod("bind"), callback);
        SystemUiHook.hookViewMethodOnce(overload, callback);
        assertEquals(List.of(bind, bind, overload), attempts);
    }
}
