# 构建 APK（不用 Gradle）

这个项目没有 `build.gradle`，也不需要 Android Studio。整条链路是：

```
web/index.html
     │  cp
     ▼
assets/index.html ──aapt2 compile/link──► base.apk ──javac──► *.class ──d8──► classes.dex
                                                                                  │
                                                              zip 进 base.apk ◄───┘
                                                                     │
                                                          zipalign ─► apksigner ─► shuatiqi.apk
```

`android/build.sh` 把上面全做了，约 60 行。

## 环境

| 需要 | 版本 | 说明 |
|---|---|---|
| Android SDK build-tools | 34.0.0+ | 提供 `aapt2` `d8` `zipalign` `apksigner` |
| Android platform | android-34 | 提供 `android.jar` |
| JDK | 8+ | `javac` 用 `--release 8` |

用命令行工具装（不用 Android Studio）：

```bash
mkdir -p ~/Android/Sdk/cmdline-tools && cd ~/Android/Sdk/cmdline-tools
curl -O https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
unzip commandlinetools-linux-*.zip && mv cmdline-tools latest
export ANDROID_HOME=~/Android/Sdk
yes | latest/bin/sdkmanager --sdk_root=$ANDROID_HOME "build-tools;34.0.0" "platforms;android-34"
```

## 一条命令

```bash
cd android
ANDROID_HOME=~/Android/Sdk ./build.sh
```

产物默认写到 `../dist/shuatiqi-dev.apk`（未签名）。换网页源文件：

```bash
APP_HTML=../web/index.html APK_OUT=/tmp/test.apk ./build.sh
```

## 签名

```bash
# 第一次：生成自己的 keystore（有效期 10000 天）
keytool -genkeypair -v -keystore my.jks -alias mykey \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass 你的密码 -keypass 你的密码 \
  -dname "CN=shuatiqi, OU=dev, O=dev, L=CN, ST=CN, C=CN"

# 之后：带签名打包
KEYSTORE=~/my.jks KS_PASS=你的密码 KS_ALIAS=mykey ./build.sh
```

> keystore 和密码**不要提交到仓库**。`.gitignore` 已经把 `*.jks` `*.keystore` 排除。
> 换了签名证书，旧版本就无法覆盖安装（系统视为不同应用），用户必须卸载重装、题库会丢。

## 升级版本号

改 `android/AndroidManifest.xml` 两行即可，`build.sh` 会自动读到：

```xml
android:versionCode="8"      <!-- 每次发版 +1，必须递增 -->
android:versionName="4.2"    <!-- 显示给用户看的 -->
```

## 踩过的坑

| 现象 | 原因 | 解法 |
|---|---|---|
| `aapt2 link` 报 `resource ... not found` | 把 `aapt2 compile -o res.zip` 的产物直接喂给 link | 先 `compile --dir res -o build/flat/`，link 时传 `build/flat/*.flat` |
| 装上闪退，`ClassNotFoundException: MainActivity` | `classes.dex` 在包里变成了 `dex/classes.dex` | dex 必须在**包根目录**，`zip` 时 `cd` 进目录只压 `classes.dex` |
| 装完白屏 | `loadUrl` 用 `file:///android_asset` 但没开 `setAllowFileAccess` | 本项目的做法是用虚拟 https 源 + `shouldInterceptRequest`，见 README |
| 网页里选文件没反应 | 没实现 `WebChromeClient.onShowFileChooser` | 见 `MainActivity` 里的 `REQ_FILE` 分支 |
| 旧手机 JS 报语法错误 | 用了 `??`、`?.` 等新语法 | 全部改写成 `x === undefined ? null : x`；`minSdk` 提到 24 |
| 状态栏黑条 | `Theme.Material.Light.NoActionBar` 默认深色状态栏 | `res/values-v23/styles.xml` 里加 `windowLightStatusBar=true` |
| 覆盖安装提示签名冲突 | 换了 keystore | 用同一个 keystore；或改包名共存 |

## 体积

| 部分 | 大小 |
|---|---|
| `assets/index.html`（全部逻辑 + 样式 + 示例题库） | 134 KB |
| `classes.dex` | 7 KB |
| 资源（图标 + 主题） | 23 KB |
| **签名后 APK** | **81 KB** |

没有第三方依赖、没有图片资源、没有字体文件——图标是 5 个尺寸的 PNG，加起不到 9 KB。
