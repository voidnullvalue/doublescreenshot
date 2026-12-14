package de.robv.android.xposed;
public abstract class XC_MethodHook {
    public XC_MethodHook() {}
    protected void beforeHookedMethod(MethodHookParam p) throws Throwable {}
    public static final class MethodHookParam {
        public Object thisObject;
        public boolean replaced;
        public void setResult(Object result) { replaced = true; }
    }
    public final class Unhook {}
}
