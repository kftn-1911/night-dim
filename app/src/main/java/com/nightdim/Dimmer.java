package com.nightdim;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.TileService;
import android.view.View;
import android.view.WindowManager;

/** Shows / hides a black see-through layer over the whole screen. */
final class Dimmer {
    /** Android 12+ stops passing touches through overlays darker than 80%, so we cap there. */
    static final int MAX_PERCENT = 80;
    static final int MIN_PERCENT = 10;

    private static View overlay;

    static boolean isOn() { return overlay != null; }

    static boolean canDraw(Context c) { return Settings.canDrawOverlays(c); }

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences("dim", Context.MODE_PRIVATE);
    }

    static int getPercent(Context c) { return prefs(c).getInt("percent", 60); }

    static void setPercent(Context c, int percent) {
        percent = Math.max(MIN_PERCENT, Math.min(MAX_PERCENT, percent));
        prefs(c).edit().putInt("percent", percent).apply();
        if (overlay != null) {
            WindowManager.LayoutParams lp = (WindowManager.LayoutParams) overlay.getLayoutParams();
            lp.alpha = percent / 100f;
            wm(c).updateViewLayout(overlay, lp);
        }
    }

    /** Turn dimming on: overlay first (so it is visible), then a foreground service keeps it alive. */
    static boolean turnOn(Context c) {
        if (!canDraw(c)) return false;
        showOverlay(c);
        try {
            c.startForegroundService(new Intent(c, DimService.class));
        } catch (Exception ignored) {
            // Overlay still works without the service; it just may be cleared if Android kills the app.
        }
        refreshTile(c);
        return true;
    }

    static void turnOff(Context c) {
        c.stopService(new Intent(c, DimService.class));
        hideOverlay(c);
        refreshTile(c);
    }

    static void toggle(Context c) {
        if (isOn()) turnOff(c); else turnOn(c);
    }

    static void showOverlay(Context c) {
        if (overlay != null) return;
        Context app = c.getApplicationContext();
        View v = new View(app);
        v.setBackgroundColor(Color.BLACK);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.alpha = getPercent(app) / 100f;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        wm(app).addView(v, lp);
        overlay = v;
    }

    static void hideOverlay(Context c) {
        if (overlay == null) return;
        try { wm(c).removeView(overlay); } catch (Exception ignored) { }
        overlay = null;
    }

    static void refreshTile(Context c) {
        TileService.requestListeningState(c, new ComponentName(c, DimTileService.class));
    }

    private static WindowManager wm(Context c) {
        return (WindowManager) c.getApplicationContext().getSystemService(Context.WINDOW_SERVICE);
    }
}
