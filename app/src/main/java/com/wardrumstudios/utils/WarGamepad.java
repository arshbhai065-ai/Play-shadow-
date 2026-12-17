package com.wardrumstudios.utils;

import android.view.ViewParent;

/* JADX INFO: loaded from: classes2.dex */
public class WarGamepad extends WarBilling {
    public float GetGamepadAxis(int i) {
        return 0.0f;
    }

    public float GetGamepadAxis(int i, int i2) {
        return 0.0f;
    }

    public int GetGamepadButtons() {
        return 0;
    }

    public int GetGamepadButtons(int i) {
        return 0;
    }

    public int GetGamepadType() {
        return -1;
    }

    public int GetGamepadType(int i) {
        return 0;
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity
    public native boolean processTouchpadAsPointer(ViewParent viewParent, boolean z);

    public int GetGamepadTrack(int i, int i2, int i3) {
        System.out.println("**** GetGamepadTrack()");
        return 0;
    }

    public int GetGamepadTrack(int i, int i2) {
        System.out.println("**** GetGamepadTrack()");
        return 0;
    }
}
