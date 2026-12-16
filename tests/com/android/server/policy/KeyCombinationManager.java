package com.android.server.policy;
public class KeyCombinationManager {
    public abstract static class TwoKeysCombinationRule {
        private int mKeyCode1,mKeyCode2;
        TwoKeysCombinationRule(int a,int b){mKeyCode1=a;mKeyCode2=b;}
        abstract boolean preCondition();
        abstract void execute();
        abstract void cancel();
    }
    void addRule(TwoKeysCombinationRule rule){}
}
