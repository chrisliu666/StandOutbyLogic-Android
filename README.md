# 独数一帜（Stand Out by Logic）

一款清新古典风格的数独游戏。当前主实现为 **Android 原生应用**（Kotlin + 自定义 View + XML，零第三方运行时依赖）。

- 中文名：独数一帜
- 英文名：`Stand Out by Logic`
- 包名：`com.standoutbylogic.sudoku` · 竖屏 · minSdk 26 / targetSdk 34 · JVM 17
- 仓库：`https://github.com/chrisliu666/StandOutbyLogic-Android`

## 玩法简介

每局随机生成唯一解题目，玩家填入的数字默认是**临时数字**，经「确认」校验后才固定。每局 `3` 次错误机会、`3` 次提示机会，错误扣完即失败。同一种子码稳定复现同一盘面。

| 操作 | 效果 |
| --- | --- |
| 单击格子 | 选中，并高亮同行列宫与相同数字 |
| 上下滑动 | 数字 `±1`（0–9 循环） |
| 双击格子 | 填入并确认 |
| 长按格子 | 清除 |
| 数字键盘单击 / 双击 | 临时填入 / 填入并确认 |
| 点棋盘外空白 | 取消选中 |

难度分简单 / 普通 / 困难 / 专家，挖空数 `36 / 44 / 52 / 58`。题目由内置确定性生成器产出（随机回溯填满解盘 + 挖空唯一解校验），同一种子码稳定复现同一局。

## 主要功能

- 确认两步机制：临时数字 → 校验固定；错误 3 次失败，提示 3 次
- 种子码：展示、复制、手动输入复现；缓存上限 60 条
- 撤销 / 恢复 / 重置 / 撤销重置 / 一键完成 / 再来一局
- 计时：后台或最小化自动暂停；对局记录上限 20 条（结果、用时、种子码、难度）
- 触感反馈 6 类（选中 / 改数 / 提示 / 确认成功 / 确认失败 / 数字填满），可开关
- 看板娘 Ada 单行文案陪伴；消息用浮层提示

## 项目结构

```
app/src/main/java/com/standoutbylogic/sudoku/
  MainActivity.kt
  game/    SudokuModels · SudokuSolver · SudokuGenerator · GameController · PrefsStore
  ui/      SudokuBoardView · NumberProgressView · DrawerController · Haptics
app/src/test/java/…          求解器 / 生成器 / 控制器单元测试
.github/workflows/build-apk.yml
```

规则逻辑集中在 `game/GameController.kt`（不依赖 Android API，便于单测）；题目生成在后台线程执行。

历史实现（保留不删）：Web 版 `index.html` / `styles.css` / `app.js`，Electron 桌面版 `electron-main.js` / `package.json`，详见 `README-v0.md`。

## 构建与运行

```bash
./gradlew test            # 单元测试
./gradlew assembleRelease # 打包 APK
```

构建以 GitHub Actions 为准：JDK 17 → Android SDK 34 → `test` → 还原 release keystore → `assembleRelease`，推送即触发；打 `v*` 标签自动创建 Release。

正式签名经 Secrets 注入（`RELEASE_KEYSTORE_BASE64` 等，alias `standoutbylogic`）；本地可用 `RELEASE_KEYSTORE_FILE` 等环境变量复现。keystore 固定不可更换。

## ☕ 支持独立开发

如果你觉得我的项目对你有帮助，
欢迎请我喝杯咖啡，支持后续开发。

[❤️ 支持我的开发工作 https://afdian.com/a/chrisliu666](https://afdian.com/a/chrisliu666)


