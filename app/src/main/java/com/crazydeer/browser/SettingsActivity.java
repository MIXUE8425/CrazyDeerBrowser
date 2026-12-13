package com.crazydeer.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

/**
 * 设置页：搜索引擎、主页、桌面 UA、JavaScript、图片加载、清除数据、关于。
 * 界面全部用代码构建，不依赖额外布局 XML，所有改动即时写入 SharedPreferences。
 */
public class SettingsActivity extends Activity {

    private LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFFFF);
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        root.addView(buildTitleBar());

        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(16), dp(8), dp(16), dp(24));
        scroll.addView(container);
        root.addView(scroll);

        setContentView(root);

        buildBrowserSection();
        buildPrivacySection();
        buildAboutSection();
    }

    private View buildTitleBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(8), dp(6), dp(16), dp(6));
        bar.setBackgroundColor(0xFFF5F6F8);

        ImageButton back = new ImageButton(this);
        back.setImageResource(R.drawable.ic_back);
        back.setPadding(dp(10), dp(10), dp(10), dp(10));
        TypedArray ta = obtainStyledAttributes(
                new int[]{android.R.attr.selectableItemBackgroundBorderless});
        back.setBackground(ta.getDrawable(0));
        ta.recycle();
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));

        TextView title = new TextView(this);
        title.setText(R.string.settings);
        title.setTextSize(18);
        title.setTextColor(0xFF1F2329);
        title.setPadding(dp(6), 0, 0, 0);
        bar.addView(title);
        return bar;
    }

    private TextView sectionTitle(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(13);
        tv.setTextColor(0xFF8A9099);
        tv.setPadding(0, dp(16), 0, dp(6));
        return tv;
    }

    private View divider() {
        View v = new View(this);
        v.setBackgroundColor(0xFFE5E6EB);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.topMargin = dp(4);
        lp.bottomMargin = dp(4);
        v.setLayoutParams(lp);
        return v;
    }

    private Button primaryButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(0xFFFFFFFF);
        b.setBackgroundTintList(ColorStateList.valueOf(0xFF2F6FED));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        b.setLayoutParams(lp);
        return b;
    }

    private View switchRow(String title, String key, boolean def) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        TextView tv = new TextView(this);
        tv.setText(title);
        tv.setTextSize(15);
        tv.setTextColor(0xFF1F2329);
        row.addView(tv, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch sw = new Switch(this);
        sw.setChecked(Prefs.get(this).getBoolean(key, def));
        sw.setOnCheckedChangeListener((button, checked) ->
                Prefs.get(this).edit().putBoolean(key, checked).apply());
        row.addView(sw);
        return row;
    }

    private void buildBrowserSection() {
        container.addView(sectionTitle("搜索引擎"));

        RadioGroup rg = new RadioGroup(this);
        rg.setOrientation(RadioGroup.VERTICAL);
        String[][] engines = {
                {Prefs.SEARCH_BING, "Bing（必应）"},
                {Prefs.SEARCH_BAIDU, "百度"},
                {Prefs.SEARCH_GOOGLE, "Google"},
                {Prefs.SEARCH_DDG, "DuckDuckGo"}
        };
        String current = Prefs.get(this).getString(Prefs.KEY_SEARCH, Prefs.SEARCH_BING);
        for (String[] e : engines) {
            RadioButton rb = new RadioButton(this);
            rb.setId(View.generateViewId());
            rb.setText(e[1]);
            rb.setTag(e[0]);
            rb.setPadding(0, dp(8), 0, dp(8));
            rg.addView(rb);
            if (e[0].equals(current)) {
                rg.check(rb.getId());
            }
        }
        rg.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton rb = group.findViewById(checkedId);
            if (rb != null && rb.getTag() != null) {
                Prefs.get(this).edit()
                        .putString(Prefs.KEY_SEARCH, (String) rb.getTag()).apply();
            }
        });
        container.addView(rg);

        container.addView(sectionTitle("主页网址"));
        final EditText homeEdit = new EditText(this);
        homeEdit.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        homeEdit.setText(Prefs.homeUrl(this));
        homeEdit.setHint("https://www.bing.com");
        homeEdit.setSingleLine(true);
        homeEdit.setTextSize(14);
        container.addView(homeEdit);

        Button saveHome = primaryButton("保存主页");
        saveHome.setOnClickListener(v -> {
            String val = homeEdit.getText().toString().trim();
            if (val.isEmpty()) {
                Toast.makeText(this, "主页网址不能为空", Toast.LENGTH_SHORT).show();
                return;
            }
            Prefs.get(this).edit().putString(Prefs.KEY_HOME, val).apply();
            Toast.makeText(this, "主页已保存", Toast.LENGTH_SHORT).show();
        });
        container.addView(saveHome);

        container.addView(divider());
        container.addView(switchRow("桌面版网站（电脑版 UA）", Prefs.KEY_DESKTOP_UA, false));
        container.addView(switchRow("启用 JavaScript", Prefs.KEY_JS, true));
        container.addView(switchRow("自动加载图片（关闭可省流量）", Prefs.KEY_IMAGES, true));
    }

    private void buildPrivacySection() {
        container.addView(sectionTitle("隐私与数据"));
        Button clear = primaryButton("清除 Cookie、缓存与网站数据");
        clear.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("清除浏览数据")
                .setMessage("将清除 Cookie、网站缓存、DOM 存储和表单数据，不会删除已下载到手机的文件。确定继续？")
                .setPositiveButton("清除", (d, w) -> clearData())
                .setNegativeButton("取消", null)
                .show());
        container.addView(clear);
    }

    private void buildAboutSection() {
        container.addView(sectionTitle("关于"));
        Button about = primaryButton("关于 狂鹿浏览器");
        about.setOnClickListener(v -> showAbout());
        container.addView(about);
    }

    private void clearData() {
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null);
            cm.flush();
        } catch (Exception ignored) {
        }
        try {
            WebStorage.getInstance().deleteAllData();
        } catch (Exception ignored) {
        }
        try {
            // 临时 WebView 用于清全局缓存与表单数据，用完即销毁
            WebView tmp = new WebView(this);
            tmp.clearCache(true);
            tmp.clearFormData();
            tmp.clearHistory();
            tmp.destroy();
        } catch (Exception ignored) {
        }
        deleteContents(getCacheDir());
        Toast.makeText(this, "浏览数据已清除", Toast.LENGTH_SHORT).show();
    }

    private void deleteContents(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        for (File f : files) {
            if (f.isDirectory()) {
                deleteContents(f);
            } else {
                f.delete();
            }
        }
    }

    private void showAbout() {
        String versionName = "?";
        long versionCode = 0;
        try {
            PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            versionName = pi.versionName;
            versionCode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? pi.getLongVersionCode() : pi.versionCode;
        } catch (PackageManager.NameNotFoundException ignored) {
        }

        String webview = "系统 WebView";
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                PackageInfo wv = WebView.getCurrentWebViewPackage();
                if (wv != null) {
                    webview = wv.packageName + " " + wv.versionName;
                }
            } catch (Exception ignored) {
            }
        }

        String msg = "狂鹿浏览器 V" + versionName + "（versionCode " + versionCode + "）\n"
                + "包名：" + getPackageName() + "\n"
                + "网页内核：" + webview + "\n\n"
                + "纯 Java + 系统 WebView 实现，无第三方依赖。";
        new AlertDialog.Builder(this)
                .setTitle("关于")
                .setMessage(msg)
                .setPositiveButton("确定", null)
                .show();
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }
}
