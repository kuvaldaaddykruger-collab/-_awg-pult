package com.kuvalda.awgpult;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.widget.Toast;

public final class Toggler {
    public static final String AWG_PKG = "org.amnezia.awg";
    public static final String AWG_RECEIVER = "org.amnezia.awg.model.TunnelManager$IntentReceiver";
    public static final String AWG_PERMISSION = "org.amnezia.awg.permission.CONTROL_TUNNELS";
    public static final String PREFS_NAME = "awg_pult_prefs";
    public static final String KEY_TUNNEL = "tunnel_name";

    private Toggler() {}

    public static String getTunnelName(Context ctx) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_TUNNEL, "").trim();
    }

    public static void saveTunnelName(Context ctx, String name) {
        SharedPreferences prefs = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_TUNNEL, name == null ? "" : name.trim()).apply();
    }

    public static boolean hasControlPermission(Context ctx) {
        return ctx.checkSelfPermission(AWG_PERMISSION) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean isAwgInstalled(Context ctx) {
        try {
            ctx.getPackageManager().getPackageInfo(AWG_PKG, 0);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean send(Context ctx, boolean turnOn, boolean showToast) {
        String tunnelName = getTunnelName(ctx);
        if (tunnelName.isEmpty()) {
            if (showToast) {
                Toast.makeText(ctx, "Сначала сохраните имя туннеля в AWG Пульт!", Toast.LENGTH_LONG).show();
            }
            return false;
        }

        Intent intent = new Intent(turnOn
                ? "org.amnezia.awg.action.SET_TUNNEL_UP"
                : "org.amnezia.awg.action.SET_TUNNEL_DOWN");
        intent.setClassName(AWG_PKG, AWG_RECEIVER);
        intent.putExtra("tunnel", tunnelName);
        intent.addFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES | Intent.FLAG_RECEIVER_FOREGROUND);
        ctx.sendBroadcast(intent);

        if (showToast) {
            Toast.makeText(ctx,
                    (turnOn ? "ВКЛ туннель: " : "ВЫКЛ туннель: ") + tunnelName,
                    Toast.LENGTH_SHORT).show();
        }
        return true;
    }
}
