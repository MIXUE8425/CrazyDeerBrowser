# 狂鹿浏览器 CrazyDeer Browser

一个从零手写的 Android 手机浏览器：**纯 Java + 系统 WebView，零第三方依赖**。
当前版本 **V1.0**，包名 `com.crazydeer.browser`。

## 特性

| 功能 | 说明 |
|---|---|
| 地址栏 | 输入网址自动补 `https://`，输入关键词自动走所选搜索引擎 |
| 设置页 | 搜索引擎（Bing / 百度 / Google / DuckDuckGo）、自定义主页、桌面版 UA、JavaScript、图片加载、清除 Cookie / 缓存 / 网站数据 |
| 网页能力 | JavaScript、DOM Storage、Cookie（含第三方 Cookie）、缩放、混合内容兼容 |
| 导航 | 后退 / 前进 / 刷新 / 主页 / 设置，按钮随历史自动置灰 |
| 进度条 | 顶部 2dp 细进度条，跟随加载进度 |
| 返回键 | 有历史时先退网页，无历史才退出应用 |
| 文件下载 | 走系统 DownloadManager，存到公共「下载」目录，带 Cookie 与 UA |
| 外部链接 | `tel:` `mailto:` `intent:` 等自动交给系统 App 处理 |
| 屏幕旋转 | `configChanges` 处理，页面不重建、不丢状态 |

## 快速开始

**Android Studio**

1. `File → Open` 选择本工程目录。
2. 首次同步若提示 Gradle wrapper 缺失，让 Android Studio 使用自带 Gradle。
3. `Build → Build Bundle(s)/APK(s) → Build APK(s)`，产物在 `app/build/outputs/apk/debug/app-debug.apk`。

**Gradle 命令行**

```bash
export JAVA_HOME=/path/to/jdk17
echo "sdk.dir=/path/to/android-sdk" > local.properties
./gradlew assembleDebug
```

**纯命令行手工链路（无需 Gradle）**

```bash
ANDROID_SDK=/path/to/android-sdk JAVA_HOME=/path/to/jdk17 ./scripts/build_apk.sh
```

脚本依次执行 `aapt2 compile → aapt2 link → javac → d8 → zip → zipalign → apksigner`，路径全部通过环境变量传入。

## 签名

工程**不包含任何签名私钥**。需要打正式签名包时：

1. 生成自己的密钥：
   ```bash
   keytool -genkeypair -v -keystore keystore/release.jks -alias crazydeer \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. 复制 `keystore.properties.example` 为 `keystore.properties` 并填入密码。
3. `./gradlew assembleRelease`。

`keystore.properties`、`*.jks`、`*.apk` 均已在 `.gitignore` 中，不会误提交。

> 注意：自签名包只能本机安装或小范围分发，不能上应用商店。同一包名的后续版本必须用同一把密钥签名，否则无法覆盖安装。

## 工程结构

```
.
├── build.gradle                     # 根构建脚本（AGP 7.4.2）
├── settings.gradle                  # 仓库配置（含阿里云镜像加速）
├── gradle.properties
├── keystore.properties.example      # 签名配置模板
├── scripts/build_apk.sh             # 手工打包脚本
├── design/                          # 图标源文件与生成脚本
│   ├── ic_launcher_source.png       # 原图 2048×2048
│   ├── ic_launcher_1024.png / ic_launcher_512.png
│   └── generate_icons.py            # 由原图重新生成各密度 mipmap
└── app/
    ├── build.gradle                 # minSdk 21 / targetSdk 33
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/crazydeer/browser/
        │   ├── MainActivity.java      # 主界面与 WebView 逻辑
        │   ├── SettingsActivity.java  # 设置页
        │   └── Prefs.java             # SharedPreferences 与搜索 URL 拼装
        └── res/
            ├── layout/activity_main.xml
            ├── drawable/              # 导航图标与地址栏背景
            ├── mipmap-*/ic_launcher.png
            └── values/strings.xml, themes.xml
```

## 图标

蓝青渐变底 + 金色雄鹿与地球经纬环，不含文字。替换 `design/ic_launcher_source.png` 后执行 `python3 design/generate_icons.py` 再重新打包即可。

## 后续方向

- 多标签页：`WebView` 放到 `Fragment` 中管理
- 书签 / 历史：`SQLiteOpenHelper` 或 `Room`
- 广告拦截：`shouldInterceptRequest` 里拦域名
- 夜间模式：WebView 注入 CSS 或 `setForceDark`
- 下载进度通知：`DownloadManager` 查询 + 前台服务

## 许可证

本项目采用 [GNU General Public License v3.0](LICENSE)（GPL-3.0）。
基于本项目二次开发的作品必须同样以 GPL-3.0 开源并公开源代码。
