# 参与贡献

最小的贡献方式是**给一份题库**，不需要会写代码。

## 交一份题库

1. 打开 `web/index.html`，用「导入文件」把你的题库导进去
2. 核对预览：题量、题型分布、缺答案数
3. 「题库」面板 →「导出当前」，得到一份干净的 JSON
4. 检查里面没有个人信息、没有版权受限的原题
5. 发到 [Issues](../../issues) 或 PR 到 `examples/`

题库规范见 [docs/题库格式.md](docs/题库格式.md)。超过 500 题的题库建议只放链接，不放文件。

## 改代码

整个应用是一个文件：`web/index.html`（约 2400 行，HTML + CSS + JS 全在里面）。结构按顺序：

```
<style>            约 200 行，CSS 变量在 :root，主色 #8C2F1E
<div id="app">     顶栏 / 五个 tab / main / nav
<script>
  ├─ 存储层        B（题库，IndexedDB）  F（音频文件）  LS（进度）  bankProg
  ├─ 题库模型      normalizeBank  qLabel  keyOf  isRight  ansText
  ├─ 解析器        parseXlsx  parseCsv  parseTxt  rowsToBank  inflateRaw  zipEntries
  ├─ 练习/背题     renderPractice  renderRecite
  ├─ 整卷          openExamSheet  startExam  renderPaper  handinPaper  examResult
  ├─ 复习          srs  dueQs  renderReview
  ├─ 统计          renderStats
  └─ 音频          playerHTML  bindPlayer  autoBind  twinAudio
```

改完这样验证：

```bash
node --check <(python3 - <<'EOF'
import re, pathlib
s = pathlib.Path("web/index.html").read_text(encoding="utf-8")
print(re.search(r"<script>([\s\S]*)</script>", s).group(1))
EOF
)
```

或者最直接：浏览器打开 `web/index.html`，F12 看 Console 有没有报错，把五个 tab 都点一遍。

### 兼容性红线

- **不能用** `??`、`?.`、`Array.prototype.at`、`structuredClone`——部分安卓 WebView 还不支持，会整页白屏
- **不能加**任何网络请求，APK 没有 `INTERNET` 权限，加了就是死代码
- **不能引**第三方库，单文件是核心卖点
- 新增存储字段要兼容老数据：读不到就用默认值，不要直接 `JSON.parse` 后取属性

## 提 PR

- 一个 PR 做一件事，别把格式化改动和功能改动混在一起
- 说清楚改了什么、怎么验证的（截图或步骤）
- 界面改动请附 412×880 的截图

## 关于版权

不要提交教材原题扫描、考研真题原文、四六级真题原文或任何付费题库。示例题库请自己写，或者只用公开的、无争议的常识性内容。
