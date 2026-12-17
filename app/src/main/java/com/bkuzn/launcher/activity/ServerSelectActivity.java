package com.bkuzn.launcher.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bkuzn.Settings;
import com.bkuzn.game.ui.Damp;
import com.bkuzn.launcher.config.LauncherConfig;
import com.shadow.play.R;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

/** HOME -> SERVER SELECTION. Shows every configured server with its real SA-MP query status. */
public class ServerSelectActivity extends AppCompatActivity {
    private LinearLayout list;
    private TextView connStatus;
    private int pending;
    private int reachable;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        hideSystemUI();
        setContentView(R.layout.activity_server_select);
        list = (LinearLayout) findViewById(R.id.server_list);
        connStatus = (TextView) findViewById(R.id.conn_status);
        View back = findViewById(R.id.back_btn);
        if (back != null) back.setOnClickListener(v -> finish());
        findViewById(R.id.refresh_btn).setOnClickListener(v -> populate());
        populate();
    }

    private void populate() {
        LauncherConfig config = LauncherConfig.get();
        if (config.servers.isEmpty()) {
            config.servers.add(new LauncherConfig.ServerEntry("Brevo Mobile RP", "188.127.241.74", 2924, false, 0, 100));
        }
        list.removeAllViews();
        pending = config.servers.size();
        reachable = 0;
        connStatus.setText("Checking servers...");
        int n = 0;
        for (final LauncherConfig.ServerEntry server : config.servers) {
            n++;
            final View card = LayoutInflater.from(this).inflate(R.layout.item_server_card, list, false);
            ((TextView) card.findViewById(R.id.srv_number)).setText("SERVER " + n);
            ((TextView) card.findViewById(R.id.srv_lang)).setText(server.language == null ? "EN" : server.language.toUpperCase());
            ((TextView) card.findViewById(R.id.srv_name)).setText(server.name);
            ((TextView) card.findViewById(R.id.srv_addr)).setText(server.ip + ":" + server.port);
            Button select = (Button) card.findViewById(R.id.srv_select);
            select.setOnClickListener(v -> choose(server));
            card.setOnClickListener(v -> choose(server));
            list.addView(card);
            query(server, card);
        }
    }

    private void choose(LauncherConfig.ServerEntry server) {
        Damp.setIP(server.ip);
        Damp.setPort(server.port);
        Damp.setX2(server.x2);
        Settings.PR_NAME = server.name;
        SharedPreferences.Editor e = getSharedPreferences("shadowplay_ui", MODE_PRIVATE).edit();
        e.putBoolean("server_connected", true).putString("selected_server_name", server.name).apply();
        startActivity(new Intent(getApplicationContext(), CharacterSelectActivity.class));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    /** Real online count through the SA-MP UDP query ('SAMP' + ip + port + 'i'). */
    private void query(final LauncherConfig.ServerEntry server, final View card) {
        new Thread(() -> {
            DatagramSocket sock = null;
            int players = -1, max = -1;
            try {
                byte[] ip = InetAddress.getByName(server.ip).getAddress();
                java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
                bos.write(new byte[]{'S', 'A', 'M', 'P'});
                bos.write(ip);
                bos.write(server.port & 0xFF);
                bos.write((server.port >> 8) & 0xFF);
                bos.write('i');
                byte[] packet = bos.toByteArray();
                sock = new DatagramSocket();
                sock.setSoTimeout(2500);
                sock.send(new DatagramPacket(packet, packet.length, InetAddress.getByName(server.ip), server.port));
                byte[] buf = new byte[512];
                DatagramPacket resp = new DatagramPacket(buf, buf.length);
                sock.receive(resp);
                if (resp.getLength() > 15) {
                    players = (buf[12] & 0xFF) | ((buf[13] & 0xFF) << 8);
                    max = (buf[14] & 0xFF) | ((buf[15] & 0xFF) << 8);
                }
            } catch (Exception ignored) {
            } finally {
                if (sock != null) sock.close();
            }
            final int p = players, m = max;
            runOnUiThread(() -> {
                boolean ok = p >= 0;
                card.findViewById(R.id.srv_dot).setBackgroundResource(ok ? R.drawable.sp2_dot_on : R.drawable.sp2_dot_off);
                ((TextView) card.findViewById(R.id.srv_state)).setText(ok ? "ONLINE" : "OFFLINE");
                ((TextView) card.findViewById(R.id.srv_players)).setText(ok ? p + " / " + m : "-- / --");
                if (ok) { server.online = p; server.maxOnline = m; reachable++; }
                if (--pending == 0) connStatus.setText(reachable + " of " + list.getChildCount() + " servers online");
            });
        }).start();
    }

    private void hideSystemUI() { getWindow().getDecorView().setSystemUiVisibility(5894); }
    @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hideSystemUI(); }
}
