package com.crazydeer.browser;

import android.content.Context;
import android.content.SharedPreferences;

import java.net.URLEncoder;

/**
 * 全局偏好存储：搜索引擎、主页、桌面 UA、JS、图片开关。
 * 全部保存在应用私有 SharedPreferences 中，无需任何权限。
 */
public class Prefs {

    public static final String FILE = "crazydeer_browser_prefs";

    public static final String KEY_SEARCH = "search_engine";
    public static final String KEY_HOME = "home_url";
    public static final String KEY_DESKTOP_UA = "desktop_ua";
    public static final String KEY_JS = "javascript";
    public static final String KEY_IMAGES = "images";

    public static final String SEARCH_BING = "bing";
    public static final String SEARCH_BAIDU = "baidu";
    public static final String SEARCH_GOOGLE = "google";
    public static final String SEARCH_DDG = "ddg";

    public static final String DEFAULT_HOME = "https://www.bing.com";

    /** 桌面版网站使用的 Chrome 桌面 UA */
    public static final String DESKTOP_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 "
                    + "(KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";

    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** 根据当前搜索引擎把关键词拼成搜索 URL */
    public static String searchUrl(Context c, String query) {
        String engine = get(c).getString(KEY_SEARCH, SEARCH_BING);
        String encoded;
        try {
            encoded = URLEncoder.encode(query, "UTF-8");
        } catch (Exception e) {
            encoded = query;
        }
        switch (engine) {
            case SEARCH_BAIDU:
                return "https://www.baidu.com/s?wd=" + encoded;
            case SEARCH_GOOGLE:
                return "https://www.google.com/search?q=" + encoded;
            case SEARCH_DDG:
                return "https://duckduckgo.com/?q=" + encoded;
            case SEARCH_BING:
            default:
                return "https://www.bing.com/search?q=" + encoded;
        }
    }

    /** 读取主页网址，自动补全 https:// */
    public static String homeUrl(Context c) {
        String h = get(c).getString(KEY_HOME, DEFAULT_HOME);
        if (h == null || h.trim().isEmpty()) {
            return DEFAULT_HOME;
        }
        h = h.trim();
        if (!h.startsWith("http://") && !h.startsWith("https://") && !h.startsWith("file://")) {
            h = "https://" + h;
        }
        return h;
    }

    public static boolean desktopUa(Context c) {
        return get(c).getBoolean(KEY_DESKTOP_UA, false);
    }

    public static boolean javascript(Context c) {
        return get(c).getBoolean(KEY_JS, true);
    }

    public static boolean images(Context c) {
        return get(c).getBoolean(KEY_IMAGES, true);
    }
}
