package com.bkuzn.game;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.system.Os;
import android.view.KeyEvent;
import com.bytedance.shadowhook.ShadowHook;
import com.wardrumstudios.utils.WarMedia;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/* JADX INFO: loaded from: classes.dex */
public class GTASA extends WarMedia {
    static String vmVersion;
    private boolean once = false;

    public static void staticEnterSocialClub() {
    }

    public static void staticExitSocialClub() {
    }

    public void AfterDownloadFunction() {
    }

    public void EnterSocialClub() {
    }

    public void ExitSocialClub() {
    }

    @Override // com.wardrumstudios.utils.WarMedia
    public boolean ServiceAppCommand(String str, String str2) {
        return false;
    }

    @Override // com.wardrumstudios.utils.WarMedia
    public int ServiceAppCommandValue(String str, String str2) {
        return 0;
    }

    public native void main();

    public native void setCurrentScreenSize(int i, int i2);

    static {
        try {
            ShadowHook.init(new ShadowHook.ConfigBuilder().setMode(ShadowHook.Mode.UNIQUE).build());
        } catch (Throwable unused) {
        }
        try {
            System.loadLibrary("ImmEmulatorJ");
        } catch (Throwable unused2) {
        }
        try {
            System.loadLibrary("OpenAL64");
        } catch (Throwable unused3) {
        }
        try {
            System.loadLibrary("OpenAL32");
        } catch (Throwable unused4) {
        }
        try {
            System.loadLibrary("SCAnd");
        } catch (Throwable unused5) {
        }
        try {
            System.loadLibrary("bass");
        } catch (Throwable unused6) {
        }
        try {
            System.loadLibrary("bass_ssl");
        } catch (Throwable unused7) {
        }
        try {
            System.loadLibrary("crashlytics");
        } catch (Throwable unused8) {
        }
        try {
            System.loadLibrary("VLADYKAX64");
        } catch (Throwable th) {
            th.printStackTrace();
        }
        try {
            System.loadLibrary("multiplayer");
        } catch (Throwable th2) {
            th2.printStackTrace();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity
    public void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, android.app.Activity, android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
    }

    @Override // com.wardrumstudios.utils.WarMedia, com.nvidia.devtech.NvEventQueueActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        if (!this.once) {
            this.once = true;
        }
        System.out.println("GTASA onCreate");
        syncGameDirectories();
        ensureAudioFilesCasing();
        super.onCreate(bundle);
    }

    private void syncGameDirectories() {
        try {
            File file = new File("/storage/emulated/0/Android/data/com.shadow.play");
            File file2 = new File("/storage/emulated/0/Android/Data/com.shadow.play");
            File file3 = new File(file, "files");
            File file4 = new File(file2, "files");
            if (file2.exists() && !file.exists()) {
                try {
                    Os.symlink(file2.getAbsolutePath(), file.getAbsolutePath());
                } catch (Throwable unused) {
                    file.mkdirs();
                }
            } else if (file.exists() && !file2.exists()) {
                try {
                    Os.symlink(file.getAbsolutePath(), file2.getAbsolutePath());
                } catch (Throwable unused2) {
                    file2.mkdirs();
                }
            }
            if (file4.exists() && !file3.exists()) {
                try {
                    Os.symlink(file4.getAbsolutePath(), file3.getAbsolutePath());
                } catch (Throwable unused3) {
                    file3.mkdirs();
                }
            } else if (file3.exists() && !file4.exists()) {
                try {
                    Os.symlink(file3.getAbsolutePath(), file4.getAbsolutePath());
                } catch (Throwable unused4) {
                    file4.mkdirs();
                }
            }
            File file5 = file4.exists() ? file4 : file3.exists() ? file3 : null;
            if (file5 != file4) {
                file3 = file4;
            }
            if (file5 == null || !file5.exists()) {
                return;
            }
            if (!file3.exists()) {
                file3.mkdirs();
            }
            String[] strArr = {"texdb", "data", "anim", "SAMP", "audio", "models"};
            for (int i = 0; i < 6; i++) {
                String str = strArr[i];
                File file6 = new File(file5, str);
                File file7 = new File(file3, str);
                if (file6.exists() && !file7.exists()) {
                    try {
                        Os.symlink(file6.getAbsolutePath(), file7.getAbsolutePath());
                    } catch (Throwable unused5) {
                    }
                }
            }
        } catch (Throwable unused6) {
        }
    }

    private void ensureAudioFilesCasing() {
        try {
            File file = new File(getExternalFilesDir(null), "audio/CONFIG");
            if (!file.exists()) {
                file = new File("/storage/emulated/0/Android/data/com.shadow.play/files/audio/CONFIG");
            }
            if (!file.exists()) {
                file = new File("/storage/emulated/0/Android/Data/com.shadow.play/files/audio/CONFIG");
            }
            if (file.exists() && file.isDirectory()) {
                String[][] strArr = {new String[]{"BankLkup.dat", "BANKLKUP.DAT"}, new String[]{"BankSlot.dat", "BANKSLOT.DAT"}, new String[]{"PakFiles.dat", "PAKFILES.DAT"}, new String[]{"EventVol.dat", "EVENTVOL.DAT"}, new String[]{"StrmPaks.dat", "STRMPAKS.DAT"}, new String[]{"TrakLkup.dat", "TRAKLKUP.DAT"}};
                for (int i = 0; i < 6; i++) {
                    String[] strArr2 = strArr[i];
                    File file2 = new File(file, strArr2[0]);
                    File file3 = new File(file, strArr2[1]);
                    if (file2.exists() && !file3.exists()) {
                        try {
                            try {
                                Os.symlink(file2.getAbsolutePath(), file3.getAbsolutePath());
                            } catch (Throwable unused) {
                                FileInputStream fileInputStream = new FileInputStream(file2);
                                try {
                                    FileOutputStream fileOutputStream = new FileOutputStream(file3);
                                    try {
                                        byte[] bArr = new byte[8192];
                                        while (true) {
                                            int i2 = fileInputStream.read(bArr);
                                            if (i2 <= 0) {
                                                break;
                                            }
                                            fileOutputStream.write(bArr, 0, i2);
                                        }
                                        fileOutputStream.close();
                                        fileInputStream.close();
                                    } catch (Throwable th2) {
                                        try {
                                            fileOutputStream.close();
                                        } catch (Throwable th3) {
                                            th2.addSuppressed(th3);
                                        }
                                        throw th2;
                                    }
                                } catch (Throwable th4) {
                                    fileInputStream.close();
                                    throw th4;
                                }
                            }
                        } catch (Throwable unused2) {
                            continue;
                        }
                    }
                }
            }
        } catch (Throwable unused3) {
        }
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onDestroy() {
        System.out.println("GTASA onDestroy");
        super.onDestroy();
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        return super.onKeyDown(i, keyEvent);
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onPause() {
        System.out.println("GTASA onPause");
        super.onPause();
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, android.app.Activity
    public void onRestart() {
        System.out.println("GTASA onRestart");
        super.onRestart();
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onResume() {
        System.out.println("GTASA onResume");
        super.onResume();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStart() {
        System.out.println("GTASA onStart");
        super.onStart();
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    public void onStop() {
        System.out.println("GTASA onStop");
        super.onStop();
    }
}
