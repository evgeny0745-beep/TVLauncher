package ru.tvlauncher.home;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(13, 18, 30), panel = Color.rgb(29, 38, 56), accent = Color.rgb(67, 117, 230);
    private LinearLayout root;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        buildUi();
    }
    private void buildUi() {
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.setBackgroundColor(bg);
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(42), dp(24), dp(42), dp(32)); scroll.addView(root); setContentView(scroll);
        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(text("TV", 30, Color.WHITE, true), new LinearLayout.LayoutParams(0, -2, 1));
        Button wifi = button("Wi-Fi", false); wifi.setOnClickListener(v -> openXiaomi("com.xiaomi.mitv.settings", ".wifi.MitvWifiActivity", Settings.ACTION_WIFI_SETTINGS)); top.addView(wifi);
        Button about = button("О телевизоре", false); about.setOnClickListener(v -> openXiaomi("com.xiaomi.mitv.settings", ".entry.AboutActivity", null));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-2, dp(48)); ap.leftMargin = dp(10); top.addView(about, ap); root.addView(top);
        TextView tabs = text("ГЛАВНАЯ       ПРИЛОЖЕНИЯ       НАСТРОЙКИ", 15, Color.rgb(185, 198, 220), true);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(-1, dp(42)); tp.topMargin = dp(18); root.addView(tabs, tp);
        LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL); hero.setPadding(dp(28), dp(24), dp(28), dp(24)); hero.setBackground(round(Color.rgb(33, 54, 91), 22));
        hero.addView(text("Ваш телевизор. Ваши приложения.", 29, Color.WHITE, true));
        TextView h2 = text("Быстрый доступ к любимому контенту", 17, Color.rgb(210, 220, 239), false);
        LinearLayout.LayoutParams h2p = new LinearLayout.LayoutParams(-1, -2); h2p.topMargin = dp(10); hero.addView(h2, h2p);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, dp(156)); hp.topMargin = dp(12); root.addView(hero, hp);
        addSection("Избранное", featuredApps()); addSection("Все приложения", allApps()); addSection("Настройки телевизора", settingsButtons());
        TextView foot = text("Первая тестовая версия • Android 9 • управление пультом", 13, Color.GRAY, false);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(36)); fp.topMargin = dp(18); root.addView(foot, fp);
    }
    private void addSection(String title, List<View> cards) {
        TextView heading = text(title, 21, Color.WHITE, true);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2); hp.topMargin = dp(24); hp.bottomMargin = dp(12); root.addView(heading, hp);
        if (cards.isEmpty()) { root.addView(text("Приложения не найдены", 15, Color.LTGRAY, false)); return; }
        HorizontalScrollView hsv = new HorizontalScrollView(this); hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
        for (View card : cards) { LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(dp(190), dp(104)); cp.rightMargin = dp(12); row.addView(card, cp); }
        hsv.addView(row); root.addView(hsv);
    }
    private List<View> featuredApps() { List<View> out = new ArrayList<>(); addAppIfInstalled(out, "com.google.android.youtube.tv"); addAppIfInstalled(out, "org.smarttube.stable"); return out; }
    private void addAppIfInstalled(List<View> out, String pkg) {
        try { ApplicationInfo ai = getPackageManager().getApplicationInfo(pkg, 0); String label = getPackageManager().getApplicationLabel(ai).toString();
            Button b = button(label, true); b.setOnClickListener(v -> launchPackage(pkg)); out.add(b);
        } catch (Exception ignored) { }
    }
    private List<View> allApps() {
        List<View> out = new ArrayList<>(); Intent query = new Intent(Intent.ACTION_MAIN); query.addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(query, 0);
        if (apps == null || apps.isEmpty()) { query.removeCategory(Intent.CATEGORY_LEANBACK_LAUNCHER); query.addCategory(Intent.CATEGORY_LAUNCHER); apps = getPackageManager().queryIntentActivities(query, 0); }
        Collections.sort(apps, new Comparator<ResolveInfo>() { @Override public int compare(ResolveInfo a, ResolveInfo b) {
            return String.valueOf(a.loadLabel(getPackageManager())).compareToIgnoreCase(String.valueOf(b.loadLabel(getPackageManager())));
        }});
        for (ResolveInfo ri : apps) { if (ri.activityInfo == null || getPackageName().equals(ri.activityInfo.packageName)) continue;
            final String pkg = ri.activityInfo.packageName; Button b = button(String.valueOf(ri.loadLabel(getPackageManager())), true);
            b.setOnClickListener(v -> launchPackage(pkg)); out.add(b);
        } return out;
    }
    private List<View> settingsButtons() {
        List<View> out = new ArrayList<>();
        Button wifi = button("Wi-Fi", true); wifi.setOnClickListener(v -> openXiaomi("com.xiaomi.mitv.settings", ".wifi.MitvWifiActivity", Settings.ACTION_WIFI_SETTINGS)); out.add(wifi);
        Button eth = button("Ethernet", true); eth.setOnClickListener(v -> openXiaomi("com.xiaomi.mitv.settings", ".network.MitvEthernetActivity", Settings.ACTION_WIRELESS_SETTINGS)); out.add(eth);
        Button about = button("О телевизоре", true); about.setOnClickListener(v -> openXiaomi("com.xiaomi.mitv.settings", ".entry.AboutActivity", null)); out.add(about);
        Button full = button("Полные настройки Xiaomi", true); full.setOnClickListener(v -> new AlertDialog.Builder(this).setTitle("Настройки Xiaomi").setMessage("Главное меню фирменных настроек пока не удалось надёжно открыть из стороннего лаунчера. Добавим этот пункт после проверки безопасного способа запуска.").setPositiveButton("Понятно", null).show()); out.add(full);
        return out;
    }
    private void openXiaomi(String pkg, String cls, String fallbackAction) {
        try { Intent i = new Intent(); i.setComponent(new ComponentName(pkg, pkg + cls)); i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); }
        catch (ActivityNotFoundException | SecurityException e) {
            if (fallbackAction != null) { try { startActivity(new Intent(fallbackAction)); } catch (Exception ex) { Toast.makeText(this, "Раздел недоступен на этой прошивке", Toast.LENGTH_LONG).show(); } }
            else Toast.makeText(this, "Раздел недоступен для стороннего приложения", Toast.LENGTH_LONG).show();
        }
    }
    private void launchPackage(String pkg) {
        Intent i = getPackageManager().getLeanbackLaunchIntentForPackage(pkg); if (i == null) i = getPackageManager().getLaunchIntentForPackage(pkg);
        if (i != null) startActivity(i); else Toast.makeText(this, "Не удалось запустить приложение", Toast.LENGTH_SHORT).show();
    }
    private Button button(String label, boolean large) {
        Button b = new Button(this); b.setText(label); b.setTextColor(Color.WHITE); b.setTextSize(large ? 16 : 14); b.setAllCaps(false); b.setGravity(Gravity.CENTER);
        b.setFocusable(true); b.setFocusableInTouchMode(true); b.setBackground(round(panel, 16));
        b.setOnFocusChangeListener((v, focused) -> v.setBackground(round(focused ? accent : panel, 16))); return b;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private GradientDrawable round(int color, int radius) { GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    @Override public boolean onKeyDown(int keyCode, KeyEvent event) { if (keyCode == KeyEvent.KEYCODE_BACK) { buildUi(); return true; } return super.onKeyDown(keyCode, event); }
}
