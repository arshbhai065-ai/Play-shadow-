package com.bkuzn.game.ui.tab;

/* JADX INFO: loaded from: classes.dex */
public class PlayerData {
    int mID;
    int mLevel;
    String mName;
    int mPing;

    public PlayerData(int i, String str, int i2, int i3) {
        this.mID = i;
        this.mName = str;
        this.mLevel = i2;
        this.mPing = i3;
    }

    public int getId() {
        return this.mID;
    }

    public String getName() {
        return this.mName;
    }

    public int getPing() {
        return this.mPing;
    }

    public int getLevel() {
        return this.mLevel;
    }

    public void setId(int i) {
        this.mID = i;
    }

    public void setName(String str) {
        this.mName = str;
    }

    public void setPing(int i) {
        this.mPing = i;
    }

    public void setLevel(int i) {
        this.mLevel = i;
    }
}
