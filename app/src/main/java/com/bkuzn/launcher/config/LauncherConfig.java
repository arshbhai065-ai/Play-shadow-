package com.bkuzn.launcher.config;

import android.content.Context;
import android.os.Environment;
import android.util.Log;
import com.bkuzn.Settings;
import com.bkuzn.game.ui.Damp;
import com.bumptech.glide.load.Key;
import com.google.common.net.HttpHeaders;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class LauncherConfig {
    private static final String CACHE_FILENAME = "launcher_config_cache.json";
    private static final String TAG = "LauncherConfig";
    private static LauncherConfig sInstance;
    public String projectName;
    public String logoUrl = "";
    public String backgroundUrl = "";
    public String cdnBaseUrl = "";
    public String donateUrl = "";
    public String forumUrl = "";
    public String supportUrl = "";
    public String vkUrl = "";
    public String discordUrl = "";
    public String privacyUrl = "";
    public List<ServerEntry> servers = new ArrayList();
    public List<NewsEntry> news = new ArrayList();
    public boolean cacheEnabled = true;
    public String cacheApiUrl = "";
    public String cacheFilesBaseUrl = "";
    public int versionCode = 1;
    public String versionName = "1.0.0";
    public String updateApkUrl = "";
    public boolean isLoaded = false;
    public boolean isLicenseValid = false;
    public String loadError = null;

    public static class ServerEntry {
        public String ip;
        public int maxOnline;
        public String name;
        public int online;
        public int port;
        public boolean x2;
        public String language = "EN";

        public ServerEntry(String str, String str2, int i, boolean z, int i2, int i3) {
            this.name = str;
            this.ip = str2;
            this.port = i;
            this.x2 = z;
            this.online = i2;
            this.maxOnline = i3;
        }
    }

    public static class NewsEntry {
        public String date;
        public String imageUrl;
        public String text;
        public String title;

        public NewsEntry(String str, String str2, String str3, String str4) {
            this.title = str;
            this.imageUrl = str2;
            this.text = str3;
            this.date = str4;
        }
    }

    public static synchronized LauncherConfig get() {
        if (sInstance == null) {
            sInstance = new LauncherConfig();
        }
        return sInstance;
    }

    private LauncherConfig() {
        this.projectName = "Brevo Mobile RP";
        this.servers.clear();
        this.servers.add(new ServerEntry("Brevo Mobile RP", "188.127.241.74", 2924, false, 0, 100));
    }

    public static String getActiveIp(Context context) {
        if (Damp.IP != null && !Damp.IP.isEmpty()) {
            return Damp.IP;
        }
        LauncherConfig launcherConfig = get();
        if (!launcherConfig.isLoaded && context != null) {
            launcherConfig.loadFromUrl(context, "");
        }
        return (launcherConfig.servers.isEmpty() || launcherConfig.servers.get(0).ip == null || launcherConfig.servers.get(0).ip.isEmpty()) ? "188.127.241.74" : launcherConfig.servers.get(0).ip;
    }

    public static int getActivePort(Context context) {
        if (Damp.PORNO > 0 && Damp.PORNO != 1470 && Damp.PORNO != 3599 && Damp.PORNO != 2060) {
            return Damp.PORNO;
        }
        LauncherConfig launcherConfig = get();
        if (!launcherConfig.isLoaded && context != null) {
            launcherConfig.loadFromUrl(context, "");
        }
        if (launcherConfig.servers.isEmpty() || launcherConfig.servers.get(0).port <= 0 || launcherConfig.servers.get(0).port == 1470 || launcherConfig.servers.get(0).port == 3599 || launcherConfig.servers.get(0).port == 2060) {
            return 2924;
        }
        return launcherConfig.servers.get(0).port;
    }

    public boolean loadFromUrl(Context context, String str) {
        String[] strArr = {"/storage/emulated/0/Android/data/com.shadow.play/files/launcher_config.json", "/storage/emulated/0/Android/Data/com.shadow.play/files/launcher_config.json", Environment.getExternalStorageDirectory() + "/Android/data/com.shadow.play/files/launcher_config.json", Environment.getExternalStorageDirectory() + "/Android/Data/com.shadow.play/files/launcher_config.json"};
        for (int i = 0; i < 4; i++) {
            String str2 = strArr[i];
            File file = new File(str2);
            if (file.exists() && file.length() > 0) {
                try {
                    FileInputStream fileInputStream = new FileInputStream(file);
                    byte[] bArr = new byte[(int) file.length()];
                    fileInputStream.read(bArr);
                    fileInputStream.close();
                    String str3 = new String(bArr, Key.STRING_CHARSET_NAME);
                    LauncherLog.i("Using external config from " + str2);
                    if (parseJson(str3) && isBrevoServerConfig()) {
                        return true;
                    }
                } catch (Exception e) {
                    LauncherLog.e("Failed reading external config " + str2 + ": " + e.getMessage());
                }
            }
        }
        LauncherLog.i("Loading config directly from internal assets/launcher_config.json");
        try {
            InputStream inputStreamOpen = context.getAssets().open("launcher_config.json");
            byte[] bArr2 = new byte[inputStreamOpen.available()];
            inputStreamOpen.read(bArr2);
            inputStreamOpen.close();
            String str4 = new String(bArr2, Key.STRING_CHARSET_NAME);
            LauncherLog.i("Using internal asset config");
            return parseJson(str4);
        } catch (Exception e2) {
            LauncherLog.e("Config asset load failed: " + e2.getMessage());
            this.loadError = "Failed to load configuration";
            LauncherLog.e("Config load FAILED - could not read asset");
            return false;
        }
    }

    private boolean isBrevoServerConfig() {
        return "Brevo Mobile RP".equals(this.projectName)
                && !this.servers.isEmpty()
                && "188.127.241.74".equals(this.servers.get(0).ip)
                && this.servers.get(0).port == 2924;
    }

    private boolean parseJson(String str) {
        try {
            JSONObject jSONObject = new JSONObject(str);
            this.projectName = jSONObject.optString("project_name", "Brevo Mobile RP");
            this.logoUrl = jSONObject.optString("logo_url", "");
            this.backgroundUrl = jSONObject.optString("background_url", "");
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("urls");
            if (jSONObjectOptJSONObject != null) {
                this.cdnBaseUrl = jSONObjectOptJSONObject.optString("cdn", this.cdnBaseUrl);
                this.donateUrl = jSONObjectOptJSONObject.optString("donate", "");
                this.forumUrl = jSONObjectOptJSONObject.optString("forum", "");
                this.supportUrl = jSONObjectOptJSONObject.optString("support", "");
                this.vkUrl = jSONObjectOptJSONObject.optString("vk", "");
                this.discordUrl = jSONObjectOptJSONObject.optString("discord", "");
                this.privacyUrl = jSONObjectOptJSONObject.optString("privacy", "");
            }
            this.servers.clear();
            JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("servers");
            if (jSONArrayOptJSONArray != null) {
                for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                    JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
                    int iOptInt = jSONObject2.optInt("port", 2924);
                    this.servers.add(new ServerEntry(jSONObject2.optString("name", "Brevo Mobile RP"), jSONObject2.optString("ip", "188.127.241.74"), (iOptInt == 1470 || iOptInt == 3599 || iOptInt == 2060) ? 2924 : iOptInt, jSONObject2.optBoolean("x2", false), jSONObject2.optInt("online", 0), jSONObject2.optInt("maxonline", 100)));
                    this.servers.get(this.servers.size() - 1).language = jSONObject2.optString("language", "EN");
                }
            }
            if (this.servers.isEmpty()) {
                this.servers.add(new ServerEntry("Brevo Mobile RP", "188.127.241.74", 2924, false, 0, 100));
            }
            this.news.clear();
            JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("news");
            if (jSONArrayOptJSONArray2 != null) {
                for (int i2 = 0; i2 < jSONArrayOptJSONArray2.length(); i2++) {
                    JSONObject jSONObject3 = jSONArrayOptJSONArray2.getJSONObject(i2);
                    this.news.add(new NewsEntry(jSONObject3.optString("title", ""), jSONObject3.optString("image", ""), jSONObject3.optString("text", ""), jSONObject3.optString("date", "")));
                }
            }
            JSONObject jSONObjectOptJSONObject2 = jSONObject.optJSONObject("cache");
            if (jSONObjectOptJSONObject2 != null) {
                this.cacheEnabled = jSONObjectOptJSONObject2.optBoolean("enabled", true);
                this.cacheApiUrl = jSONObjectOptJSONObject2.optString("api_url", "");
                this.cacheFilesBaseUrl = jSONObjectOptJSONObject2.optString("files_url", "");
            }
            String str2 = this.cacheApiUrl;
            if (str2 == null || str2.isEmpty() || this.cacheApiUrl.contains("xvest5.ru")) {
                this.cacheApiUrl = Settings.GAME_URL_2;
            }
            String str3 = this.cacheFilesBaseUrl;
            if (str3 == null || str3.isEmpty() || this.cacheFilesBaseUrl.contains("xvest5.ru")) {
                this.cacheFilesBaseUrl = Settings.GAME_URL;
            }
            JSONObject jSONObjectOptJSONObject3 = jSONObject.optJSONObject("version");
            if (jSONObjectOptJSONObject3 != null) {
                this.versionCode = jSONObjectOptJSONObject3.optInt("code", 1);
                this.versionName = jSONObjectOptJSONObject3.optString("name", "1.0.0");
                this.updateApkUrl = jSONObjectOptJSONObject3.optString("apk_url", "");
            }
            this.isLoaded = true;
            this.loadError = null;
            this.isLicenseValid = true;
            if (!this.servers.isEmpty()) {
                Damp.setIP(this.servers.get(0).ip);
                Damp.setPort(this.servers.get(0).port);
                Damp.setX2(this.servers.get(0).x2);
            }
            LauncherLog.i("Config parsed OK: " + this.projectName + " | servers=" + this.servers.size() + " | news=" + this.news.size());
            if (!this.servers.isEmpty()) {
                LauncherLog.i("Server[0]: " + this.servers.get(0).ip + ":" + this.servers.get(0).port);
            }
            LauncherLog.i("Cache enabled=" + this.cacheEnabled);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Config parse error: " + e.getMessage());
            this.loadError = "Configuration error: " + e.getMessage();
            return false;
        }
    }

    private String downloadString(String str) {
        try {
            HttpURLConnection httpURLConnection = (HttpURLConnection) new URL(str).openConnection();
            httpURLConnection.setConnectTimeout(10000);
            httpURLConnection.setReadTimeout(15000);
            httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/json");
            httpURLConnection.setRequestProperty("User-Agent", "BRP/612622272");
            httpURLConnection.connect();
            if (httpURLConnection.getResponseCode() != 200) {
                Log.e(TAG, "HTTP " + httpURLConnection.getResponseCode() + " from " + str);
                httpURLConnection.disconnect();
                return null;
            }
            BufferedInputStream bufferedInputStream = new BufferedInputStream(httpURLConnection.getInputStream());
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[4096];
            while (true) {
                int i = bufferedInputStream.read(bArr);
                if (i == -1) {
                    bufferedInputStream.close();
                    httpURLConnection.disconnect();
                    return byteArrayOutputStream.toString(Key.STRING_CHARSET_NAME);
                }
                byteArrayOutputStream.write(bArr, 0, i);
            }
        } catch (Exception e) {
            Log.e(TAG, "Download failed: " + e.getMessage());
            return null;
        }
    }

    private void saveCacheFile(Context context, String str) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(context.getFilesDir(), CACHE_FILENAME));
            fileOutputStream.write(str.getBytes(Key.STRING_CHARSET_NAME));
            fileOutputStream.close();
        } catch (Exception e) {
            Log.w(TAG, "Cache save failed: " + e.getMessage());
        }
    }

    private String loadCacheFile(Context context) {
        try {
            File file = new File(context.getFilesDir(), CACHE_FILENAME);
            if (!file.exists()) {
                return null;
            }
            FileInputStream fileInputStream = new FileInputStream(file);
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[4096];
            while (true) {
                int i = fileInputStream.read(bArr);
                if (i == -1) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, i);
            }
            fileInputStream.close();
            String string = byteArrayOutputStream.toString(Key.STRING_CHARSET_NAME);
            if (!string.contains("xvest5.ru")) {
                return string;
            }
            file.delete();
            return null;
        } catch (Exception e) {
            Log.w(TAG, "Cache load failed: " + e.getMessage());
            return null;
        }
    }
}
