package com.downloader.core;

import com.downloader.Priority;
import com.downloader.internal.DownloadRunnable;
import java.util.concurrent.FutureTask;

/* JADX INFO: loaded from: classes.dex */
public class DownloadFutureTask extends FutureTask<DownloadRunnable> implements Comparable<DownloadFutureTask> {
    private final DownloadRunnable runnable;

    DownloadFutureTask(DownloadRunnable downloadRunnable) {
        super(downloadRunnable, null);
        this.runnable = downloadRunnable;
    }

    @Override // java.lang.Comparable
    public int compareTo(DownloadFutureTask downloadFutureTask) {
        int i;
        int i2;
        Priority priority = this.runnable.priority;
        Priority priority2 = downloadFutureTask.runnable.priority;
        if (priority == priority2) {
            i = this.runnable.sequence;
            i2 = downloadFutureTask.runnable.sequence;
        } else {
            int iOrdinal = priority2.ordinal();
            int iOrdinal2 = priority.ordinal();
            i = iOrdinal;
            i2 = iOrdinal2;
        }
        return i - i2;
    }
}
