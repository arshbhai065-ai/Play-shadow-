package com.bkuzn.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class Preferences {
    public static final String EMAIL = "EMAIL";
    public static final String FILES = "FILES";
    public static final String FIRST_START = "FIRST_START";
    public static final String GRAPHICS = "GRAPHICS";
    private static final String NAME = "preferences";
    public static final String NICKNAME = "NICKNAME";
    public static final String NOTIFICATION = "NOTIFICATION";
    public static String USER_FCM_KEY = "USER_FCM_REG_KEY";
    public static final String VOICECHAT = "VOICE_CHAT";

    public static <T> void putObject(Context context, String str, T t) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(NAME, 0).edit();
        editorEdit.putString(str, new Gson().toJson(t));
        editorEdit.apply();
    }

    public static <T> T getObject(Context context, String str, Class<T> cls) {
        SharedPreferences sharedPreferences = context.getSharedPreferences(NAME, 0);
        if (sharedPreferences.contains(str)) {
            return (T) new Gson().fromJson(sharedPreferences.getString(str, ""), (Class) cls);
        }
        return null;
    }

    public static <T> void putList(Context context, String str, ArrayList<T> arrayList) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(NAME, 0).edit();
        editorEdit.putString(str, new Gson().toJson(arrayList));
        editorEdit.apply();
    }

    public static void putFilesData(Context context, String str, HashMap<String, String> map) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(NAME, 0).edit();
        editorEdit.putString(str, new GsonBuilder().enableComplexMapKeySerialization().setPrettyPrinting().create().toJson(map, new TypeToken<HashMap<String, String>>() { // from class: com.bkuzn.launcher.Preferences.1
        }.getType()));
        editorEdit.apply();
    }

    public static HashMap<String, String> restoreFilesData(Context context, String str) {
        HashMap<String, String> map = new HashMap<>();
        SharedPreferences sharedPreferences = context.getSharedPreferences(NAME, 0);
        if (sharedPreferences.contains(str)) {
            map.putAll((Map) new Gson().fromJson(sharedPreferences.getString(str, ""), new TypeToken<HashMap<String, String>>() { // from class: com.bkuzn.launcher.Preferences.2
            }.getType()));
        }
        return map;
    }

    public static void putString(Context context, String str, String str2) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(NAME, 0).edit();
        editorEdit.putString(str, str2);
        editorEdit.apply();
    }

    public static String getString(Context context, String str) {
        return context.getSharedPreferences(NAME, 0).getString(str, "");
    }

    public static String getString(Context context, String str, String str2) {
        return context.getSharedPreferences(NAME, 0).getString(str, str2);
    }

    public static void putBoolean(Context context, String str, boolean z) {
        SharedPreferences.Editor editorEdit = context.getSharedPreferences(NAME, 0).edit();
        editorEdit.putBoolean(str, z);
        editorEdit.apply();
    }

    public static boolean getBoolean(Context context, String str) {
        return context.getSharedPreferences(NAME, 0).getBoolean(str, false);
    }

    public static boolean getBoolean(Context context, String str, boolean z) {
        return context.getSharedPreferences(NAME, 0).getBoolean(str, z);
    }

    public static void clear(Context context, String str) {
        context.getSharedPreferences(NAME, 0).edit().remove(str).apply();
    }

    public static boolean existKey(Context context, String str) {
        return context.getSharedPreferences(NAME, 0).contains(str);
    }
}
