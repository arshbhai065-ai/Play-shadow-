package com.bkuzn.game.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

// Native Phone / Contacts / Messages app (iPad-style tablet look).
// Server -> launcher:  [SPUI]PH|mode|myNumber|credit|inCall   [SPUI]PC|id|name|number
//   [SPUI]PL|number|dir(1 out,2 in)|ts   [SPUI]PS|number|dir|ts|text   [SPUI]PE
//   [SPUI]PT|number   [SPUI]PX|dir|ts|text   [SPUI]PTE
// Launcher -> server: /spph open|thread|addc|delc, /call N, /h, /sms N text
public class PhoneGui {
    private static final class Contact {
        int id, number;
        String name;
    }

    private static final class Call {
        int number, dir;
        long ts;
    }

    private static final class Conv {
        int number, dir;
        long ts;
        String text;
    }

    private static final class Msg {
        int dir;
        long ts;
        String text;
    }

    private final Context ctx;
    private final View hudRoot;
    private final UiGui.Actions actions;
    private final FrameLayout root;
    private final Handler ui = new Handler(Looper.getMainLooper());

    private final List<Contact> contacts = new ArrayList<Contact>();
    private final List<Call> calls = new ArrayList<Call>();
    private final List<Conv> convs = new ArrayList<Conv>();
    private final List<Msg> thread = new ArrayList<Msg>();
    private int myNumber, credit, threadNum = -1;
    private boolean open = false;
    private String tab = "recents";
    private String dial = "";
    private String search = "";
    private LinearLayout body;
    private FrameLayout overlay;
    private TextView dialView;
    private ScrollView threadScroll;

    private static final int BG1 = 0xFF0B1730, BG2 = 0xFF132A52, GLASS = 0x33FFFFFF, STROKE = 0x44FFFFFF,
            BLUE = 0xFF0A84FF, GREEN = 0xFF30D158, RED = 0xFFFF453A, SUB = 0xFFB4C0D8;

