package com.nightdim;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

/** The "Night Dim" button in the pull-down top bar (Quick Settings). */
public class DimTileService extends TileService {

    @Override public void onStartListening() { updateTile(); }

    @Override public void onClick() {
        if (!Dimmer.canDraw(this)) {
            openApp();   // need the "display over other apps" permission first
            return;
        }
        Dimmer.toggle(this);
        updateTile();
    }

    private void updateTile() {
        Tile t = getQsTile();
        if (t == null) return;
        boolean on = Dimmer.isOn();
        t.setState(on ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            t.setSubtitle(on ? Dimmer.getPercent(this) + "%" : "Off");
        }
        t.updateTile();
    }

    @SuppressWarnings("deprecation")
    private void openApp() {
        Intent i = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= 34) {
            startActivityAndCollapse(PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE));
        } else {
            startActivityAndCollapse(i);
        }
    }
}
