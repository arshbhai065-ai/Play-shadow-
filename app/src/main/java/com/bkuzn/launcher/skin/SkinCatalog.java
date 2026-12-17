package com.bkuzn.launcher.skin;

import android.content.Context;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** Reads assets/skins/skins.json (generated from the supplied Skins.rar DFF/TXD files). */
public final class SkinCatalog {
    public static final class Skin {
        public final int id;          // GTA:SA ped skin ID sent to the gamemode
        public final String model;    // folder inside assets/skins/
        public final String gender;   // "male" | "female"
        public final String label;
        public final float height;
        Skin(int id, String model, String gender, String label, float height) {
            this.id = id; this.model = model; this.gender = gender; this.label = label; this.height = height;
        }
    }

    private static List<Skin> cache;

    public static synchronized List<Skin> all(Context c) {
        if (cache != null) return cache;
        List<Skin> out = new ArrayList<>();
        try {
            InputStream in = c.getAssets().open("skins/skins.json");
            byte[] b = new byte[in.available()];
            int n = 0; while (n < b.length) { int r = in.read(b, n, b.length - n); if (r < 0) break; n += r; }
            in.close();
            JSONArray arr = new JSONObject(new String(b, "UTF-8")).getJSONArray("skins");
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                out.add(new Skin(o.getInt("id"), o.getString("model"), o.getString("gender"), o.getString("label"), (float) o.optDouble("height", 1.85)));
            }
        } catch (Exception ignored) { }
        cache = out;
        return out;
    }

    public static List<Skin> byGender(Context c, String gender) {
        List<Skin> out = new ArrayList<>();
        for (Skin s : all(c)) if (s.gender.equals(gender)) out.add(s);
        return out;
    }

    public static Skin byId(Context c, int id) {
        for (Skin s : all(c)) if (s.id == id) return s;
        return null;
    }
}
