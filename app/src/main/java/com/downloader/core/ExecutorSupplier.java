package com.downloader.core;

import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public interface ExecutorSupplier {
    Executor forBackgroundTasks();

    DownloadExecutor forDownloadTasks();

    Executor forMainThreadTasks();
}
