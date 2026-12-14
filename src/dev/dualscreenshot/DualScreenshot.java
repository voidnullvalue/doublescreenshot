package dev.dualscreenshot;

import java.lang.reflect.Method;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Android 15: reuse the existing ringer chord and native screenshot pipeline. */
public final class DualScreenshot implements IXposedHookLoadPackage {
    private static final String TAG = "DualScreenshot: ";
    private static final int SCREENSHOT_KEY_CHORD = 1;
    private static boolean installed;

    @Override public synchronized void handleLoadPackage(XC_LoadPackage.LoadPackageParam p) {
        if (installed || !"android".equals(p.packageName)
                || !("android".equals(p.processName) || "system_server".equals(p.processName))) return;
        try {
            int sdk = Class.forName("android.os.Build$VERSION").getField("SDK_INT").getInt(null);
            if (sdk != 35) { XposedBridge.log(TAG + "unsupported SDK " + sdk); return; }
            Class<?> policy = Class.forName("com.android.server.policy.PhoneWindowManager", false, p.classLoader);
            Method ringer = policy.getDeclaredMethod("handleRingerChordGesture");
            final Method screenshot = policy.getDeclaredMethod("handleScreenShot", int.class);
            if (ringer.getReturnType() != void.class || screenshot.getReturnType() != void.class) {
                XposedBridge.log(TAG + "unexpected framework signatures; no hook installed"); return;
            }
            screenshot.setAccessible(true);
            XposedBridge.hookMethod(ringer, new XC_MethodHook() {
                @Override protected void beforeHookedMethod(MethodHookParam param) {
                    try {
                        screenshot.invoke(param.thisObject, SCREENSHOT_KEY_CHORD);
                        param.setResult(null);
                    } catch (Exception e) {
                        XposedBridge.log(TAG + "screenshot dispatch failed; retaining original action: " + e);
                    }
                }
            });
            installed = true;
            XposedBridge.log(TAG + "hook installed (Android 15)");
        } catch (Throwable e) {
            XposedBridge.log(TAG + "hook unavailable; retaining stock behavior: " + e);
        }
    }
}
