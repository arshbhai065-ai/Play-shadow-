package com.downloader.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AppDbHelper implements DbHelper {
    public static final String TABLE_NAME = "prdownloader";
    private final SQLiteDatabase db;

    public AppDbHelper(Context context) {
        this.db = new DatabaseOpenHelper(context).getWritableDatabase();
    }

    @Override // com.downloader.database.DbHelper
    public DownloadModel find(int i) {
        DownloadModel downloadModel = null;
        Cursor cursor = null;
        try {
            cursor = this.db.rawQuery("SELECT * FROM prdownloader WHERE id = " + i, null);
            if (cursor != null && cursor.moveToFirst()) {
                downloadModel = new DownloadModel();
                downloadModel.setId(i);
                downloadModel.setUrl(cursor.getString(cursor.getColumnIndex("url")));
                downloadModel.setETag(cursor.getString(cursor.getColumnIndex("etag")));
                downloadModel.setDirPath(cursor.getString(cursor.getColumnIndex("dir_path")));
                downloadModel.setFileName(cursor.getString(cursor.getColumnIndex("file_name")));
                downloadModel.setTotalBytes(cursor.getLong(cursor.getColumnIndex("total_bytes")));
                downloadModel.setDownloadedBytes(cursor.getLong(cursor.getColumnIndex("downloaded_bytes")));
                downloadModel.setLastModifiedAt(cursor.getLong(cursor.getColumnIndex("last_modified_at")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return downloadModel;
    }

    @Override // com.downloader.database.DbHelper
    public void insert(DownloadModel downloadModel) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put("id", Integer.valueOf(downloadModel.getId()));
            contentValues.put("url", downloadModel.getUrl());
            contentValues.put("etag", downloadModel.getETag());
            contentValues.put("dir_path", downloadModel.getDirPath());
            contentValues.put("file_name", downloadModel.getFileName());
            contentValues.put("total_bytes", Long.valueOf(downloadModel.getTotalBytes()));
            contentValues.put("downloaded_bytes", Long.valueOf(downloadModel.getDownloadedBytes()));
            contentValues.put("last_modified_at", Long.valueOf(downloadModel.getLastModifiedAt()));
            this.db.insert(TABLE_NAME, null, contentValues);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.downloader.database.DbHelper
    public void update(DownloadModel downloadModel) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put("url", downloadModel.getUrl());
            contentValues.put("etag", downloadModel.getETag());
            contentValues.put("dir_path", downloadModel.getDirPath());
            contentValues.put("file_name", downloadModel.getFileName());
            contentValues.put("total_bytes", Long.valueOf(downloadModel.getTotalBytes()));
            contentValues.put("downloaded_bytes", Long.valueOf(downloadModel.getDownloadedBytes()));
            contentValues.put("last_modified_at", Long.valueOf(downloadModel.getLastModifiedAt()));
            this.db.update(TABLE_NAME, contentValues, "id = ? ", new String[]{String.valueOf(downloadModel.getId())});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.downloader.database.DbHelper
    public void updateProgress(int i, long j, long j2) {
        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put("downloaded_bytes", Long.valueOf(j));
            contentValues.put("last_modified_at", Long.valueOf(j2));
            this.db.update(TABLE_NAME, contentValues, "id = ? ", new String[]{String.valueOf(i)});
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.downloader.database.DbHelper
    public void remove(int i) {
        try {
            this.db.execSQL("DELETE FROM prdownloader WHERE id = " + i);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.downloader.database.DbHelper
    public List<DownloadModel> getUnwantedModels(int i) {
        ArrayList arrayList = new ArrayList();
        long j = ((long) (i * 24 * 60 * 60)) * 1000;
        Cursor cursorRawQuery = null;
        try {
            try {
                cursorRawQuery = this.db.rawQuery("SELECT * FROM prdownloader WHERE last_modified_at <= " + (System.currentTimeMillis() - j), null);
                if (cursorRawQuery != null && cursorRawQuery.moveToFirst()) {
                    do {
                        DownloadModel downloadModel = new DownloadModel();
                        downloadModel.setId(cursorRawQuery.getInt(cursorRawQuery.getColumnIndex("id")));
                        downloadModel.setUrl(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("url")));
                        downloadModel.setETag(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("etag")));
                        downloadModel.setDirPath(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("dir_path")));
                        downloadModel.setFileName(cursorRawQuery.getString(cursorRawQuery.getColumnIndex("file_name")));
                        downloadModel.setTotalBytes(cursorRawQuery.getLong(cursorRawQuery.getColumnIndex("total_bytes")));
                        downloadModel.setDownloadedBytes(cursorRawQuery.getLong(cursorRawQuery.getColumnIndex("downloaded_bytes")));
                        downloadModel.setLastModifiedAt(cursorRawQuery.getLong(cursorRawQuery.getColumnIndex("last_modified_at")));
                        arrayList.add(downloadModel);
                    } while (cursorRawQuery.moveToNext());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return arrayList;
        } finally {
            if (cursorRawQuery != null) {
                cursorRawQuery.close();
            }
        }
    }

    @Override // com.downloader.database.DbHelper
    public void clear() {
        try {
            this.db.delete(TABLE_NAME, null, null);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
