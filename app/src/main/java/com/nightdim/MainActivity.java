package com.nightdim;

import android.Manifest;
import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

/** Settings screen: permission, darkness slider, on/off, add-tile button. */
public class MainActivity extends Activity {
    private TextView status, levelLabel;
    private Button permissionBtn, toggleBtn;
    private SeekBar slider;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        int pad = dp(20);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(pad, pad * 2, pad, pad);

        TextView title = new TextView(this);
        title.setText("Night Dim");
        title.setTextSize(28);
        col.addView(title);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, dp(8), 0, dp(16));
        col.addView(status);

        permissionBtn = new Button(this);
        permissionBtn.setText("Allow \"Display over other apps\"");
        permissionBtn.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))));
        col.addView(permissionBtn);

        levelLabel = new TextView(this);
        levelLabel.setPadding(0, dp(16), 0, 0);
        col.addView(levelLabel);

        slider = new SeekBar(this);
        slider.setMax(Dimmer.MAX_PERCENT - Dimmer.MIN_PERCENT);
        slider.setProgress(Dimmer.getPercent(this) - Dimmer.MIN_PERCENT);
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean user) {
                Dimmer.setPercent(MainActivity.this, p + Dimmer.MIN_PERCENT);
                refresh();
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { Dimmer.refreshTile(MainActivity.this); }
        });
        col.addView(slider);

        toggleBtn = new Button(this);
        toggleBtn.setOnClickListener(v -> {
            if (!Dimmer.isOn() && !Dimmer.canDraw(this)) {
                Toast.makeText(this, "Allow the permission first", Toast.LENGTH_SHORT).show();
                return;
            }
            Dimmer.toggle(this);
            refresh();
        });
        col.addView(toggleBtn);

        if (Build.VERSION.SDK_INT >= 33) {
            Button addTile = new Button(this);
            addTile.setText("Add button to the top bar");
            addTile.setOnClickListener(v -> getSystemService(StatusBarManager.class).requestAddTileService(
                    new ComponentName(this, DimTileService.class), "Night Dim",
                    Icon.createWithResource(this, R.drawable.ic_moon), getMainExecutor(),
                    result -> { }));
            col.addView(addTile);
        }

        TextView help = new TextView(this);
        help.setPadding(0, dp(24), 0, 0);
        help.setText("How to use:\n"
                + "1. Allow \"Display over other apps\".\n"
                + "2. Add the Night Dim button: tap the button above, or swipe down from the top, "
                + "tap the pencil/edit icon and drag \"Night Dim\" into your tiles.\n"
                + "3. At night, swipe down and tap Night Dim to switch it on or off. "
                + "Long-press the tile to come back here and change how dark it is.\n\n"
                + "Tip: also turn your normal brightness all the way down — Night Dim goes darker than that.\n"
                + "Darkness stops at 80% because Android blocks taps through anything darker.");
        col.addView(help);

        ScrollView sv = new ScrollView(this);
        sv.addView(col);
        setContentView(sv);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 0);
        }
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
    }

    private void refresh() {
        boolean allowed = Dimmer.canDraw(this);
        permissionBtn.setVisibility(allowed ? android.view.View.GONE : android.view.View.VISIBLE);
        status.setText(!allowed ? "Needs permission to draw over the screen."
                : Dimmer.isOn() ? "Dimming is ON" : "Dimming is off");
        levelLabel.setText("Darkness: " + Dimmer.getPercent(this) + "%");
        toggleBtn.setText(Dimmer.isOn() ? "Turn off" : "Turn on");
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }
}
