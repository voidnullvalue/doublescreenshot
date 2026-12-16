package de.robv.android.xposed;
public abstract class XC_MethodHook {
    protected void beforeHookedMethod(MethodHookParam p) throws Throwable {}
    public static final class MethodHookParam {
        public Object thisObject;
        public Object[] args;
        public boolean replaced;
        public Object result;
        public void setResult(Object result) { this.result=result; replaced=true; }
    }
    public final class Unhook { public void unhook() {} }
}
