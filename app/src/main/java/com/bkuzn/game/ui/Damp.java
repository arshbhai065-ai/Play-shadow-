package com.bkuzn.game.ui;

/* JADX INFO: loaded from: classes.dex */
public class Damp {
    public static Boolean isCorrupted = false;
    public static int CurrentDialogId = 0;
    public static int ListitemToSend = 0;
    public static String IP = "188.127.241.74";
    public static int PORNO = 2924;
    public static int cacheStatus = 0;
    public static int playerID = 0;
    public static String nickname = "";
    public static String password_login = "";
    public static String spawnChoice = "train";
    public static Boolean X2 = false;
    public static Boolean ctrl = false;

    public static void setAll(int i, int i2) {
        setCurrentDialogId(i);
        setListitemToSend(i2);
    }

    public static int GetCurrentDialogId() {
        return CurrentDialogId;
    }

    public static int setCurrentDialogId(int i) {
        CurrentDialogId = i;
        return i;
    }

    public static int GetListitemToSend() {
        return ListitemToSend;
    }

    public static int setListitemToSend(int i) {
        ListitemToSend = i;
        return i;
    }

    public static String getNick() {
        return nickname;
    }

    public static String setNick(String str) {
        nickname = str;
        return str;
    }

    public static String getPassword() {
        return password_login;
    }

    public static String setPassword(String str) {
        password_login = str;
        return str;
    }

    public static int GetID() {
        return playerID;
    }

    public static int setUID(int i) {
        playerID = i;
        return i;
    }

    public static int GetGameType() {
        return cacheStatus;
    }

    public static int setGameType(int i) {
        cacheStatus = i;
        return i;
    }

    public static boolean GetX2Status() {
        return X2.booleanValue();
    }

    public static boolean setX2(boolean z) {
        Boolean boolValueOf = Boolean.valueOf(z);
        X2 = boolValueOf;
        return boolValueOf.booleanValue();
    }

    public static boolean getCTRLStatus() {
        return ctrl.booleanValue();
    }

    public static boolean setCTRL(boolean z) {
        Boolean boolValueOf = Boolean.valueOf(z);
        ctrl = boolValueOf;
        return boolValueOf.booleanValue();
    }

    public static String getW_IP() {
        return IP;
    }

    public static String setIP(String str) {
        IP = str;
        return str;
    }

    public static int getW_Port() {
        return PORNO;
    }

    public static int setPort(int i) {
        PORNO = i;
        return i;
    }

    // ---- Launcher -> gamemode login bridge (in memory only, never logged or persisted) ----
    public static volatile boolean autoLoginPending = false;
    public static volatile boolean autoLoginAttempted = false;
    public static volatile int selectedSkinId = -1;      // skin chosen in the 3D creator
    public static volatile boolean newCharacter = false;
    public static volatile String selectedGender = "";   // "male" | "female" (answers the registration gender dialog)
    public static volatile boolean skinSent = false;       // /spskin is sent once per new character

    /** Called by the launcher password screen: arm a single auto-answer of the gamemode login dialog. */
    public static synchronized void armAutoLogin(String pw) {
        password_login = pw == null ? "" : pw;
        autoLoginPending = !password_login.isEmpty();
        autoLoginAttempted = false;
    }

    /** Returns the password exactly once and wipes it, so a wrong password cannot be re-sent in a loop. */
    public static synchronized String takeAutoLoginPassword() {
        if (!autoLoginPending) return null;
        String pw = password_login;
        password_login = "";
        autoLoginPending = false;
        autoLoginAttempted = true;
        return pw;
    }

    public static synchronized void clearLoginState() {
        password_login = "";
        autoLoginPending = false;
        autoLoginAttempted = false;
    }
}
