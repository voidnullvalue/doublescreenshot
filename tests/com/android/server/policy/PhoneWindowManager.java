package com.android.server.policy;
public class PhoneWindowManager {
    public int count, source;
    public boolean fail;
    private void handleRingerChordGesture() {}
    private void handleScreenShot(int source) { if (fail) throw new IllegalStateException(); count++; this.source=source; }
}
