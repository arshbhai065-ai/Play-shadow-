package com.downloader;

/* JADX INFO: loaded from: classes.dex */
public interface OnDownloadListener {
    void onDownloadComplete();

    void onError(Error error);
}
