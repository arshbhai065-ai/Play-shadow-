package com.downloader.internal;

import com.downloader.Error;
import com.downloader.Priority;
import com.downloader.Response;
import com.downloader.Status;
import com.downloader.request.DownloadRequest;

/* JADX INFO: loaded from: classes.dex */
public class DownloadRunnable implements Runnable {
    public final Priority priority;
    public final DownloadRequest request;
    public final int sequence;

    DownloadRunnable(DownloadRequest downloadRequest) {
        this.request = downloadRequest;
        this.priority = downloadRequest.getPriority();
        this.sequence = downloadRequest.getSequenceNumber();
    }

    @Override // java.lang.Runnable
    public void run() {
        this.request.setStatus(Status.RUNNING);
        Response responseRun = DownloadTask.create(this.request).run();
        if (responseRun.isSuccessful()) {
            this.request.deliverSuccess();
            return;
        }
        if (responseRun.isPaused()) {
            this.request.deliverPauseEvent();
        } else if (responseRun.getError() != null) {
            this.request.deliverError(responseRun.getError());
        } else {
            if (responseRun.isCancelled()) {
                return;
            }
            this.request.deliverError(new Error());
        }
    }
}
