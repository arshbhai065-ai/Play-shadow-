package com.bkuzn.launcher.cache;

import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class CacheVerificationResult {
    public int checkedFiles;
    public boolean criticalFileDamaged;
    public int damagedFiles;
    public long downloadSizeBytes;
    public CacheVerificationLevel level;
    public int missingFiles;
    public int totalFiles;
    public List<String> foreignFiles = new ArrayList();
    public List<String> foreignFolders = new ArrayList();
    public List<String> filesToDownload = new ArrayList();

    public int getDamagedPercent() {
        int i = this.totalFiles;
        if (i == 0) {
            return 0;
        }
        return ((this.damagedFiles + this.missingFiles) * 100) / i;
    }
}
