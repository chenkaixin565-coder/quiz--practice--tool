# shuatiqi — an offline quiz app in a single HTML file

[中文说明](README.md)

A 230 KB single-file quiz app, shipped as a 113 KB Android APK. Six study modes, nine question types, audio practice with per-question time ranges, spaced repetition — and it asks for **zero permissions**, because it never touches the network.

Built for a specific problem: how to carry a whole course's question bank, listening audio and review schedule on a phone that may never be online, without an account, without a server that can shut down.

## What it does

| | |
|---|---|
| **Practice** | One question per screen, instant grading, subjective questions graded by self-assessment (got it / half / no idea) |
| **Recite** | Answers shown up front, memory self-rating only, does not pollute your accuracy stats |
| **Full paper** | Walk the whole bank in its original order, one question per screen; linked listening questions stay in one group and the audio keeps playing across pages |
| **Mock exam** | Build a paper by question type and points, countdown timer, answer card, auto-submit, per-type score |
| **Review** | Simplified SM-2 due queue — only today's questions |
| **Stats** | Accuracy, mastery by type and by chapter, 7-day streak, projected score, Markdown report export |

Nine question types: single choice, multiple choice, true/false, fill-in-the-blank, term definition, short answer, argument analysis, material analysis, essay. Objective types are graded automatically; subjective types use self-assessment.

## Question banks

JSON, XLSX, CSV, TXT, or a ZIP that carries both the bank and its mp3 files. Import shows a preview first (count, type distribution, missing answers, first three questions) before anything is written.

Banks can be grouped (e.g. one group per course). Set the group in the import preview, write `分组：高等数学` as a line in the docx/txt, or tap 「组」 on any row afterwards. 「整理分组」 guesses groups from bank names and lets you correct them one by one; folders inside a ZIP become groups automatically.

The importer also reads older field names (`typ`, `opts`, `ans`, `an`, `mat`), so banks produced by other tools or by an LLM usually load without editing.

Format reference: [docs/题库格式.md](docs/题库格式.md) (Chinese).

## Install

- **Android**: download `dist/shuatiqi-*.apk` from Releases. Android 7.0+, no permissions requested.
- **Web**: open [`web/index.html`](web/index.html). It *is* the app — `file://` works, so does GitHub Pages or "Add to Home Screen".
- **Build it yourself**: `cd android && ./build.sh`. No Gradle, no Android Studio; `aapt2` → `javac` → `d8` → `apksigner`, six steps, documented in [docs/构建APK.md](docs/构建APK.md).

## Privacy

No `INTERNET` permission in the manifest, no outbound requests in the code. Banks, audio, notes and progress live in IndexedDB / localStorage on the device. No accounts, no telemetry, no crash reporting.

Verify it yourself:

```bash
aapt2 dump badging shuatiqi.apk | grep uses-permission   # prints nothing
```

## Compared to

| | [Shiroha Quiz](https://github.com/reiqr/shiroha-quiz) | [AnkiDroid](https://github.com/ankidroid/Anki-Android) | shuatiqi |
|---|---|---|---|
| Import formats | docx / xlsx / txt / json / pdf | apkg / csv | json / xlsx / csv / txt / zip |
| Preview before import | ✗ | ✗ | ✔ |
| Paper mode with timer + answer card | ✔ | ✗ | ✔ |
| Full paper in source order, audio continues across questions | partial | ✗ | ✔ |
| Spaced repetition | ✗ | ✔ | ✔ (driven by 3-level self-rating) |
| Subjective self-assessment loop | ✗ | ✗ (memory rating only) | ✔ |
| Audio with per-question start/end | ✗ | manual | ✔ manual marking, speed control, continuous play |
| Single file, zero dependency, zero permission | ✗ | ✗ | ✔ |

Not included on purpose: AI grading, LaTeX rendering, OCR, cloud sync. Each of them would turn "open and use" into "configure for half an hour", or require a network this app deliberately does not have.

## License

MIT. The bundled 12-question sample bank is written by the project authors. This repository contains no copyrighted exam papers or commercial question banks — bring your own, and mind the copyright.
