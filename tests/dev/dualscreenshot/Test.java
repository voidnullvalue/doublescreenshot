package dev.dualscreenshot;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;
import com.android.server.policy.PhoneWindowManager;
public class Test {
    public static void main(String[] args) throws Throwable {
        DualScreenshot m = new DualScreenshot();
        XC_LoadPackage.LoadPackageParam p = new XC_LoadPackage.LoadPackageParam();
        p.classLoader=Test.class.getClassLoader(); p.packageName="com.example"; p.processName="com.example";
        m.handleLoadPackage(p); check(XposedBridge.callback==null);
        p.packageName="android"; p.processName="android";
        android.os.Build.VERSION.SDK_INT=36; m.handleLoadPackage(p); check(XposedBridge.callback==null);
        android.os.Build.VERSION.SDK_INT=35; m.handleLoadPackage(p); check(XposedBridge.member.getName().equals("handleRingerChordGesture"));
        PhoneWindowManager policy = new PhoneWindowManager();
        check(XposedBridge.simulate(policy)); check(policy.count==1 && policy.source==1);
        policy.fail=true; check(!XposedBridge.simulate(policy)); check(policy.count==1);
        Object callback=XposedBridge.callback; m.handleLoadPackage(p); check(callback==XposedBridge.callback);
        System.out.println("PASS: scope, SDK guard, dispatch, failure fallback, duplicate registration");
    }
    static void check(boolean v) { if(!v) throw new AssertionError(); }
}
