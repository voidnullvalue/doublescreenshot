package com.android.server.policy;
public class PhoneWindowManager {
    public int count, source, type;
    public boolean fail;
    private boolean mPowerKeyHandled;
    public boolean handled(){return mPowerKeyHandled;}
    private void handleScreenShot(int source,int type) {
        if(fail) throw new IllegalStateException();
        count++; this.source=source; this.type=type;
    }
    public KeyCombinationManager.TwoKeysCombinationRule rule(int key) {
        return new KeyCombinationManager.TwoKeysCombinationRule(key,26) {
            boolean preCondition(){return false;}
            void execute(){mPowerKeyHandled=false;}
            void cancel(){mPowerKeyHandled=false;}
        };
    }
}
