package com.wardrumstudios.utils;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import com.nvidia.devtech.NvUtil;
import java.io.File;

/* JADX INFO: loaded from: classes2.dex */
public class WarMedia extends WarGamepad {
    private String baseDirectory;
    private String baseDirectoryRoot;

    /* JADX WARN: Code duplicated, block: B:27:0x007c  */
    public String GetGameBaseDirectory() {
        if (Environment.getExternalStorageState().equals("mounted")) {
            try {
                File file = new File("/storage/emulated/0/Android/Data/com.shadow.play/files");
                File file2 = new File("/storage/emulated/0/Android/data/com.shadow.play/files");
                File externalFilesDir = getExternalFilesDir(null);
                if (!new File(file, "texdb").exists() && !new File(file, "data").exists()) {
                    if (new File(file2, "texdb").exists() || new File(file2, "data").exists()) {
                        file = file2;
                    } else if (externalFilesDir == null || !(new File(externalFilesDir, "texdb").exists() || new File(externalFilesDir, "data").exists())) {
                        if (!file2.exists()) {
                            if (!file.exists()) {
                                if (externalFilesDir != null) {
                                    file = externalFilesDir;
                                }
                            }
                        }
                        file = file2;
                    } else {
                        file = externalFilesDir;
                    }
                }
                String absolutePath = file.getAbsolutePath();
                int iIndexOf = absolutePath.indexOf("/Android");
                if (iIndexOf != -1) {
                    this.baseDirectoryRoot = absolutePath.substring(0, iIndexOf);
                } else {
                    this.baseDirectoryRoot = "/storage/emulated/0";
                }
                return absolutePath + "/";
            } catch (Exception unused) {
            }
        }
        return "/storage/emulated/0/Android/data/com.shadow.play/files/";
    }