    public PhoneGui(View hudRoot, UiGui.Actions actions) {
        this.ctx = hudRoot.getContext();
        this.hudRoot = hudRoot;
        this.actions = actions;
        root = new FrameLayout(ctx);
        root.setVisibility(View.GONE);
        root.setClickable(true);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{BG1, BG2, 0xFF0A1226}));
        ViewGroup host = (hudRoot.getParent() instanceof ViewGroup) ? (ViewGroup) hudRoot.getParent() : (ViewGroup) hudRoot;
        host.addView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        root.setElevation(dp(55));
    }

    public boolean isOpen() {
        return open;
    }

    private int dp(float v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density + 0.5f);
    }

    private static int num(String s, int d) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return d;
        }
    }

    private static long lnum(String s) {
        try {
            return Long.parseLong(s.trim());
        } catch (Exception e) {
            return 0L;
        }
    }

    private GradientDrawable box(int fill, float r, int stroke, float sw) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(r));
        if (sw > 0f) g.setStroke(Math.max(1, dp(sw)), stroke);
        return g;
    }

    private TextView tv(String s, float sp, int color, boolean bold) {
        TextView t = new TextView(ctx);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setIncludeFontPadding(false);
        t.setTypeface(Typeface.DEFAULT, bold ? Typeface.BOLD : Typeface.NORMAL);
        return t;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private LinearLayout.LayoutParams lpw(float w, int hDp) {
        return new LinearLayout.LayoutParams(0, dp(hDp), w);
    }

    private void click(View v, final Runnable r) {
        v.setClickable(true);
        v.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View x) {
                r.run();
            }
        });
    }

    private TextView pill(String s, int fill, int color, final Runnable r) {
        TextView t = tv(s, 14f, color, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(box(fill, 14, STROKE, 1));
        click(t, r);
        return t;
    }

    private String contactName(int number) {
        for (Contact c : contacts) if (c.number == number) return c.name;
        return String.valueOf(number);
    }

    private String when(long ts) {
        if (ts <= 0) return "";
        Date d = new Date(ts * 1000L);
        long now = System.currentTimeMillis();
        boolean today = now - ts * 1000L < 20L * 3600L * 1000L;
        return new SimpleDateFormat(today ? "HH:mm" : "MMM d", Locale.US).format(d);
    }

    // ------------------------------------------------------------ protocol
    public void handle(final String[] f) {
        root.post(new Runnable() {
            @Override
            public void run() {
                parse(f);
            }
        });
    }

    private void parse(String[] f) {
        String k = f[0];
        if (k.equals("PH")) {
            if (f.length < 5) return;
            contacts.clear();
            calls.clear();
            convs.clear();
            String m = f[1];
            myNumber = num(f[2], 0);
            credit = num(f[3], 0);
            tab = m.equals("msgs") ? "msgs" : m.equals("contacts") ? "contacts" : "recents";
            threadNum = -1;
            if (!open) {
                open = true;
                dial = "";
                search = "";
                hudRoot.setVisibility(View.GONE);
                root.setVisibility(View.VISIBLE);
                root.bringToFront();
            }
        } else if (k.equals("PC")) {
            if (f.length < 4) return;
            Contact c = new Contact();
            c.id = num(f[1], 0);
            c.name = f[2];
            c.number = num(f[3], 0);
            contacts.add(c);
        } else if (k.equals("PL")) {
            if (f.length < 4) return;
            Call c = new Call();
            c.number = num(f[1], 0);
            c.dir = num(f[2], 1);
            c.ts = lnum(f[3]);
            calls.add(c);
        } else if (k.equals("PS")) {
            if (f.length < 4) return;
            Conv c = new Conv();
            c.number = num(f[1], 0);
            c.dir = num(f[2], 1);
            c.ts = lnum(f[3]);
            c.text = f.length > 4 ? f[4] : "";
            convs.add(c);
        } else if (k.equals("PE")) {
            render();
        } else if (k.equals("PT")) {
            thread.clear();
            threadNum = f.length > 1 ? num(f[1], -1) : -1;
        } else if (k.equals("PX")) {
            if (f.length < 3) return;
            Msg m = new Msg();
            m.dir = num(f[1], 1);
            m.ts = lnum(f[2]);
            m.text = f.length > 3 ? f[3] : "";
            thread.add(m);
        } else if (k.equals("PTE")) {
            tab = "msgs";
            if (!open) {
                open = true;
                hudRoot.setVisibility(View.GONE);
                root.setVisibility(View.VISIBLE);
                root.bringToFront();
            }
            render();
        }
    }

    public void close(boolean notifyServer) {
        open = false;
        hideOverlay();
        root.setVisibility(View.GONE);
        hudRoot.setVisibility(View.VISIBLE);
        hideIme();
        if (notifyServer) actions.send("/spclose");
    }

    private void hideIme() {
        try {
            InputMethodManager imm = (InputMethodManager) ctx.getSystemService(Context.INPUT_METHOD_SERVICE);
            imm.hideSoftInputFromWindow(root.getWindowToken(), 0);
        } catch (Throwable ignored) {
        }
    }

    // ------------------------------------------------------------ rendering
    private void render() {
        root.removeAllViews();
        overlay = null;
        LinearLayout page = new LinearLayout(ctx);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(12), dp(22), dp(10));
        root.addView(page, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // header
        FrameLayout head = new FrameLayout(ctx);
        TextView back = tv("‹  Tablet", 15f, BLUE, true);
        back.setGravity(Gravity.CENTER_VERTICAL);
        click(back, new Runnable() {
            @Override
            public void run() {
                close(true);
                actions.openTablet();
            }
        });
        head.addView(back, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.START | Gravity.CENTER_VERTICAL));
        String title = tab.equals("contacts") ? "Contacts" : tab.equals("msgs") ? (threadNum > 0 ? contactName(threadNum) : "Messages") : tab.equals("keypad") ? "Keypad" : "Recents";
        TextView tt = tv(title, 18f, Color.WHITE, true);
        head.addView(tt, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER));
        TextView info = tv("☎ " + (myNumber > 0 ? myNumber : "-") + "   $" + credit + "  ", 12f, SUB, false);
        head.addView(info, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.END | Gravity.CENTER_VERTICAL));
        page.addView(head, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(40)));

        body = new LinearLayout(ctx);
        body.setOrientation(LinearLayout.VERTICAL);
        page.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (tab.equals("contacts")) renderContacts();
        else if (tab.equals("keypad")) renderKeypad();
        else if (tab.equals("msgs")) {
            if (threadNum > 0) renderThread();
            else renderConvs();
        } else renderRecents();

        // bottom tab bar
        LinearLayout bar = new LinearLayout(ctx);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setBackground(box(0x40000000, 22, STROKE, 1));
        bar.setGravity(Gravity.CENTER);
        String[][] tabs = {{"recents", "🕘", "Recents"}, {"contacts", "👤", "Contacts"}, {"keypad", "⌨", "Keypad"}, {"msgs", "💬", "Messages"}};
        for (final String[] t : tabs) {
            LinearLayout c = new LinearLayout(ctx);
            c.setOrientation(LinearLayout.VERTICAL);
            c.setGravity(Gravity.CENTER);
            boolean on = tab.equals(t[0]);
            c.addView(tv(t[1], 18f, on ? BLUE : SUB, false));
            TextView l = tv(t[2], 11f, on ? BLUE : SUB, on);
            c.addView(l, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            click(c, new Runnable() {
                @Override
                public void run() {
                    tab = t[0];
                    threadNum = -1;
                    hideIme();
                    render();
                }
            });
            bar.addView(c, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        }
        LinearLayout.LayoutParams bp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        bp.topMargin = dp(8);
        page.addView(bar, bp);
    }

    private LinearLayout rowBase(String icon, int iconColor, String title, int titleColor, String sub, String right) {
        LinearLayout r = new LinearLayout(ctx);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(dp(12), 0, dp(12), 0);
        r.setBackground(box(GLASS, 14, 0x22FFFFFF, 1));
        TextView av = tv(icon, 16f, Color.WHITE, true);
        av.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(iconColor);
        av.setBackground(g);
        r.addView(av, lp(dp(36), dp(36)));
        LinearLayout mid = new LinearLayout(ctx);
        mid.setOrientation(LinearLayout.VERTICAL);
        mid.addView(tv(title, 15f, titleColor, true));
        if (sub != null && sub.length() > 0) {
            TextView s = tv(sub, 12f, SUB, false);
            s.setSingleLine(true);
            s.setEllipsize(android.text.TextUtils.TruncateAt.END);
            mid.addView(s, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        mp.leftMargin = dp(12);
        r.addView(mid, mp);
        if (right != null) r.addView(tv(right, 12f, SUB, false));
        return r;
    }

    private LinearLayout scrollList() {
        ScrollView sv = new ScrollView(ctx);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        sv.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return list;
    }

    private LinearLayout.LayoutParams rowLp() {
        LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        p.topMargin = dp(6);
        return p;
    }

    private void renderRecents() {
        LinearLayout list = scrollList();
        if (calls.isEmpty()) {
            TextView e = tv("No recent calls", 14f, SUB, false);
            e.setGravity(Gravity.CENTER);
            list.addView(e, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(80)));
        }
        for (final Call c : calls) {
            String nm = contactName(c.number);
            LinearLayout r = rowBase(c.dir == 1 ? "↗" : "↙", c.dir == 1 ? BLUE : GREEN, nm, Color.WHITE,
                    c.dir == 1 ? "Outgoing" : "Incoming", when(c.ts));
            click(r, new Runnable() {
                @Override
                public void run() {
                    numberSheet(c.number);
                }
            });
            list.addView(r, rowLp());
        }
    }

    private void renderContacts() {
        LinearLayout top = new LinearLayout(ctx);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        final EditText s = field("Search", false, 20);
        s.setText(search);
        s.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence a, int b, int c, int d) {
            }

            @Override
            public void onTextChanged(CharSequence a, int b, int c, int d) {
            }

            @Override
            public void afterTextChanged(android.text.Editable e) {
                search = e.toString().trim().toLowerCase(Locale.US);
                fillContacts();
            }
        });
        top.addView(s, new LinearLayout.LayoutParams(0, dp(38), 1f));
        TextView add = pill("＋ Add contact", BLUE, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                addContactDialog("");
            }
        });
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(dp(130), dp(38));
        ap.leftMargin = dp(8);
        top.addView(add, ap);
        LinearLayout.LayoutParams tp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        tp.topMargin = dp(4);
        body.addView(top, tp);
        contactsList = scrollList();
        fillContacts();
    }

    private LinearLayout contactsList;

    private void fillContacts() {
        if (contactsList == null) return;
        contactsList.removeAllViews();
        int n = 0;
        for (final Contact c : contacts) {
            if (search.length() > 0 && !c.name.toLowerCase(Locale.US).contains(search) && !String.valueOf(c.number).contains(search)) continue;
            n++;
            LinearLayout r = rowBase(c.name.length() > 0 ? c.name.substring(0, 1).toUpperCase(Locale.US) : "?", 0xFF5E6AD2, c.name, Color.WHITE, String.valueOf(c.number), null);
            click(r, new Runnable() {
                @Override
                public void run() {
                    contactSheet(c);
                }
            });
            contactsList.addView(r, rowLp());
        }
        if (n == 0) {
            TextView e = tv("No contacts", 14f, SUB, false);
            e.setGravity(Gravity.CENTER);
            contactsList.addView(e, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(80)));
        }
    }

    private void renderKeypad() {
        LinearLayout wrap = new LinearLayout(ctx);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setGravity(Gravity.CENTER_HORIZONTAL);
        dialView = tv(dial.length() == 0 ? "Enter number…" : dial, 26f, dial.length() == 0 ? SUB : Color.WHITE, true);
        dialView.setGravity(Gravity.CENTER);
        wrap.addView(dialView, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "C", "0", "⌫"};
        LinearLayout grid = new LinearLayout(ctx);
        grid.setOrientation(LinearLayout.VERTICAL);
        for (int r = 0; r < 4; r++) {
            LinearLayout row = new LinearLayout(ctx);
            row.setGravity(Gravity.CENTER);
            for (int c = 0; c < 3; c++) {
                final String k = keys[r * 3 + c];
                TextView b = tv(k, 22f, Color.WHITE, true);
                b.setGravity(Gravity.CENTER);
                GradientDrawable g = new GradientDrawable();
                g.setShape(GradientDrawable.OVAL);
                g.setColor(0x33FFFFFF);
                b.setBackground(g);
                click(b, new Runnable() {
                    @Override
                    public void run() {
                        if (k.equals("C")) dial = "";
                        else if (k.equals("⌫")) {
                            if (dial.length() > 0) dial = dial.substring(0, dial.length() - 1);
                        } else if (dial.length() < 8) dial += k;
                        dialView.setText(dial.length() == 0 ? "Enter number…" : dial);
                        dialView.setTextColor(dial.length() == 0 ? SUB : Color.WHITE);
                    }
                });
                LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(58), dp(58));
                bp.setMargins(dp(12), dp(4), dp(12), dp(4));
                row.addView(b, bp);
            }
            grid.addView(row, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        wrap.addView(grid);
        LinearLayout acts = new LinearLayout(ctx);
        acts.setGravity(Gravity.CENTER);
        acts.addView(pill("📞  Call", GREEN, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                if (dial.length() > 0) startCall(num(dial, 0));
            }
        }), new LinearLayout.LayoutParams(dp(130), dp(42)));
        TextView m = pill("💬  Message", BLUE, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                if (dial.length() > 0) openThread(num(dial, 0));
            }
        });
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(dp(130), dp(42));
        mp.leftMargin = dp(10);
        acts.addView(m, mp);
        LinearLayout.LayoutParams alp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        alp.topMargin = dp(6);
        wrap.addView(acts, alp);
        body.addView(wrap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
    }

    private void renderConvs() {
        LinearLayout top = new LinearLayout(ctx);
        top.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        top.addView(pill("✎ Write", BLUE, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                newMessageDialog();
            }
        }), new LinearLayout.LayoutParams(dp(100), dp(34)));
        LinearLayout.LayoutParams tp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        body.addView(top, tp);
        LinearLayout list = scrollList();
        if (convs.isEmpty()) {
            TextView e = tv("Select a conversation partner", 14f, SUB, false);
            e.setGravity(Gravity.CENTER);
            list.addView(e, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(80)));
        }
        for (final Conv c : convs) {
            String nm = contactName(c.number);
            LinearLayout r = rowBase(nm.substring(0, 1).toUpperCase(Locale.US), 0xFF34C759, nm, Color.WHITE,
                    (c.dir == 1 ? "You: " : "") + c.text, when(c.ts));
            click(r, new Runnable() {
                @Override
                public void run() {
                    openThread(c.number);
                }
            });
            list.addView(r, rowLp());
        }
    }

    private void renderThread() {
        LinearLayout head = new LinearLayout(ctx);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(pill("‹ Messages", 0x33FFFFFF, BLUE, new Runnable() {
            @Override
            public void run() {
                threadNum = -1;
                hideIme();
                actions.send("/spph open msgs");
            }
        }), new LinearLayout.LayoutParams(dp(110), dp(34)));
        TextView nm = tv("   " + threadNum, 13f, SUB, false);
        head.addView(nm);
        LinearLayout.LayoutParams hp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        body.addView(head, hp);
        threadScroll = new ScrollView(ctx);
        threadScroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(ctx);
        list.setOrientation(LinearLayout.VERTICAL);
        threadScroll.addView(list, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        body.addView(threadScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        for (Msg m : thread) {
            TextView b = tv(m.text, 14f, Color.WHITE, false);
            b.setPadding(dp(12), dp(8), dp(12), dp(8));
            b.setMaxWidth(dp(360));
            b.setBackground(box(m.dir == 1 ? BLUE : 0x55FFFFFF, 16, 0, 0));
            LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.topMargin = dp(5);
            p.gravity = m.dir == 1 ? Gravity.END : Gravity.START;
            list.addView(b, p);
        }
        threadScroll.post(new Runnable() {
            @Override
            public void run() {
                threadScroll.fullScroll(View.FOCUS_DOWN);
            }
        });
        LinearLayout in = new LinearLayout(ctx);
        in.setGravity(Gravity.CENTER_VERTICAL);
        final EditText e = field("Enter message", false, 100);
        in.addView(e, new LinearLayout.LayoutParams(0, dp(40), 1f));
        final int to = threadNum;
        TextView send = pill("Send", BLUE, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                String t = e.getText().toString().trim();
                if (t.length() == 0) return;
                sendSms(to, t);
                e.setText("");
            }
        });
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(dp(80), dp(40));
        sp.leftMargin = dp(8);
        in.addView(send, sp);
        LinearLayout.LayoutParams ip = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        ip.topMargin = dp(6);
        body.addView(in, ip);
    }

    // ------------------------------------------------------------ actions
    private void openThread(int number) {
        if (number < 1) return;
        threadNum = number;
        tab = "msgs";
        actions.send("/spph thread " + number);
    }

    private void sendSms(int number, String text) {
        actions.send("/sms " + number + " " + text);
        final int n = number;
        ui.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (open) actions.send("/spph thread " + n);
            }
        }, 800);
    }

    private void startCall(int number) {
        if (number < 1) return;
        actions.send("/call " + number);
        showCalling(number);
    }

    private void showCalling(int number) {
        FrameLayout o = newOverlay();
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setGravity(Gravity.CENTER_HORIZONTAL);
        c.setPadding(dp(24), dp(22), dp(24), dp(22));
        c.setBackground(box(0xF0102040, 24, STROKE, 1));
        c.addView(tv(contactName(number), 22f, Color.WHITE, true));
        TextView st = tv("Connecting…", 14f, SUB, false);
        LinearLayout.LayoutParams sp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = dp(8);
        c.addView(st, sp);
        TextView h = pill("📵  Hang up", RED, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                actions.send("/h");
                hideOverlay();
                actions.send("/spph open phone");
            }
        });
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(dp(160), dp(44));
        hp.topMargin = dp(18);
        c.addView(h, hp);
        TextView back = pill("Close", 0x33FFFFFF, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
            }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(dp(160), dp(38));
        bp.topMargin = dp(8);
        c.addView(back, bp);
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(300), ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        o.addView(c, p);
    }

    private void numberSheet(final int number) {
        FrameLayout o = newOverlay();
        LinearLayout c = sheet(contactName(number) + (contactName(number).equals(String.valueOf(number)) ? "" : "  ·  " + number));
        c.addView(sheetBtn("📞  Call", GREEN, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
                startCall(number);
            }
        }));
        c.addView(sheetBtn("💬  Message", BLUE, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
                openThread(number);
            }
        }));
        boolean known = false;
        for (Contact k : contacts) if (k.number == number) known = true;
        if (!known) {
            c.addView(sheetBtn("＋  Add to contacts", 0xFF5E6AD2, new Runnable() {
                @Override
                public void run() {
                    hideOverlay();
                    addContactDialog(String.valueOf(number));
                }
            }));
        }
        c.addView(sheetBtn("Cancel", 0x33FFFFFF, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
            }
        }));
        o.addView(c, sheetLp());
    }

    private void contactSheet(final Contact ct) {
        FrameLayout o = newOverlay();
        LinearLayout c = sheet(ct.name + "  ·  " + ct.number);
        c.addView(sheetBtn("📞  Call", GREEN, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
                startCall(ct.number);
            }
        }));
        c.addView(sheetBtn("💬  Message", BLUE, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
                openThread(ct.number);
            }
        }));
        c.addView(sheetBtn("🗑  Delete contact", RED, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
                actions.send("/spph delc " + ct.id);
            }
        }));
        c.addView(sheetBtn("Cancel", 0x33FFFFFF, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
            }
        }));
        o.addView(c, sheetLp());
    }

    private void addContactDialog(String presetNumber) {
        FrameLayout o = newOverlay();
        LinearLayout c = sheet("Add contact");
        final EditText nm = field("Name", false, 20);
        final EditText no = field("Number", true, 8);
        no.setText(presetNumber);
        LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        p.topMargin = dp(8);
        c.addView(nm, p);
        c.addView(no, p);
        LinearLayout r = new LinearLayout(ctx);
        r.addView(pill("Cancel", 0x33FFFFFF, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
            }
        }), lpw(1f, 40));
        TextView ok = pill("Save", BLUE, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                String n = nm.getText().toString().trim().replace(' ', '_').replace('|', '_');
                String x = no.getText().toString().trim();
                if (n.length() == 0 || x.length() == 0) return;
                hideOverlay();
                hideIme();
                actions.send("/spph addc " + x + " " + n);
            }
        });
        LinearLayout.LayoutParams okp = lpw(1f, 40);
        okp.leftMargin = dp(8);
        r.addView(ok, okp);
        LinearLayout.LayoutParams rp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        rp.topMargin = dp(10);
        c.addView(r, rp);
        o.addView(c, sheetLp());
        nm.requestFocus();
    }

    private void newMessageDialog() {
        FrameLayout o = newOverlay();
        LinearLayout c = sheet("New message");
        c.addView(tv("Recipient from contacts", 12f, SUB, false));
        final int[] pick = {0};
        final TextView sel = tv("Not selected", 14f, Color.WHITE, true);
        sel.setPadding(dp(12), 0, dp(12), 0);
        sel.setGravity(Gravity.CENTER_VERTICAL);
        sel.setBackground(box(0x33000000, 12, STROKE, 1));
        LinearLayout.LayoutParams sp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        sp.topMargin = dp(4);
        c.addView(sel, sp);
        final EditText no = field("Enter another number", true, 8);
        final EditText ms = field("Enter message", false, 100);
        if (!contacts.isEmpty()) {
            android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(ctx);
            hs.setHorizontalScrollBarEnabled(false);
            LinearLayout chips = new LinearLayout(ctx);
            for (final Contact k : contacts) {
                TextView ch = tv(k.name, 12f, Color.WHITE, true);
                ch.setPadding(dp(10), dp(6), dp(10), dp(6));
                ch.setBackground(box(0x335E6AD2, 12, STROKE, 1));
                click(ch, new Runnable() {
                    @Override
                    public void run() {
                        pick[0] = k.number;
                        sel.setText(k.name + "  ·  " + k.number);
                        no.setText("");
                    }
                });
                LinearLayout.LayoutParams cp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                cp.rightMargin = dp(6);
                chips.addView(ch, cp);
            }
            hs.addView(chips);
            LinearLayout.LayoutParams hp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hp.topMargin = dp(6);
            c.addView(hs, hp);
        }
        TextView or = tv("Or", 12f, SUB, false);
        LinearLayout.LayoutParams op = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        op.topMargin = dp(8);
        c.addView(or, op);
        LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        p.topMargin = dp(4);
        c.addView(no, p);
        c.addView(ms, p);
        LinearLayout r = new LinearLayout(ctx);
        r.addView(pill("Cancel", 0x33FFFFFF, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                hideOverlay();
            }
        }), lpw(1f, 40));
        TextView ok = pill("Send", BLUE, Color.WHITE, new Runnable() {
            @Override
            public void run() {
                int to = pick[0] > 0 ? pick[0] : num(no.getText().toString(), 0);
                String t = ms.getText().toString().trim();
                if (to < 1 || t.length() == 0) return;
                hideOverlay();
                hideIme();
                tab = "msgs";
                threadNum = to;
                sendSms(to, t);
            }
        });
        LinearLayout.LayoutParams okp = lpw(1f, 40);
        okp.leftMargin = dp(8);
        r.addView(ok, okp);
        LinearLayout.LayoutParams rp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        rp.topMargin = dp(10);
        c.addView(r, rp);
        o.addView(c, sheetLp());
    }

    // ------------------------------------------------------------ small widgets
    private EditText field(String hint, boolean numeric, int max) {
        EditText e = new EditText(ctx);
        e.setHint(hint);
        e.setHintTextColor(SUB);
        e.setTextColor(Color.WHITE);
        e.setTextSize(14f);
        e.setSingleLine(true);
        e.setPadding(dp(12), 0, dp(12), 0);
        e.setBackground(box(0x33000000, 12, STROKE, 1));
        e.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        return e;
    }

    private FrameLayout newOverlay() {
        hideOverlay();
        overlay = new FrameLayout(ctx);
        overlay.setBackgroundColor(0x99000000);
        overlay.setClickable(true);
        root.addView(overlay, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return overlay;
    }

    private void hideOverlay() {
        if (overlay != null) {
            root.removeView(overlay);
            overlay = null;
        }
    }

    private LinearLayout sheet(String title) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(18), dp(16), dp(18), dp(16));
        c.setBackground(box(0xF0102040, 22, STROKE, 1));
        c.addView(tv(title, 17f, Color.WHITE, true));
        return c;
    }

    private FrameLayout.LayoutParams sheetLp() {
        FrameLayout.LayoutParams p = new FrameLayout.LayoutParams(dp(330), ViewGroup.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.topMargin = dp(20);
        return p;
    }

    private View sheetBtn(String s, int fill, Runnable r) {
        TextView t = pill(s, fill, Color.WHITE, r);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        p.topMargin = dp(8);
        t.setLayoutParams(p);
        return t;
    }
}
