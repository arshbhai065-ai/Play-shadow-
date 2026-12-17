package com.bkuzn.launcher.network;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/* JADX INFO: loaded from: classes.dex */
public class HTMLFileDownloader {
    public static int startDownload(String str, String str2) {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.connect();
            int responseCode = httpURLConnection.getResponseCode();
            if (responseCode == 200) {
                File file = new File(str2);
                if (file.exists()) {
                    file.delete();
                }
                file.getParentFile().mkdirs();
                file.createNewFile();
                InputStream inputStream = httpURLConnection.getInputStream();
                FileOutputStream fileOutputStream = new FileOutputStream(str2);
                byte[] bArr = new byte[4096];
                while (true) {
                    int i = inputStream.read(bArr);
                    if (i == -1) {
                        break;
                    }
                    fileOutputStream.write(bArr, 0, i);
                }
                fileOutputStream.close();
                inputStream.close();
            } else {
                System.out.println("HTMLFileDownloader Error downloading file. Response code: " + responseCode);
            }
            httpURLConnection.disconnect();
            return responseCode;
        } catch (IOException e) {
            System.out.println("/ HTMLFileDownloader Exception downloading file: " + e.getMessage());
            e.printStackTrace();
            return -1;
        }
    }
}
