# 刷题器 · shuatiqi

> 一个 230 KB 的单文件刷题器。六种模式、九种题型、离线、零权限、无依赖。
> 能刷选择题，也能刷名词解释、简答、辨析、材料分析、论述；能刷文字题，也能刷听力题。

![platform](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)
![size](https://img.shields.io/badge/APK-113%20KB-lightgrey)
![single file](https://img.shields.io/badge/web-single%20file-8C2F1E)
![offline](https://img.shields.io/badge/offline-100%25-success)
![permissions](https://img.shields.io/badge/permissions-none-brightgreen)
![license](https://img.shields.io/badge/license-MIT-blue)

大多数刷题 App 只认 A/B/C/D。可真实考试里，一半的分在主观题，另一半的分在「听完这段音频再回答」。这个项目从一个很具体的问题长出来：**怎么在一台不联网的安卓手机上，把一整套课的题库、音频、复习计划装进一个 113 KB 的安装包，并且不用注册、不用上传、不会因为服务器关停而变成砖。**

答案是一个单文件 HTML 应用 + 一个 30 行的无 Gradle 打包脚本。

---

## 截图

| 练习（判分 + 解析） | 背题（答案摊开，只做自评） | 复习（SM-2 到期队列） |
|---|---|---|
| <img src="screenshots/01-practice.png" width="250"> | <img src="screenshots/02-recite.png" width="250"> | <img src="screenshots/03-review.png" width="250"> |

| 组卷（按题型配分） | 模考（倒计时 + 答题卡） | 统计（按题型 / 章节） |
|---|---|---|
| <img src="screenshots/04-exam-config.png" width="250"> | <img src="screenshots/05-paper.png" width="250"> | <img src="screenshots/06-stats.png" width="250"> |

<p align="center"><img src="screenshots/07-bank.png" width="250"><br><sub>题库面板：导入 / 导出 / 绑定音频 / 格式模板</sub></p>

<p align="center">
  <img src="screenshots/08-empty-filter.png" width="250">
  <img src="screenshots/09-grid.png" width="250">
  <img src="screenshots/10-subjective.png" width="250">
  <br><sub>左：筛到没有题也不困住 · 中：题号总览，按状态上色 · 右：主观题先写再对答案</sub>
</p>

---

## 它有什么

### 六种模式，对应复习的六个阶段

| 模式 | 做什么 | 什么时候用 |
|---|---|---|
| **练习** | 一题一屏，选完即判，主观题看答案后自评「会 / 半 / 不会」 | 精读、抠错题 |
| **背题** | 答案直接摊开，只做记忆自评，**不计入正确率** | 考前快速过一遍 |
| **整卷** | 题库原顺序一题一题做，不筛选不随机；听力按材料分组，音频连着放，翻页不断音 | 把一整套卷从头做到尾 |
| **模考** | 按题型配题量与分值、倒计时、答题卡、到点自动交卷 | 模拟考、练时间 |
| **复习** | 简化 SM-2 到期队列，只推今天该复习的题 | 每天 10 分钟维护记忆 |
| **统计** | 正确率、按题型 / 按章节掌握度、7 日打卡、折算分 | 每周复盘 |

### 九种题型，判分方式分开处理

| 题型 | 判分 |
|---|---|
| 单选 | 精确匹配，选完点确认 |
| 判断 | 显示 `✓ 对 / ✗ 错` 两个大方块，**点一下直接判分** |
| 多选 | 集合相等（少选、多选都算错，可配半分） |
| 填空 | 忽略空格与全半角后比对，支持多个可接受答案 |
| 名词解释、简答、辨析、材料分析、论述 | 不自动判分，展示参考答案后三档自评，自评结果进错题本与 SM-2 |

### 题库：五种格式，一步导入

```
DOCX ─┐
JSON ─┤
XLSX ─┼─→ 预览核对（题量 / 题型分布 / 缺答案数 / 前 3 题）─→ 入库
CSV  ─┤
TXT  ─┤
ZIP  ─┘   ← 一个压缩包同时带音频与题库
```

- **DOCX**：Word 文档直接进。**必须按格式写**，App 里点「格式要求 / 下载模板」可以直接下 `题库模板.docx`，照填就行。普通题目文档按 txt 规则读；讲义型文档（`C1 ★ …` 题号 + 星级，答案集中写在后面一节）自动按题号配对答案与解析，`√ / ×` 自动判分。开头写一行 `分组：高等数学` 就自动归组。`.doc` 旧格式会提示另存为 `.docx`
- **XLSX / CSV**：表头顺序随意，按关键字认列（`题型` `题干` `A`~`H` `答案` `解析` `材料` `章节` `难度` `标签`）；`第一章` 和 `1` 都能识别
- **TXT**：从 Word / PDF 直接粘出来的题也能读，识别 `1.` 题号、`A.` 选项、`答案：` 行；`一、选择题` 这类分组标题不会变成题
- **ZIP**：自带解压内核，不依赖浏览器版本；包里的 mp3 自动按文件名分配到各套题库
- **粘贴导入**：临时几道题，直接贴 JSON
- **分组**：同一门课的多套卷归一组。文档头部写 `分组：高等数学`，或导入预览里填，或导入后点每行的「组」；「整理分组」按题库名批量猜，可逐条改

### 音频：按题绑定，手动打点

听力题的痛点是「第 3 题只听 12.5″–38″」。做过自动切分，放弃了——手机解码 16 MB 的 mp3 要 200 MB 内存，容易闪退。改成手动打点：

1. 播放到起点 → 点「起点」
2. 播放到终点 → 点「终点」
3. 打点写回题目，下次进这道题自动定位、播到终点自动停

支持 0.75×–1.5× 倍速、整卷连播、进度条拖动。

### 其他

- **筛选随时可退**：章节 / 题型 / 状态三行筛选，顶部「筛选」按钮随时打开改；筛到没有题时，空页面上仍留着筛选条和「清除全部筛选」，不会被卡住
- **题目总览**：底部 `12 / 40` 点开是题号网格，按状态上色（对 / 错 / 半对 / 看过 / 未做），点哪个跳哪个
- **列表不会越做越短**：答题、看答案都不把题从列表里抽走，页码不错位；想重排点「按当前筛选重排」
- **看答案 ≠ 作答**：客观题可以直接「看答案」，只标出正确项、不记作答，题仍留在「未做」
- **主观题有地方写**：计算、简答先写步骤再对答案，草稿存本机，答案区同时显示「我写的」
- **填空题认白名单**：答案写 `鸦片战争|第一次鸦片战争`，填哪个都判对；也可用 `accept` 再放宽。判分前自动抹平空格、标点、全角半角、英文大小写
- **题目能配图**：公式、几何图、手写推导拍下来贴到题上，导出题库时图片一起打包，换设备不丢
- **Word 里的图能直接带进来**：docx 里的 png / jpg 按段落位置自动挂到对应题目下，不用一张张补
- **笔记能写长、能插图**：不限字数，可插多张图；筛选里多一档「有笔记」，考前专刷自己记过的那几题
- **返回键不误退**：筛选面板或题库面板开着时，安卓返回键只关面板，不会把 App 一起关掉
- **收藏 / 斩题 / 笔记**：斩题 = 标为已掌握，从练习池移除，但仍计入统计
- **题面指纹**：内容完全相同的两套卷（同一场考试的多套卷）自动共用一份音频
- **学习报告**：一键导出 Markdown，含正确率、薄弱章节、待复习数
- **导入会体检**：题数、章数、分章题数、缺答案逐项对；`ch` 不在 `chapters` 里、整份没分章，直接红字拦下，不静默放过
- **模板是契约**：「交给 AI 填」把现成的 chapters + 自检清单一起生成，章名改不了；另附 `examples/bank.schema.json`
- **数据全在本机**：IndexedDB + localStorage，换设备用「导出全部」带走
- **导出真的能存下来**：APK 走原生写入，文件落在 `Download/刷题器/`，不再出现「点了没反应」

---

## 安装

### 方式一：安卓 App（推荐）

1. 到 [Releases](../../releases) 下载 `shuatiqi-x.y.apk`
2. 手机点开安装，允许「安装未知应用」
3. 首次打开自带一套 12 题的示例题库，先熟悉界面

- Android 7.0（API 24）及以上
- **零权限**：安装时不会向你要存储、网络、位置、通讯录中的任何一项
- 包名 `com.zhong.shigang` 从 3.x 沿用至今，覆盖安装不会丢题库与进度

### 方式二：网页版

直接打开 [`web/index.html`](web/index.html) 就是完整应用，功能与 APK 一致。

- 本地双击打开即可用（`file://` 协议下 IndexedDB 可用）
- 也可以开 GitHub Pages，手机浏览器加「添加到主屏幕」，当 App 用
- 电脑上还能用 Chrome 的「安装」把它装成桌面应用

### 方式三：自己改

`web/index.html` 是唯一源文件，改完刷新即生效。打包成 APK 见 [docs/构建APK.md](docs/构建APK.md)——不需要 Gradle，四条命令。

---

## 题库格式

最小可用示例（完整规范见 [docs/题库格式.md](docs/题库格式.md)）：

```json
{
  "name": "示例题库",
  "banks": [
    {
      "name": "第一章 练习",
      "chapters": { "1": "第一章 进入近代后中华民族的磨难与抗争" },
      "questions": [
        {
          "id": "q1",
          "ch": 1,
          "type": "单选题",
          "stem": "中国近代史通常以哪一事件作为开端？",
          "options": ["鸦片战争", "甲午中日战争", "戊戌变法", "辛亥革命"],
          "answer": "A",
          "explain": "1840 年鸦片战争后中国开始沦为半殖民地半封建社会。"
        },
        {
          "id": "q2",
          "ch": 1,
          "type": "名词解释",
          "stem": "《辛丑条约》",
          "answer": ["1901 年签订……", "赔款 4.5 亿两……", "标志中国完全沦为半殖民地半封建社会。"]
        }
      ]
    }
  ]
}
```

| 字段 | 必填 | 说明 |
|---|---|---|
| `type` | 建议 | 九种题型之一；不写则按有无 `options` 推断 |
| `stem` | ✔ | 题干。听力题可留空，此时页面提示「问题在音频中读出」 |
| `options` | 客观题 | 字符串数组，最多到 H |
| `answer` | 客观题 | 单选 `"A"`、多选 `"AC"` 或 `["A","C"]`、判断 `"对"` / `"错"` |
| `answer` | 主观题 | 字符串数组，一段一个要点 |
| `explain` | | 解析，判分后展示 |
| `material` | | 材料原文，材料分析题用 |
| `ch` | | 章节序号，整数 |
| `audio` | | `{ "file": "a1", "start": 12.5, "end": 38 }`，秒 |
| `level` / `tag` / `core` | | 难度 1–3、考点标签、是否必背 |

**兼容老格式**：`typ→type`、`opts→options`、`ans→answer`、`an→answer[]`、`mat→material` 都会自动识别，别家 AI 生成的题库多半能直接进。

---

## 和同类项目比

写之前把 GitHub 上的开源刷题器基本翻了一遍，各取所长，也补了它们都没做的部分。

| 能力 | [Shiroha Quiz](https://github.com/reiqr/shiroha-quiz) | [知题 Zhiti](https://github.com/xxInovxx/Zhiti) | [AnkiDroid](https://github.com/ankidroid/Anki-Android) | 本项目 |
|---|---|---|---|---|
| 多格式导入 | docx / xlsx / txt / json / pdf | xlsx | apkg / csv | json / xlsx / csv / txt / zip |
| 导入前预览核对 | ✗ | ✗ | ✗ | ✔ |
| 整卷组卷 + 倒计时 + 答题卡 | ✔ | ✗ | ✗ | ✔ |
| 整卷按原顺序逐题 + 听力分段连播 | 部分 | ✗ | ✗ | ✔ |
| 间隔重复 | ✗ | ✗ | ✔（SM-2 系） | ✔（三档自评驱动） |
| 背题 / 斩题 / 收藏 / 笔记 | ✔ | 部分 | 部分 | ✔ |
| 主观题三档自评 | ✗ | ✗ | ✗（只有记忆评级） | ✔ |
| 听力按题切片 | ✗ | ✗ | 手动 | ✔ 手动打点 + 倍速 + 连播 |
| 单文件、零依赖、零权限 | ✗ | ✗ | ✗ | ✔ |

**没做的**：AI 解析、公式排版、OCR、云同步。理由很实际——离线单文件装不下 20 MB 的公式字体，OCR 和 AI 都要联网，云同步要账号。这些会把「打开就能用」变成「先配置半小时」。

---

## 隐私

- APK 的 `AndroidManifest.xml` 里**没有** `INTERNET` 权限，代码里也没有任何 `fetch` / `XMLHttpRequest` 到外网的调用
- 题库、音频、笔记、进度全部存在设备本地（IndexedDB / localStorage）
- 没有账号、没有埋点、没有崩溃上报
- 想验证：`aapt2 dump badging shuatiqi.apk | grep uses-permission`，应该没有任何输出

---

## 构建

```bash
# 1. 编译资源
aapt2 compile --dir res -o out/flat/
# 2. 链接（把 web/index.html 作为 assets/index.html 打进包）
aapt2 link -o out/base.apk -I android.jar --manifest AndroidManifest.xml \
  -A assets --java out/gen out/flat/*.flat \
  --min-sdk-version 24 --target-sdk-version 34 --version-code 8 --version-name 4.2
# 3. 编译 Java + 转 dex
javac --release 8 -cp android.jar -d out/classes $(find java out/gen -name "*.java")
d8 --lib android.jar --min-api 24 --output out/dex $(find out/classes -name "*.class")
# 4. 签名
zipalign -f 4 out/unsigned.apk out/aligned.apk
apksigner sign --ks keystore.jks --out shuatiqi.apk out/aligned.apk
```

完整脚本与踩过的坑见 [docs/构建APK.md](docs/构建APK.md)。`android/build.sh` 就是上面这四条命令，加 `KEYSTORE` 环境变量会自动签名。

壳只有一个 `MainActivity`。它不用 `file://`，而是把一个**虚拟 https 源**映射到 assets：

```java
web.setWebViewClient(new WebViewClient() {
    public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest req) {
        Uri uri = req.getUrl();
        if (HOST.equals(uri.getHost())) {                 // appassets.local
            InputStream in = getAssets().open(uri.getPath().substring(1));
            return new WebResourceResponse("text/html", "utf-8", in);
        }
        return null;
    }
});
web.loadUrl("https://" + HOST + "/index.html");
```

原因很实际：`file://` 是「非安全上下文」，`crypto.subtle`、部分 IndexedDB 行为、`<input type="file">` 的回调在旧 WebView 上表现不一致。换成虚拟 https 源之后，同一份网页在手机和电脑上行为完全一样。

---

## 已知限制

| 限制 | 原因 / 绕法 |
|---|---|
| 听力不能自动切题 | 手机解码大 mp3 内存吃紧，改为手动打点；批量切用桌面脚本 |
| 单次导入音频超过 400 MB 会先确认 | 73 套四六级听力约 900 MB，建议按年份分包，10–20 套一包 |
| 不支持 `rar` / `7z` | 只实现 zip 解压；右键「压缩为 ZIP」即可 |
| 主观题不自动判分 | 语义判分不可靠，改成「看答案 → 自评」，自评结果同样进 SRS |
| 不支持 Android 6 及以下 | 用了 `??`、`flatMap` 等较新语法，minSdk 24 |

---

## 路线图

- [ ] 题库市场：把 JSON 拖进页面即可生成分享链接（纯前端，不走服务器）
- [ ] 桌面端静音检测脚本：自动为听力生成时间轴，写回 JSON
- [ ] 错题重练：按「错 2 次以上」自动组卷
- [ ] 导入 Word（.docx）：目前只能先转 txt

---

## 许可

代码 MIT，见 [LICENSE](LICENSE)。`examples/` 里的示例题库为自写内容，可随意使用；**本仓库不包含任何教材原题、考研真题或商业题库**，请自行准备题库并注意版权。

## 致谢

交互与功能取舍参考了 [Shiroha Quiz](https://github.com/reiqr/shiroha-quiz)、[知题](https://github.com/xxInovxx/Zhiti)、[AnkiDroid](https://github.com/ankidroid/Anki-Android) 三个项目，思路来源已在对比表中标注。SM-2 算法出自 SuperMemo 的公开描述。
