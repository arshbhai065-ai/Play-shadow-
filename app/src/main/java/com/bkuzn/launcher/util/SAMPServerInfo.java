package com.bkuzn.launcher.util;

import android.os.Parcel;
import android.os.Parcelable;

/* JADX INFO: loaded from: classes.dex */
public final class SAMPServerInfo implements Parcelable {
    public static final CREATOR CREATOR = new CREATOR();
    private String address;
    private int currentPlayerCount;
    private boolean favorite;
    private boolean hasPassword;
    private int id;
    private String language;
    private int maxPlayerCount;
    private int ping;
    private int port;
    private int projId;
    private boolean queryed;
    private String serverMode;
    private String serverName;
    private Status serverStatus;
    private Official type;

    public enum Official {
        OFFICIAL,
        HOSTED,
        CUSTOM
    }

    public enum Status {
        OFFLINE,
        ONLINE
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    public static final class CREATOR implements Parcelable.Creator<SAMPServerInfo> {
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SAMPServerInfo createFromParcel(Parcel parcel) {
            return new SAMPServerInfo(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public SAMPServerInfo[] newArray(int i) {
            return new SAMPServerInfo[i];
        }
    }

    public SAMPServerInfo(int i, int i2, String str, String str2, int i3, int i4, int i5, int i6, int i7, int i8, String str3) {
        Official official;
        this.projId = i;
        this.id = i2;
        this.queryed = false;
        this.address = str2;
        this.serverName = str;
        this.port = i3;
        this.currentPlayerCount = i4;
        this.maxPlayerCount = i5;
        this.hasPassword = i6 != 0;
        this.serverMode = "Android";
        this.language = str3;
        this.serverStatus = i7 != 0 ? Status.ONLINE : Status.OFFLINE;
        this.ping = 1;
        this.favorite = i8 != 0;
        if (i == 0) {
            official = Official.OFFICIAL;
        } else {
            official = i == 1 ? Official.HOSTED : Official.CUSTOM;
        }
        this.type = official;
    }

    public SAMPServerInfo(Parcel parcel) {
        this(parcel.readInt(), parcel.readInt(), parcel.readString(), parcel.readString(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readString());
    }

    public SAMPServerInfo() {
        this(0, 0, "", "0.0.0.0", 0, 0, 0, 0, 0, 0, "");
    }

    public final int getProjId() {
        return this.projId;
    }

    public final void setProjId(int i) {
        this.projId = i;
    }

    public final int getId() {
        return this.id;
    }

    public final void setId(int i) {
        this.id = i;
    }

    public final boolean getQueried() {
        return this.queryed;
    }

    public final void setQueried(boolean z) {
        this.queryed = z;
    }

    public final String getAddress() {
        return this.address;
    }

    public final void setAddress(String str) {
        this.address = str;
    }

    public final String getServerName() {
        return this.serverName;
    }

    public final void setServerName(String str) {
        this.serverName = str;
    }

    public final int getPort() {
        return this.port;
    }

    public final void setPort(int i) {
        this.port = i;
    }

    public final int getCurrentPlayerCount() {
        return this.currentPlayerCount;
    }

    public final void setCurrentPlayerCount(int i) {
        this.currentPlayerCount = i;
    }

    public final int getMaxPlayerCount() {
        return this.maxPlayerCount;
    }

    public final void setMaxPlayerCount(int i) {
        this.maxPlayerCount = i;
    }

    public final boolean getHasPassword() {
        return this.hasPassword;
    }

    public final void setHasPassword(boolean z) {
        this.hasPassword = z;
    }

    public final String getServerMode() {
        return this.serverMode;
    }

    public final void setServerMode(String str) {
        this.serverMode = str;
    }

    public final String getLanguage() {
        return this.language;
    }

    public final void setLanguage(String str) {
        this.language = str;
    }

    public final Status getServerStatus() {
        return this.serverStatus;
    }

    public final void setServerStatus(Status status) {
        this.serverStatus = status;
    }

    public final int getPing() {
        return this.ping;
    }

    public final void setPing(int i) {
        this.ping = i;
    }

    public final boolean getFavorite() {
        return this.favorite;
    }

    public final void setFavorite(boolean z) {
        this.favorite = z;
    }

    public final Official getType() {
        return this.type;
    }

    public final void setType(Official official) {
        this.type = official;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeString(String.valueOf(this.id));
        parcel.writeString(this.address);
        parcel.writeInt(this.port);
        parcel.writeInt(this.hasPassword ? 1 : 0);
        parcel.writeInt(this.currentPlayerCount);
        parcel.writeInt(this.maxPlayerCount);
        parcel.writeString(this.serverName);
        parcel.writeString(this.serverMode);
        parcel.writeInt(this.serverStatus.ordinal());
        parcel.writeInt(this.ping);
        parcel.writeInt(this.type.ordinal());
    }

    public final String json() {
        return "address : " + this.address + "\n port : " + this.port;
    }
}