    @Override // com.nvidia.devtech.NvEventQueueActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        this.baseDirectory = GetGameBaseDirectory();
        NvUtil.getInstance().setActivity(this);
        NvUtil.getInstance().setAppLocalValue("STORAGE_ROOT", this.baseDirectory);
        NvUtil.getInstance().setAppLocalValue("STORAGE_ROOT_BASE", this.baseDirectoryRoot);
        super.onCreate(bundle);
    }

    public void ShowKeyboard(int i) {
        System.out.println("**** ShowKeyboard");
    }

    public boolean IsKeyboardShown() {
        System.out.println("**** IsKeyboardShown");
        return false;
    }

    public void PlayMovie(String str, float f) {
        System.out.println("**** PlayMovie");
    }

    public void PlayMovieInFile(String str, float f, int i, int i2) {
        System.out.println("**** PlayMovieInFile");
    }

    public void PlayMovieInWindow(String str, int i, int i2, int i3, int i4, float f, int i5, int i6, int i7) {
        System.out.println("**** PlayMovieInWindow");
    }

    public void StopMovie() {
        System.out.println("**** StopMovie");
    }

    public void MovieSetSkippable(boolean z) {
        System.out.println("**** MovieSetSkippable");
    }

    public int IsMoviePlaying() {
        System.out.println("**** IsMoviePlaying");
        return 0;
    }

    public boolean DeleteFile(String str) {
        System.out.println("**** DeleteFile");
        return true;
    }

    public boolean FileRename(String str, String str2, int i) {
        System.out.println("**** FileRename");
        return true;
    }

    public int GetDeviceLocale() {
        System.out.println("**** GetDeviceLocale");
        return 7;
    }

    public boolean IsPhone() {
        System.out.println("**** IsPhone");
        return true;
    }

    public int GetDeviceType() {
        System.out.println("Build info version device  " + Build.DEVICE);
        System.out.println("Build MANUFACTURER  " + Build.MANUFACTURER);
        System.out.println("Build BOARD  " + Build.BOARD);
        System.out.println("Build DISPLAY  " + Build.DISPLAY);
        System.out.println("Build CPU_ABI  " + Build.CPU_ABI);
        System.out.println("Build CPU_ABI2  " + Build.CPU_ABI2);
        System.out.println("Build HARDWARE  " + Build.HARDWARE);
        System.out.println("Build MODEL  " + Build.MODEL);
        System.out.println("Build PRODUCT  " + Build.PRODUCT);
        return (IsPhone() ? 1 : 0) + 0 + 4 + 512;
    }

    public int GetDeviceInfo(int i) {
        System.out.println("**** GetDeviceInfo");
        if (i != 0) {
            if (i != 1) {
                return -1;
            }
            System.out.println("Return for touchsreen 1");
        }
        return 1;
    }

    public String GetAndroidBuildinfo(int i) {
        System.out.println("**** GetAndroidBuildinfo " + i);
        if (i == 0) {
            return Build.MANUFACTURER;
        }
        if (i != 1) {
            return i != 2 ? "UNKNOWN" : Build.MODEL;
        }
        return Build.PRODUCT;
    }

    public String OBFU_GetDeviceID() {
        System.out.println("**** OBFU_GetDeviceID");
        return "no id";
    }

    public String FileGetArchiveName(int i) {
        System.out.println("**** FileGetArchiveName " + i);
        return "";
    }

    public boolean IsAppInstalled(String str) {
        System.out.println("**** IsAppInstalled");
        return false;
    }

    public void OpenLink(String str) {
        startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
        System.out.println("**** OpenLink");
    }

    public void LoadAllGamesFromCloud() {
        System.out.println("**** LoadAllGamesFromCloud");
    }

    public String LoadGameFromCloud(int i, byte[] bArr) {
        System.out.println("**** LoadGameFromCloud");
        return "";
    }

    public void SaveGameToCloud(int i, byte[] bArr, int i2) {
        System.out.println("**** SaveGameToCloud");
    }

    public boolean IsCloudAvailable() {
        System.out.println("**** IsCloudAvailable");
        return false;
    }

    public boolean NewCloudSaveAvailable(int i) {
        System.out.println("**** NewCloudSaveAvailable");
        return false;
    }

    public void MovieKeepAspectRatio(boolean z) {
        System.out.println("**** MovieKeepAspectRatio");
    }

    public void MovieSetText(String str, boolean z, boolean z2) {
        System.out.println("**** MovieSetText");
    }

    public void MovieDisplayText(boolean z) {
        System.out.println("**** MovieDisplayText");
    }

    public void MovieClearText(boolean z) {
        System.out.println("**** MovieClearText");
    }

    public void MovieSetTextScale(int i) {
        System.out.println("**** MovieSetTextScale");
    }

    public int GetSpecialBuildType() {
        System.out.println("**** GetSpecialBuildType");
        return 0;
    }

    public void SendStatEvent(String str) {
        System.out.println("**** SendStatEvent");
    }

    public void SendStatEvent(String str, boolean z) {
        System.out.println("**** SendStatEvent");
    }

    public void SendStatEvent(String str, String str2, String str3, boolean z) {
        System.out.println("**** SendStatEvent");
    }

    public void SendTimedStatEventEnd(String str) {
        System.out.println("**** SendTimedStatEventEnd");
    }

    public void SendStatEvent(String str, String str2, String str3) {
        System.out.println("**** SendStatEvent1");
    }

    public int GetTotalMemory() {
        System.out.println("**** GetTotalMemory");
        return 0;
    }

    public int GetLowThreshhold() {
        System.out.println("**** GetLowThreshhold");
        return 0;
    }

    public int GetAvailableMemory() {
        System.out.println("**** GetAvailableMemory");
        return 0;
    }

    public float GetScreenWidthInches() {
        System.out.println("**** GetScreenWidthInches");
        return 0.0f;
    }

    public String GetAppId() {
        System.out.println("**** GetAppId");
        return "";
    }

    public void ScreenSetWakeLock(boolean z) {
        System.out.println("**** ScreenSetWakeLock");
    }

    public boolean ServiceAppCommand(String str, String str2) {
        System.out.println("**** ServiceAppCommand " + str + " " + str2);
        return false;
    }

    public int ServiceAppCommandValue(String str, String str2) {
        System.out.println("**** ServiceAppCommandValue " + str + " " + str2);
        return 0;
    }

    public boolean ServiceAppCommandInt(String str, int i) {
        System.out.println("**** ServiceAppCommandInt " + str + " " + i);
        return false;
    }

    public boolean isWiFiAvailable() {
        System.out.println("**** isWiFiAvailable ");
        return false;
    }

    public boolean isNetworkAvailable() {
        System.out.println("**** isNetworkAvailable ");
        return false;
    }

    public boolean isTV() {
        System.out.println("**** isTV ");
        return false;
    }

    public void CreateTextBox(int i, int i2, int i3, int i4, int i5) {
        System.out.println("**** CreateTextBox ");
    }

    public boolean ConvertToBitmap(byte[] bArr, int i) {
        System.out.println("**** ConvertToBitmap ");
        return false;
    }

    public void VibratePhone(int i) {
        System.out.println("**** VibratePhone ");
    }

    public void VibratePhoneEffect(int i) {
        System.out.println("**** VibratePhoneEffect ");
    }

    public void PlayMovieInWindow(String str, int i, int i2, int i3, int i4, float f, int i5, int i6, int i7, boolean z) {
        System.out.println("**** PlayMovieInWindow ");
    }
}
