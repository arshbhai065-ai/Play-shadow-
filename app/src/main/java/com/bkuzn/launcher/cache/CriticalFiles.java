package com.bkuzn.launcher.cache;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/* JADX INFO: loaded from: classes.dex */
public class CriticalFiles {
    public static final Set<String> LIST = new HashSet(Arrays.asList("libs/arm64-v8a/libGTASA.so", "libs/arm64-v8a/libSamp.so", "libs/armeabi-v7a/libGTASA.so", "libs/armeabi-v7a/libSamp.so", "texdb/gta3.img", "texdb/gta_int.img", "anim/anim.img", "texdb/gta3/gta3.img", "texdb/gta3/gta_int.img", "models/gta3.img", "models/gta_int.img"));
    public static final Set<String> SKIP_UPDATE = new HashSet(Arrays.asList("gta_sa.set", "SAMP/settings.ini", "SAMPtelem.set", "SAMP/logcat.log", "SAMP/crash.log", "Adjustable.cfg", "data/timecyc.dat", "data/colorcycle.dat"));
    public static final Set<String> FORBIDDEN_FOLDERS = new HashSet(Arrays.asList("mods", "cleo", "scripts", "inject", "asi", "plugins"));
}
