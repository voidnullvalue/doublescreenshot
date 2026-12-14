package de.robv.android.xposed;
import java.lang.reflect.Member;
public final class XposedBridge {
    public static XC_MethodHook callback;
    public static Member member;
    public static XC_MethodHook.Unhook hookMethod(Member m, XC_MethodHook cb) { member=m; callback=cb; return null; }
    public static void log(String s) { System.out.println(s); }
    public static boolean simulate(Object receiver) throws Throwable {
        XC_MethodHook.MethodHookParam p = new XC_MethodHook.MethodHookParam();
        p.thisObject=receiver; callback.beforeHookedMethod(p); return p.replaced;
    }
}
