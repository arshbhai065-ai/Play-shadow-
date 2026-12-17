package com.bkuzn.game.ui;

// Live player data pushed by the gamemode for the launcher's native UI.
// Protocol: the gamemode answers the /spdata command with ONE hidden
// client message:  SPUI|money=..|bank=..|level=..|exp=..|frac=..|rank=..|job=..|phone=..
// SAMP.addChatMessageToView feeds every server message through parse();
// SPUI packets update this store and are never shown in chat.
public class SpUiData {
    public interface Listener {
        void onSpUiData();
    }

    public static boolean hasData = false;
    public static int money = 0;
    public static int bank = 0;
    public static int level = 0;
    public static int exp = 0;
    public static int frac = 0;
    public static int rank = 0;
    public static int job = 0;
    public static int phone = 0;
    // Shadow Coins (SC) - the gamemode's premium currency (accounts.donate).
    public static int sc = 0;

    // ---- Gamemode-configured map locations (streamed via /spmap) ----
    public static class Loc {
        public int id;
        public String name = "";
        public String cat = "";
        public String desc = "";
        public String icon = "";
        public float x;
        public float y;
    }

    public static final java.util.ArrayList<Loc> LOCATIONS = new java.util.ArrayList<Loc>();
    public static float mapMinX = 1000f;
    public static float mapMaxX = 2700f;
    public static float mapMinY = 1700f;
    public static float mapMaxY = 3000f;
    public static boolean mapReady = false;


    private static final java.util.ArrayList<Listener> LISTENERS = new java.util.ArrayList<Listener>();

    public static void setListener(Listener l) {
        if (l != null && !LISTENERS.contains(l)) LISTENERS.add(l);
    }

    private static void notifyListeners() {
        for (int i = 0; i < LISTENERS.size(); i++) {
            try {
                LISTENERS.get(i).onSpUiData();
            } catch (Exception ignored) {
            }
        }
    }

    // Returns true when the message was an SPUI packet (and is consumed).
    public static boolean parse(String msg) {
        if (msg == null || !msg.startsWith("SPUI|")) return false;
        try {
            if (msg.startsWith("SPUI|loc=")) {
                String[] f = msg.substring(9).split(";");
                if (f.length >= 7) {
                    Loc loc = new Loc();
                    loc.id = Integer.parseInt(f[0].trim());
                    loc.name = f[1];
                    loc.cat = f[2];
                    loc.desc = f[3];
                    loc.x = Float.parseFloat(f[4].trim());
                    loc.y = Float.parseFloat(f[5].trim());
                    loc.icon = f[6];
                    boolean replaced = false;
                    for (int i = 0; i < LOCATIONS.size(); i++) {
                        if (LOCATIONS.get(i).id == loc.id) {
                            LOCATIONS.set(i, loc);
                            replaced = true;
                            break;
                        }
                    }
                    if (!replaced) LOCATIONS.add(loc);
                    mapReady = true;
                    notifyListeners();
                }
                return true;
            }
            if (msg.startsWith("SPUI|mapcfg=")) {
                String[] f = msg.substring(13).split(";");
                if (f.length >= 4) {
                    mapMinX = Float.parseFloat(f[0].trim());
                    mapMaxX = Float.parseFloat(f[1].trim());
                    mapMinY = Float.parseFloat(f[2].trim());
                    mapMaxY = Float.parseFloat(f[3].trim());
                    mapReady = true;
                    notifyListeners();
                }
                return true;
            }
            String[] parts = msg.substring(5).split("\\|");
            for (int n = 0; n < parts.length; n++) {
                String p = parts[n];
                int eq = p.indexOf('=');
                if (eq <= 0) continue;
                String k = p.substring(0, eq);
                int v;
                try {
                    v = Integer.parseInt(p.substring(eq + 1).trim());
                } catch (Exception bad) {
                    continue;
                }
                if (k.equals("sc")) sc = v;
                else if (k.equals("money")) money = v;
                else if (k.equals("bank")) bank = v;
                else if (k.equals("level")) level = v;
                else if (k.equals("exp")) exp = v;
                else if (k.equals("frac")) frac = v;
                else if (k.equals("rank")) rank = v;
                else if (k.equals("job")) job = v;
                else if (k.equals("phone")) phone = v;
            }
            if (msg.contains("money=")) hasData = true;
            notifyListeners();
        } catch (Exception ignored) {
        }
        return true;
    }
}
