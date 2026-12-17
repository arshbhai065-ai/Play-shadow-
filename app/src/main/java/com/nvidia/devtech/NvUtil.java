package com.nvidia.devtech;

import android.app.Activity;
import android.os.Environment;
import java.util.HashMap;

/* JADX INFO: loaded from: classes2.dex */
public class NvUtil {
    private static NvUtil instance = new NvUtil();
    private Activity activity = null;
    private HashMap<String, String> appLocalValues;

    private NvUtil() {
        HashMap<String, String> map = new HashMap<>();
        this.appLocalValues = map;
        map.put("STORAGE_ROOT", Environment.getExternalStorageDirectory().getAbsolutePath());
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public static NvUtil getInstance() {
        return instance;
    }

    public boolean hasAppLocalValue(String str) {
        return this.appLocalValues.containsKey(str);
    }

    public String getAppLocalValue(String str) {
        return this.appLocalValues.get(str);
    }

    public void setAppLocalValue(String str, String str2) {
        this.appLocalValues.put(str, str2);
    }

    public String getParameter(String str) {
        return this.activity.getIntent().getStringExtra(str);
    }
}
