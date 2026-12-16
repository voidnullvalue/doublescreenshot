package dev.dualscreenshot;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import com.android.server.policy.PhoneWindowManager;
import com.android.server.policy.KeyCombinationManager;
public class Test {
    public static void main(String[] args) throws Throwable {
        DualScreenshot m=new DualScreenshot();
        XC_LoadPackage.LoadPackageParam p=new XC_LoadPackage.LoadPackageParam();
        p.classLoader=Test.class.getClassLoader(); p.packageName="com.example"; p.processName="com.example";
        m.handleLoadPackage(p); check(XposedBridge.hooks.isEmpty());
        p.packageName="android"; p.processName="android";
        android.os.Build.VERSION.SDK_INT=36; m.handleLoadPackage(p); check(XposedBridge.hooks.isEmpty());
        android.os.Build.VERSION.SDK_INT=35; m.handleLoadPackage(p); check(XposedBridge.hooks.size()==1);
        PhoneWindowManager policy=new PhoneWindowManager();
        KeyCombinationManager manager=new KeyCombinationManager();
        java.lang.reflect.Method add=KeyCombinationManager.class.getDeclaredMethod("addRule",KeyCombinationManager.TwoKeysCombinationRule.class);
        Object down=policy.rule(25), up=policy.rule(24);
        XposedBridge.simulate(add,manager,down); check(XposedBridge.hooks.size()==1);
        XposedBridge.simulate(add,manager,up); check(XposedBridge.hooks.size()==4);
        java.lang.reflect.Method execute=up.getClass().getDeclaredMethod("execute");
        check(Boolean.TRUE.equals(XposedBridge.simulate(up.getClass().getDeclaredMethod("preCondition"),up).result));
        check(!XposedBridge.simulate(execute,down).replaced);
        check(XposedBridge.simulate(execute,up).replaced);
        check(policy.count==1 && policy.source==1 && policy.type==1 && policy.handled());
        policy.fail=true; check(!XposedBridge.simulate(execute,up).replaced);
        check(policy.count==1);
        m.handleLoadPackage(p); check(XposedBridge.hooks.size()==4);
        System.out.println("PASS: scope, SDK guard, native rule selection, dispatch, failure fallback");
    }
    static void check(boolean v){if(!v) throw new AssertionError();}
}
