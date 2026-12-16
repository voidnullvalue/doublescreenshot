package de.robv.android.xposed;
import java.lang.reflect.Member;
import java.util.HashMap;
import java.util.Map;
public final class XposedBridge {
    public static final Map<Member,XC_MethodHook> hooks=new HashMap<>();
    public static XC_MethodHook.Unhook hookMethod(Member m, XC_MethodHook cb) { hooks.put(m,cb); return cb.new Unhook(); }
    public static void log(String s) { System.out.println(s); }
    public static void log(Throwable t) { t.printStackTrace(); }
    public static XC_MethodHook.MethodHookParam simulate(Member m,Object receiver,Object... args) throws Throwable {
        XC_MethodHook.MethodHookParam p=new XC_MethodHook.MethodHookParam();
        p.thisObject=receiver; p.args=args;
        if(hooks.containsKey(m)) hooks.get(m).beforeHookedMethod(p);
        return p;
    }
}
