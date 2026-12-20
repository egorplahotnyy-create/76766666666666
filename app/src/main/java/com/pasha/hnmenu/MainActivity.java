package com.pasha.hnmenu;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    boolean launched;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        TextView t = new TextView(this);
        t.setText("Хряк"); t.setTextSize(64); t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(Color.parseColor("#7FDBFF")); t.setShadowLayer(30, 0, 0, Color.parseColor("#7FDBFF"));
        t.setGravity(Gravity.CENTER); t.setBackgroundColor(Color.parseColor("#06101F"));
        setContentView(t);
        t.setAlpha(0); t.animate().alpha(1).setDuration(500).start();
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    }

    @Override protected void onResume() {
        super.onResume();
        if (launched) return;
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Разреши отображение поверх других приложений", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            return;
        }
        launched = true;
        new Handler(Looper.getMainLooper()).postDelayed(this::go, 1500);
    }

    void go() {
        Intent svc = new Intent(this, OverlayService.class).putExtra("open", true);
        startForegroundService(svc);
        Intent game = findGame();
        if (game != null) { game.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(game); }
        else Toast.makeText(this, "Hello Neighbor не найдена — установи игру", Toast.LENGTH_LONG).show();
        finish();
    }

    /** Ищет установленную игру по названию, имя пакета знать не нужно */
    Intent findGame() {
        PackageManager pm = getPackageManager();
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        for (ResolveInfo ri : pm.queryIntentActivities(q, 0)) {
            String label = String.valueOf(ri.loadLabel(pm)).toLowerCase();
            if (label.contains("hello neighbor") || label.contains("hello neighbour") || label.contains("привет, сосед") || label.contains("привет сосед"))
                return pm.getLaunchIntentForPackage(ri.activityInfo.packageName);
        }
        return null;
    }
}
