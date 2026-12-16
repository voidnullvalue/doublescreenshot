package dev.dualscreenshot;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** LineageOS 22.1: reuse the framework's existing power + volume-up rule. */
public final class DualScreenshot implements IXposedHookLoadPackage {
    private static final String TAG = "DualScreenshot: ";
    private static boolean installed;

    private static void report(String message, Throwable error) {
        XposedBridge.log(TAG + message + ": " + error);
        XposedBridge.log(error);
    }

    @Override public synchronized void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (installed || !"android".equals(p.packageName)
                || !("android".equals(p.processName) || "system_server".equals(p.processName))) return;
        try {
            int sdk = Class.forName("android.os.Build$VERSION").getField("SDK_INT").getInt(null);
            if (sdk != 35) { XposedBridge.log(TAG + "unsupported SDK " + sdk); return; }
            Class<?> policy = Class.forName("com.android.server.policy.PhoneWindowManager", false, p.classLoader);
            Class<?> manager = Class.forName("com.android.server.policy.KeyCombinationManager", false, p.classLoader);
            Class<?> rule = Class.forName(manager.getName() + "$TwoKeysCombinationRule", false, p.classLoader);
            final Method screenshot = policy.getDeclaredMethod("handleScreenShot", int.class, int.class);
            final Field handled = policy.getDeclaredField("mPowerKeyHandled");
            final Field key1 = rule.getDeclaredField("mKeyCode1");
            final Field key2 = rule.getDeclaredField("mKeyCode2");
            screenshot.setAccessible(true);
            handled.setAccessible(true);
            key1.setAccessible(true);
            key2.setAccessible(true);
            XposedBridge.hookMethod(manager.getDeclaredMethod("addRule", rule), new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam param) {
                    XC_MethodHook.Unhook executeHook = null, cancelHook = null;
                    try {
                        final Object target = param.args[0];
                        int a = key1.getInt(target), b = key2.getInt(target);
                        if (!((a == 24 && b == 26) || (a == 26 && b == 24))) return;
                        Class<?> type = target.getClass();
                        Field owner = null;
                        for (Field f : type.getDeclaredFields()) {
                            if (f.getType() == policy) { owner = f; break; }
                        }
                        if (owner == null) throw new NoSuchFieldException("rule policy owner");
                        owner.setAccessible(true);
                        final Object receiver = owner.get(target);
                        if (receiver == null) throw new IllegalStateException("null policy owner");
                        Method execute = type.getDeclaredMethod("execute");
                        Method cancel = type.getDeclaredMethod("cancel");
                        Method precondition = type.getDeclaredMethod("preCondition");
                        executeHook = XposedBridge.hookMethod(execute, new XC_MethodHook() {
                            @Override protected void beforeHookedMethod(MethodHookParam call) {
                                if (call.thisObject != target) return;
                                try {
                                    screenshot.invoke(receiver, 1, 1);
                                    handled.setBoolean(receiver, true);
                                    call.setResult(null);
                                    XposedBridge.log(TAG + "Power + Volume Up screenshot dispatched");
                                } catch (Throwable e) { report("dispatch failed; retaining stock action", e); }
                            }
                        });
                        cancelHook = XposedBridge.hookMethod(cancel, new XC_MethodHook() {
                            @Override protected void beforeHookedMethod(MethodHookParam call) {
                                if (call.thisObject == target) call.setResult(null);
                            }
                        });
                        XposedBridge.hookMethod(precondition, new XC_MethodHook() {
                            @Override protected void beforeHookedMethod(MethodHookParam call) {
                                if (call.thisObject == target) call.setResult(true);
                            }
                        });
                        XposedBridge.log(TAG + "Power + Volume Up rule hooked: " + type.getName());
                    } catch (Throwable e) {
                        if (cancelHook != null) cancelHook.unhook();
                        if (executeHook != null) executeHook.unhook();
                        report("rule hook failed; retaining stock behavior", e);
                    }
                }
            });
            installed = true;
            XposedBridge.log(TAG + "waiting for native key combination registration (SDK 35)");
        } catch (Throwable e) { report("initialization failed; retaining stock behavior", e); }
    }
}
