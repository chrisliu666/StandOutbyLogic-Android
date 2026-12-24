# AGENTS.md

本文件为 Codex 和其他编码代理在本仓库中工作的说明。后续协作、实现和优化默认使用中文记录。

## 当前项目状态

本仓库用于开发一个浏览器端数独网页小游戏，目前已经完成第一版静态网页实现，可通过本地 HTTP 服务运行。

2026-10-30 补充：项目主实现已转为 Android 原生应用（Kotlin + 自定义 View + XML）。后续改动以 Android 版为准，Web / Electron 版保留为历史实现，源文件不删除。

项目中文名：独数一帜

项目英文名：`Stand Out by Logic`

## 当前实现文件

- `index.html`：页面结构、棋盘、控制区、看板娘、对局记录。
- `styles.css`：清新古典风格、萌化二次元视觉、棋盘和按钮样式。
- `app.js`：数独题目加载、种子码、鼠标交互、确认、提示、失败、记录等核心逻辑。
- `assets/mascot-reference.svg`：基于用户提供图片风格制作的 Ada 头像资源。
- `dev-server.js`：本地静态开发服务器，默认端口 `5188`。
- `start-dev-server.cmd`：Windows 启动脚本，支持可选端口参数。
- `stop-dev-server.cmd`：Windows 关闭脚本，按端口结束本地服务。
- `start-dev-server.ps1`：PowerShell 启动脚本。

## 当前产品需求

实现一个数独网页小游戏，要求：

- 题库采用联网加载公开数独题库的方式。
- 题库需要支持难度分级。
- 选定题库后，需要记录题库来源、授权信息和更新方式。
- UI 风格清新、古典、耐看。
- 在清新古典的基础上加入适度萌化和二次元交互特效。
- 看板娘名字为 `Ada`，头像使用用户提供图片风格的图片资源，用于反馈、陪伴和氛围营造，但不能抢占棋盘主体。
- 重点打磨鼠标交互。
- 当前优先适配电脑端鼠标操作，移动端不是第一优先级。
- 使用清晰的 `9x9` 数独棋盘，并明显区分每个 `3x3` 宫。

## 当前已确认构想

- 题库方式：联网加载公开数独题库。
- 难度设置：需要分级。
- 二次元表现：需要看板娘。
- 数据保存：对局记录保存在当前浏览器本地。
- 设备优先级：以电脑端鼠标操作为主。

## 当前 UI 控件要求

界面必须提供以下按钮：

- 新题目：切换到一道新的数独题。
- 确认：提交当前选中格子的临时数字，并和该格子的正确答案对比。
- 撤销：撤回上一步玩家操作。
- 恢复：恢复被撤销的玩家操作。
- 重置：清空当前题目的玩家填写内容，回到初始题面。
- 撤销重置：在执行重置后，允许恢复重置前的玩家填写状态。
- 提示：系统直接填入并显示当前格子或指定格子的正确数字。
- 一键完成：直接填入所有正确答案，并按成功通关结算。
- 再来一局：在失败后出现，用于快速开始一局新游戏。
- 数字状态：显示 `1` 到 `9` 每个数字是否已经填满。

按钮需要清晰、易点击，视觉上与“清新、古典、萌化、二次元”的方向一致。

## 当前页面操作说明

- 页面需要提供清晰、简洁的操作说明区域。
- 操作说明应覆盖左键单击、右键单击、滚轮、双击、长按、右键长按、确认、提示等核心玩法。
- 操作说明应放在不干扰棋盘的位置，优先作为右侧控制面板中的紧凑说明卡。
- 操作说明文案要短，便于玩家快速扫读。

## 当前特效要求

- 数字变化、高亮相同数字、撤销、恢复、重置、新题目切换时，可以加入轻量动效。
- 动效风格偏萌化、二次元，例如柔和弹跳、星光、小贴纸感装饰、轻微闪光或角色化反馈。
- 特效必须克制，不能遮挡棋盘数字，不能干扰连续操作。
- 特效需要保持性能稳定，避免长时间动画或大量粒子。
- 如后续加入角色或看板娘元素，应服务于操作反馈和氛围，不应抢占棋盘主体。

## 当前交互规则

棋盘格必须支持以下鼠标交互：

- 鼠标双击：将当前格子填入 `1`。
- 鼠标左键单击：选中当前格子；如果格子已有数字，则高亮所有相同数字。
- 鼠标右键单击：当前格子数字 `-1`。
- 鼠标滚轮上滚：当前格子数字 `+1`。
- 鼠标滚轮下滚：当前格子数字 `-1`。
- 鼠标长按：清除当前格子。
- 鼠标右键长按：确认当前格子的临时数字。
- 鼠标单击某个格子：高亮显示所有相同数字。

内部使用 `0` 表示空格。普通游戏界面中，`0` 应显示为空白。

数字变化范围为 `0` 到 `9`。如果实现时需要在“边界截断”和“循环切换”之间选择，优先使用循环切换，因为它更符合连续点击和滚轮输入习惯。

鼠标单击某个数字后，所有相同数字不仅要背景高亮，数字本身颜色也必须发生明显变化。

当前选中格子的同一行、同一列、同一九宫需要使用和主界面明显不同的颜色高亮，避免颜色过浅。

需要阻止与玩法冲突的浏览器默认行为：

- 在棋盘格上右键时，阻止浏览器默认右键菜单。
- 在棋盘格上使用滚轮改数字时，阻止页面滚动。

题目给定数字需要和玩家填写数字有明显区分，并默认防止误改，除非后续增加明确的编辑模式。

## 当前确认与失败机制

- 玩家通过鼠标调整出的数字默认为临时数字。
- 点击“确认”按钮时，校验当前选中格子的临时数字。
- 对格子执行鼠标右键长按时，也校验该格子的临时数字。
- 校验时，将玩家临时数字和该格子的正确答案进行对比。
- 如果数字正确，该格通过并固定为已确认状态。
- 已确认正确的格子固定后，颜色应改为和题面给定数字一致。
- 如果数字错误，错误次数 `-1`。
- 每局共有 `3` 次错误机会。
- 错误次数扣完后，本局游戏失败。
- 游戏失败后，需要显示“再来一局”按钮。
- 已确认正确的格子、临时数字、题目给定数字、系统提示数字需要有明确视觉区分。
- 题目给定数字不消耗确认次数，也不参与玩家错误判定。

## 当前结算与对局记录

- 游戏需要记录每局结果。
- 成功通关时，记录成功状态、通关用时和种子码。
- 失败时，记录失败状态、失败用时和种子码。
- 对局记录需要在界面中可查看。
- 对局记录保存在当前浏览器本地。
- 对局记录中的种子码应方便玩家复制或重新输入，以便复现该局。
- 用时从本局开始后计时，到成功通关或失败时停止。
- 使用“再来一局”开始新游戏时，应生成并记录新的对局。

## 当前提示机制

- 每局提供 `3` 次提示机会。
- 使用提示时，系统直接填入并显示目标格子的正确数字。
- 被提示填入的格子应标记为系统提示数字，并区别于题目给定数字和玩家确认数字。
- 系统提示数字的颜色需要清晰、正确，不能和临时数字或高亮状态混淆。
- 提示次数用完后，应禁用或明确标识“提示”不可用。

## 当前种子码机制

- 每局随机生成一个种子码。
- 种子码需要在界面中展示，方便玩家记录或分享。
- 用户可以手动输入种子码，重复进入同一局游戏。
- 同一种子码应稳定复现相同题目、初始盘面和答案。
- 新题目按钮默认生成新的随机种子码；如果用户输入种子码，则按输入种子码加载对应题目。

## 当前题库与难度

- 题库采用联网加载公开数独题库的方式。
- 题库需要支持难度分级。
- 界面需要允许玩家选择难度。
- 难度至少需要覆盖基础分级；具体命名可在实现时确定，例如简单、普通、困难、专家。
- 题库来源、授权信息、接口或数据格式、失败兜底策略需要在实现后补充到文档。

## 当前题库来源与兜底策略

- 当前联网题库接口：Dosuku API，`https://sudoku-api.vercel.app/api/dosuku`。
- 当前接口返回题面和答案，项目使用返回数据生成本局题目。
- 新随机局会优先联网获取题目，并用本局种子码保存到当前浏览器本地，便于复现。
- 用户手动输入未保存过的种子码时，使用项目内置的确定性数独生成逻辑生成同一局，保证种子码可复现。
- 当联网题库不可用时，自动使用项目内置确定性数独生成逻辑作为兜底。
- 当前难度通过挖空数量控制：简单、普通、困难、专家。

## 当前桌面版（Electron 单机版）

- 2026-08-17 起新增桌面单机版，打包为 Windows 可执行文件（exe），不依赖浏览器。
- 桌面版采用 Electron 打包，使用 `electron-builder` 的 `portable` 目标产出单个便携 exe。
- 桌面版为完全离线单机模式：不再联网加载 Dosuku 题库，所有题目由内置确定性数独生成逻辑生成，按种子码稳定复现。
- `app.js` 为桌面版与浏览器开发版共用代码；浏览器开发版（dev-server 模式）题库来源同步改为内置确定性生成，不再联网。
- 对局记录、种子码、难度、交互玩法与浏览器版一致，数据保存在本地（Electron 的 userData 目录）。

## 当前开发命令

当前是无需构建工具的静态网页项目。

推荐本地运行命令：

```bash
node dev-server.js 5188
```

Windows 可双击运行：

```text
start-dev-server.cmd
```

也可以指定端口：

```text
start-dev-server.cmd 5188
```

关闭服务：

```text
stop-dev-server.cmd
```

关闭指定端口服务：

```text
stop-dev-server.cmd 5188
```

访问：

```text
http://127.0.0.1:5188/
```

当前检查命令：

```bash
node --check app.js
```

### 桌面版构建（Electron 单机版）

```bash
npm install          # 首次安装依赖
npm run start        # 开发预览，打开窗口游玩
npm run dist         # 打包单个便携 exe
```

产物在 `dist/独数一帜.exe`，双击运行，无需浏览器。

桌面版相关文件：`package.json`、`electron-main.js`。桌面版完全离线，题库使用内置确定性生成逻辑。

## 文档维护规则

- 后续每一次优化、需求调整、交互调整或实现约定，都必须同步修改 `README.md` 和 `AGENTS.md`。
- 文档优先使用中文。
- 已经写入的旧版本内容不要删除；新增内容通过新章节、版本记录或补充说明追加。
- 如果旧版历史内容与当前中文规则冲突，以当前中文规则为准。
- 如果代码实现和文档不一致，应先更新文档，再调整代码。

## 键盘导航（2026-10-20 补充）

- 焦点在棋盘上时，方向键按上下左右移动当前选中格，边界处不越界；移动后选中格同步获得焦点。
- 选中格位于最右列时按 `ArrowRight` 直接进入右侧控制面板，聚焦面板第一个按钮；面板中按 `ArrowLeft` 且左侧没有可移动按钮时回到棋盘选中格。
- 按 `T` 使用一次提示，效果与点击“提示”按钮一致。
- 尚未选中任何格子时，第一次按方向键从棋盘中心格开始。
- 焦点在右侧控制面板按钮上时，方向键按屏幕位置移动到相邻按钮（上/下/左/右就近选择）。
- 焦点在数字状态栏时，左右键切换数字项，`1` 到 `9` 直接填入选中格。
- `Enter` 在棋盘格上确认当前格；在按钮上触发按钮自身的点击（新题目、确认、清除、提示、撤销等）。
- `Esc` 把焦点从任意位置移回棋盘当前选中格，便于纯键盘操作往返。
- 方向键、数字键、`Enter`、`Delete`、`Backspace`、`Esc` 在种子码输入框和难度下拉框中不拦截。

## 键盘快捷键与清除按钮（2026-10-20 补充）

- 键盘 `Delete` 或 `Backspace`：清除当前选中格。
- 键盘 `Enter`：确认当前选中格的临时数字，效果与点击“确认”按钮一致。
- 右侧操作区在“确认”按钮右边新增“清除”按钮，点击清除当前选中格。
- 清除操作要求当前有选中格且该格可编辑；未选中时提示“请先选择一个格子”，题面、已确认、提示格提示“该格不可修改”。
- 清除操作会进入撤销栈，可用“撤销”恢复。
- 焦点在按钮上时按 `Enter` 交给按钮自身处理（例如在“新题目”按钮上按 `Enter` 仍触发新题目）；焦点在输入框、下拉框时不拦截键盘。

## 数字输入方式（2026-10-20 补充）

- 数字状态栏：`1` 到 `9` 的数字项可点击，点击后把该数字填入当前选中格。
- 键盘输入：按下主键盘或小键盘的 `1` 到 `9`，把该数字填入当前选中格。
- 两种方式都要求当前有选中格且该格可编辑；未选中时用弹层提示“请先选择一个格子”，题面、已确认、提示格不可修改。
- 在种子码输入框、难度下拉框中输入时不触发棋盘键盘输入。
- 新填入的数字仍是临时数字，需要“确认”或右键长按校验。

## 计时暂停（2026-10-20 补充）

- 网页版标签页切到后台、窗口被隐藏时，计时暂停；回到前台后从暂停处继续。
- 桌面版最小化窗口时遵循同一规则：最小化期间不计入通关用时。
- 暂停基于浏览器 `visibilitychange` 事件与 `document.hidden` 实现，暂停期间不累加用时。

## 题目唯一解与种子缓存（2026-10-20 补充）

- 挖空生成题目时，每挖一格都使用回溯求解器校验是否仍有唯一解；只在唯一解保留时确认挖空。
- 目标挖空数量：简单 `36`、普通 `44`、困难 `52`、专家 `58`。单次顺序挖空未达目标时，最多更换 3 次挖空顺序重试并取挖空最多的一次；专家难度极少数情况下会略少于 `58` 格。
- 种子缓存（`localStorage` 中的 `stand-out-by-logic.seeds`）最多保留 `60` 条，按最近使用时间淘汰最旧记录；写入超出存储配额时，先淘汰一半再重试，仍失败则清空缓存。
- 载入已保存的种子码时，采用该种子保存时的难度，并同步右侧难度选择器，避免对局记录标记错误难度。
- 对局进行中点击“重置”只清空玩家填数，保留错误次数与提示次数，计时继续。
- 对局结束后点击“重置”视为重新开始：恢复错误次数与提示次数，隐藏“再来一局”，并重新计时。“撤销重置”会连同结束状态与计时起点一起恢复。

## 棋盘数字对齐（2026-10-22 补充）

- 棋盘数字继续使用 Georgia，不更换字体。
- Georgia 默认渲染旧式数字（old-style figures）：`1`、`2` 只有小写字母高度，`3`、`4`、`5`、`7`、`9` 带下伸部，`6`、`8` 带上伸部，因此视觉上大小不一且未垂直居中。
- 渲染时把每个数字包进 `<span class="digit d1">` 到 `<span class="digit d9">`，按数字分别做垂直位移：`3`、`4`、`9` 上移 `0.168em`，`5`、`7` 上移 `0.18em`，`6`、`8` 上移 `0.005em`，`1`、`2` 上移 `0.105em`。
- `1`、`2` 额外加 `scaleY(1.333)`，把旧式数字的 x 高度拉伸到与其他数字一致，宽度不变。
- 位移使用 `em`，随棋盘字号（`clamp(24px, 5.2vw, 44px)`）等比缩放。
- 棋盘行高固定为 `grid-template-rows: repeat(9, 1fr)`，九行等分，避免边框宽度造成格高不一致。

## 操作说明卡片（2026-10-22 补充）

- 右侧“操作说明”改为可折叠卡片：标题栏常驻，点击标题栏展开或收起内容，箭头随状态旋转。
- 默认收起；仅首次打开网页或首次启动桌面版时自动展开一次，之后保持收起。
- 是否已自动展开记录在 `localStorage` 的 `stand-out-by-logic.guideSeen`。
- 展开/收起使用 `grid-template-rows: 1fr → 0fr` 过渡；收起时内容设置 `aria-hidden="true"` 与 `inert`，避免焦点进入。
- 标题栏是按钮，可用鼠标点击，也可用 `Enter`、空格或方向键聚焦后操作。

## 种子码行可见性（2026-10-22 补充）

- 问题：双栏布局下页面固定 `100vh` 且禁止滚动；棋盘每格是 `<button>`，继承全局 `min-height: 38px`，九行最小高度约 `456px`，棋盘高度无法随宽度缩小，把下方“种子码”输入行挤出可视区域。
- 修复：棋盘行改为 `repeat(9, minmax(0, 1fr))`，格子重置 `min-width: 0; min-height: 0`，棋盘始终保持 `1:1`。
- 数字字号由视口宽度改为棋盘容器单位 `clamp(14px, 6.8cqw, 44px)`，随棋盘实际宽度缩放；棋盘声明 `container-type: inline-size`。
- 常见视口（`1366×657`、`1280×600`、`1100×700`、`1024×640`）下种子码行均完整可见。
- 极矮窗口（高度小于 `480px` 且宽度大于 `1020px`）改为整页纵向滚动，棋盘固定 `360px` 宽，种子码可通过滚动访问。
- 窄屏（`≤1020px`）仍为单栏整页滚动，种子码位于棋盘与数字状态下方。

## 变更记录

### 2026-12-11

- 修复解盘结构性重复：旧生成器用固定基底盘 + 数字重映射 + 带内行列洗牌构造解盘，这组对称变换保留了基底盘的“相邻九宫格行/列三数成组重复”结构——实证 200/200 个种子命中：每对水平相邻九宫格共享同一套行三数集合，每对垂直相邻九宫格共享同一套列三数集合（专家难度挖空最多，规律最显眼，实际所有难度均存在）。
- 解盘生成改为随机候选顺序回溯填满（`fillSolution` / `fillFrom` / `canPlace`），挖空逻辑不变；Android `SudokuGenerator.kt` 与 Web `app.js` 同步修改，双端同种子仍出同题。
- 注意：生成算法变更后，旧种子码会解出与历史不同的题面（种子稳定性以新算法为准）。已存入本地种子缓存的题面/答案不受影响（缓存直接回放）。
- 新增回归测试 `SudokuGeneratorTest.solutionDoesNotRepeatTripleGroupsAcrossNeighborBoxes`：30 个种子断言解盘不再出现相邻九宫格三数重复结构。

### 2026-11-17

- 时钟拆分：`GameController` 新增 `wallClock`（墙钟）。`clock` 只用于计时与暂停恢复（单调时钟），`Record.atMillis` 与种子 `savedAt`/`lastUsedAt` 一律用 `wallClock`。禁止再用单调时钟写对局记录时间。
- 线程模型：`startGame` 拆为 `prepareGame`（只读 `seedStore`、只调生成器、不改 `GameState`，允许后台线程）与 `applyGame`（主线程落地状态并持久化）；`startGame` 仅为两者同步组合，供测试使用。禁止在后台线程直接改 `GameState`。
- 触摸坐标统一用窗口坐标（`MotionEvent.x/y` + `getGlobalVisibleRect`），禁止混用 `rawX/rawY`。
- 时长格式：满 1 小时显示 `H:MM:SS`，否则 `MM:SS`。
- `completedDigits` 在撤销/恢复/清除/重置时整体重算（`recomputeCompletedDigits`），不得只增不减。
- 通关/失败后 Ada 文案锁定（`frozenAdaText`），对局结束后的任何交互都不得改写该文案，只有开始新对局才解除。
- 新增单测：墙钟记录时间、`prepareGame` 不修改状态、撤销/恢复重算完成数字。

### 2026-10-30

- 新增 Android 原生版（Kotlin + 自定义 View + XML，零第三方运行时依赖），完整移植临时数字/确认两步机制、3 次错误、3 次提示、唯一解生成、种子码、撤销/恢复、重置/撤销重置、计时暂停与对局记录。
- 新增移动端竖屏布局：顶部状态区 + 右侧汉堡抽屉（难度 / 更多操作 / 对局记录）、棋盘撑满宽度、数字 1-9 进度、数字键盘、确认/清除/提示大按钮。
- 新增触控手势：单击选中、上下滑动 ±1、双击确认、长按清除、点棋盘外取消选中；双击判定不延迟单击选中。
- 新增 5 类震动反馈：选中 Tick、改数 Click、确认成功重震、确认失败双脉冲、数字 1-9 填满的长震动 + 棋盘边框闪光。
- 新增 GitHub Actions 构建：JDK 17 + Android SDK 34，先跑单元测试再产出 `app-debug.apk`，打 `v*` 标签时创建 Release。
- 新增单元测试：求解器唯一解/无解判定、生成器同种子同题与挖空校验、控制器错误上限/提示上限/撤销重做/重置语义/计时暂停。
- Web / Electron 文件保留为历史实现，不参与 Android 构建。
- 修复 CI：`android-actions/setup-android@v3` 在新版 cmdline-tools 上安装已被移除的 `tools` 包导致失败，改为使用 runner 预装的 Android SDK 并直接安装 `platforms;android-34`、`build-tools;34.0.0`；`actions/setup-java` 升级到 v5。不要再把 `android-actions/setup-android` 加回工作流。
- 仓库已推送到 GitHub（`chrisliu666/StandOutbyLogic-Android`），首次推送需 `workflow` OAuth 权限。
- 继续修 CI：runner 的 `sdkmanager` 不在 PATH，改为在 `ANDROID_SDK_ROOT` / `ANDROID_HOME` 下解析 `cmdline-tools/*/bin/sdkmanager` 绝对路径后再安装平台包。改动工作流后必须实际看一次 run 结果。
- 提示等消息改为与 Web 版一致的居中浮层弹窗（`toastCard`，淡入缩放 + 自动淡出，不拦截触摸），不再使用系统 Toast。
- 补强震动：确认正确改为 Vibrator 满振幅重震为主，保证各机型都有反馈；提示填入正确答案新增中等振幅单次脉冲；选中/改数在系统触感不可用时回退到短震。
- 确认正确（含双击确认）也弹出「正确」提示，由 `GameController` 在 `ConfirmCorrect` 后发出 `Message("正确")`，与 Web 版一致。
- 浮层提示改为无底色文字 + 浅米色光晕，位置移到棋盘中央，显示时长缩短到 1 秒。
- 修复部分机型确认正确无震动：振幅数组波形在部分设备上被忽略，改为默认强度单次震动 + 系统触感；确认错误/提示/填满同样改用默认强度实现。
- 抽屉「更多操作」改为常驻展开（移除折叠开关）；状态区与棋盘之间新增右对齐「新题目」按钮，有进度时点击先确认。
- 再次加强确认正确震动：80ms，逐级回退（默认振幅 → 最大振幅 → 旧版接口），日志 TAG 为 `SudokuHaptics`。
- 浮层恢复圆角底框、50% 不透明度；Ada 行/键盘/主操作紧贴棋盘，数字状态行置底。
- 确认正确改用与确认错误相同的双脉冲波形；「新题目」按钮改为左上角。
- Ada 行字号提升到 13sp；开局显示「单击数字临时填入，双击直接填入并确认！」，通关/失败文案保持原版。
- 汉堡 `≡` 按钮移到「新题目」下方，状态区计时/错误/提示靠右上排列。
- 数字状态行改为高亮数字（`GameController.highlightDigit`，再次点击取消），数字键盘新增双击「填入并确认」。
- 浮层底色恢复不透明（透明度 0%），保留圆角与描边。
- 「再来一局」通关与失败结束后都显示（此前仅失败）。
- 抽屉新增「振动」开关（持久化，默认开），复制种子按钮缩小。
- 震动恢复分类手感（选中 Tick、改数 Click、提示单次、确认双脉冲），振动开关保留；数字填满改用确认双脉冲，边框闪光保留。
- 已确认格子重复双击不再触发确认与「正确」提示。
- 构建改为正式 release 签名（keystore 经 Secrets 还原），产物 `app-release.apk`；修复覆盖安装「签名不一致」。
- Ada 行文案改回 Web 原版（`app.js` 的 `mascotLines`）：good「答案正确，逻辑闪闪发光。」、bad「这个数字不对，再观察一下宫和列。」、hint「提示已经填好啦，继续保持节奏。」、win「通关成功，今天的推理也很漂亮。」、fail「这局失败了，换个种子重新来过。」。不得再自行改写这些文案。

### 2026-10-22

- 修复棋盘数字大小不一、未居中：Georgia 旧式数字按数字分别垂直位移，`1`、`2` 纵向拉伸到统一高度，字体保持 Georgia；棋盘九行改为等分。
- 操作说明改为可折叠卡片，默认收起，仅首次访问时自动展开。
- 修复网页版矮窗口下种子码输入行被挤出可视区域：棋盘改为可收缩等分行、格子取消按钮最小高度、数字字号改用棋盘容器单位，极矮窗口允许整页滚动。

### 2026-10-20

- 题目生成加入唯一解校验：挖空时用 MRV 位掩码回溯求解器验证解数，只保留唯一解的挖空；未达目标挖空数时最多重试 3 种挖空顺序。新增 `countSolutions`、`searchSolutions`、`createPuzzleWithUniqueSolution`。
- 修复重置可无限刷新提示与错误次数：对局进行中重置不再恢复提示与错误次数，计时继续；仅对局结束后重置才恢复并重新计时。
- 修复载入已保存种子时难度标签不一致：现在采用种子保存时的难度并同步难度选择器。
- 种子缓存加入上限：最多保留 `60` 条，按最近使用时间淘汰；写入配额不足时减半重试，仍失败则清空缓存。种子条目新增 `savedAt`、`lastUsedAt` 字段。
- 修复图例与实际颜色不符：合并“题面 / 已确认”图例项，与实际格子样式一致。
- 修复 `dev-server.js` 路径越界校验：改用 `path.relative` 判断，避免 `startsWith` 前缀误判。
- 新增计时暂停：页面隐藏（网页版切后台、桌面版最小化）时冻结计时，回到前台后继续。
- 提示弹层（toast）宽度改为随文字自适应，文字与弹层内容居中，取消固定最小宽度。
- 新增两种数字输入方式：点击数字状态栏 `1` 到 `9`，或按键盘数字键 `1` 到 `9`，填入当前选中格。数字状态项改为按钮并加入悬停/按下反馈；操作说明同步补充。
- 新增键盘 `Delete` / `Backspace` 清除当前格、`Enter` 确认当前格；新增“清除”按钮，位于“确认”按钮右侧。操作说明同步补充。
- 新增全键盘导航：方向键移动棋盘选中格与右侧控制面板按钮焦点，数字状态栏左右切换，`Esc` 焦点回到棋盘；`Enter` 在格子上确认、在按钮上点击。新增 `moveBoardSelection`、`moveControlPanelFocus`、`moveNumberBarFocus`、`focusSelectedCell`。操作说明同步补充。
- 棋盘最右列按右方向键直接进入右侧控制面板；面板左侧无按钮时左方向键回到棋盘。新增 `T` 键使用提示。操作说明同步补充。
- 提示弹窗提升到棋盘和选中格之上，避免被填入的数字遮挡。

## 提示弹窗层级（2026-10-20 补充）

- 提示弹窗使用 `z-index: 1000`，确保始终位于棋盘、选中格和数字之上。
- 选中格使用 `z-index: 2`，只用于高于普通格子；不得高于提示弹窗。

### 2026-08-17

- 调整页面布局：页面改为视口高度自适应，`body` 禁止滚动，棋盘大小随窗口高度缩放（`calc(100vh - 300px)` 上限 680px），右侧面板改用 flex 布局，操作说明与对局记录在空间不足时内部滚动。桌面版窗口打开后整页全部显示，无页面滚动条。
- 提示弹层（toast）位置改为屏幕垂直居中，不再贴近底部。
- 修复一键完成后无法重置：`resetGame` 原在 `state.ended` 时直接返回。现允许在对局结束后重置，恢复初始题面、错误与提示次数，并重新开始计时。
- 右侧控制面板改为整体滚动：移除操作说明与对局记录各自的内部小滚动条，整个右侧面板作为一个统一滚动区域（面板级 `overflow-y: auto`），种子/记录等长内容通过面板整体拉条查看。
- 修复桌面版打包：`scripts/after-pack.js` 中 `patchExe` 未 `await`，导致 `rcedit` 仍在写入 exe 时 7za 压缩步骤就已开始，exe 被占用而跳过，产物残缺（约 22MB、无法启动）。改为 `await patchExe` 后，产物完整（约 74MB），且 `scripts/rename-output.js` 增加产物体积校验，低于 50MB 时构建直接报错。
- 桌面版窗口默认尺寸改为 `1180x900`。
- 新增桌面单机版：Electron 打包为单个便携 exe，不依赖浏览器。
- 新增 `package.json`、`electron-main.js`，使用 `electron-builder` `portable` 目标构建。
- 桌面版改为完全离线：取消联网加载 Dosuku 题库，题目全部由内置确定性数独生成逻辑生成，种子码可稳定复现。
- 移除 `app.js` 中的联网题库代码（`fetchOnlineGame`、`normalizeDifficulty`、`flattenGrid`），`startGame` 改为同步逻辑。
- 浏览器开发版题库来源同步改为内置确定性生成（共享 `app.js`），不再联网。
- 对局记录、种子码、难度、交互玩法保持不变，数据仍保存在本地。

### 2026-04-29

- 新增 `1` 到 `9` 的数字状态标识，显示每个数字是否填满。
- 修改鼠标逻辑：左键单击空白格只选中，左键双击才填入 `1`。
- 修正系统提示数字的 UI 颜色。
- 数字确认正确后，固定格子的颜色改为和题面数字一致。
- 增加“一键完成”按钮，直接填入所有正确答案并按成功通关结算。
- 将同一行、同一列、同一九宫的关联高亮改为更明显的青蓝色。
- 移除 CSS 绘制的看板娘头像，改为使用基于用户提供图片风格制作的本地头像资源。
- 调整页面 UI，在右侧控制面板加入“操作说明”区域。
- 高亮相同数字时，所有相同数字的数字颜色也需要明显变化。
- 看板娘名字改为 `Ada`，并优化为更精致的二次元头像。
- 创建第一版静态网页项目：`index.html`、`styles.css`、`app.js`。
- 实现数独棋盘、鼠标填数、右键短按减一、右键长按确认、长按清除、滚轮改数、双击填入 `1`。
- 实现确认校验、三次错误失败、三次提示、失败后再来一局、撤销、恢复、重置、撤销重置。
- 实现种子码、本地对局记录、联网题库加载和本地确定性兜底题目。
- 将本地开发端口改为 `5188`，避免和其他服务的 `5173` 冲突。
- 增加 `dev-server.js`、`start-dev-server.cmd`、`start-dev-server.ps1`，用于稳定启动本地服务。
- 增加 `stop-dev-server.cmd`，用于按端口关闭本地服务。
- 增加当前开发运行方式、Windows 本地运行方式和语法检查命令。
- 确认题库采用联网加载公开题库，并需要难度分级。
- 确认二次元表现需要看板娘。
- 确认对局记录保存在当前浏览器本地。
- 确认当前优先适配电脑端鼠标操作。
- 增加失败后的“再来一局”按钮。
- 增加对局记录要求：记录成功用时、失败用时和种子码。
- 增加“确认”按钮，玩家鼠标操作填写的数字默认为临时数字，确认后才和正确答案对比。
- 增加鼠标右键长按确认当前格子的交互。
- 增加错误次数机制：每局 `3` 次错误机会，扣完失败。
- 增加每局 `3` 次提示机会，提示会直接填入并显示正确数字。
- 增加种子码机制：每局随机生成种子码，用户可输入种子码复现同一局游戏。
- 更新 UI 要求：增加“新题目、撤销、恢复、重置、撤销重置”按钮。
- 增加萌化和二次元交互特效要求，强调特效不能影响棋盘可读性和操作效率。
- 确定项目中文名为“独数一帜”，英文名为 `Stand Out by Logic`。
- 增加中文当前规则。
- 将当前生效交互规则修正为：鼠标双击格子时填入 `1`，不是 `0`。
- 保留下方英文初版作为历史内容。

## Android 原生版（2026-10-30 补充）

自 2026-10-30 起，项目主实现为 Android 原生应用。后续开发、修复与优化默认改 Android 版；Web / Electron 版仅作为历史参考，不得在未说明的情况下删除其文件。

### 技术约定

- Kotlin + 自定义 View + XML；禁止引入 Jetpack Compose 或第三方运行时依赖；仅允许 `testImplementation("junit:junit:4.13.2")`。
- 包名 `com.standoutbylogic.sudoku`，应用名「独数一帜」，竖屏锁定，`minSdk 26` / `targetSdk 34` / `compileSdk 34`，JVM target 17。
- 游戏规则不得更改：临时数字 → 确认的两步机制、3 次错误、3 次提示、唯一解、种子码、撤销/恢复、重置与撤销重置、计时暂停、对局记录上限 20 条、种子缓存上限 60 条。
- 规则实现以 `game/GameController.kt` 为唯一入口；`GameController` 不依赖 Android API，便于单元测试。新增规则必须补充测试。
- 题目生成在后台线程执行，不得在主线程调用 `SudokuGenerator.create`。后台线程只能调用 `GameController.prepareGame`（纯生成），状态修改必须回到主线程用 `applyGame`。
- 计时与记录时间分离：`clock` 为单调时钟（计时/暂停），`wallClock` 为墙钟（对局记录、种子时间戳）。
- 持久化只写 `SharedPreferences` 文件 `stand_out_by_logic`；写入失败沿用“减半重试 → 清空”的降级策略。

### 工程结构

```
app/src/main/java/com/standoutbylogic/sudoku/
  MainActivity.kt
  game/SudokuModels.kt / SudokuSolver.kt / SudokuGenerator.kt / GameController.kt / PrefsStore.kt
  ui/SudokuBoardView.kt / NumberProgressView.kt / DrawerController.kt / Haptics.kt
app/src/test/java/com/standoutbylogic/sudoku/  （求解器/生成器/控制器单测）
.github/workflows/build-apk.yml
```

### 界面与交互约定

- 布局自上而下：状态区（标题左对齐，计时、错误、提示靠右）→ 左上角竖排「新题目」+ `≡`（`≡` 在新题目下方）→ 棋盘 → Ada 单行文案（13sp，开局显示键位提示）→ 数字键盘（单击临时填入、双击填入并确认）→ 确认/清除/提示 → 数字状态 1-9（置底，单击只高亮数字、不填数）；其余元素收进右侧抽屉。
- 抽屉只放难度、「更多操作」（常驻展开，不折叠）和对局记录；除「新题目」外不要再向主界面堆叠按钮。「复制种子」与「振动」开关同行，复制按钮为缩小版。
- 「新题目」在有进度时必须先确认；抽屉内同名按钮共用同一确认逻辑。
- 手势：单击立即选中并高亮同行列宫与相同数字；上下滑动 ±1（0/9 循环）；双击确认；长按清除；点棋盘外空白取消选中。不要在单击选中上引入延迟。
- 震动 6 类：选中 Tick、改数 Click、提示填入中等脉冲、确认成功重震、确认失败双脉冲、数字 1-9 填满长震动 + 边框闪光。新增震动不得滥用重震。
- 震动分类：选中 Tick、改数 Click、提示单次脉冲、确认正确/错误双脉冲 `[0,40,65,40]`（`Haptics.DOUBLE_PULSE`）。数字填满复用确认双脉冲，只额外保留棋盘边框闪光，不再使用振幅数组长震动。优先使用默认强度时序波形——部分机型忽略单次默认振幅，会“调用成功但无震动”。
- 振动必须受设置开关控制（`Haptics.enabled`），关闭后连系统 `performHapticFeedback` 也不得触发；开关状态存入 `PrefsStore`，默认开启。
- 消息提示使用 `toastCard` 浮层（对应 Web 版 `.toast`：确认正确、提示、错误等都要弹），不要使用系统 `Toast`；浮层为不透明纸色圆角框，显示在棋盘中央，约 1 秒后自动淡出，不拦截触摸，层级高于抽屉。
- 视觉保持极简、克制，不添加花哨特效；屏幕空间优先让给棋盘。

### 构建与验证

- 本机没有 Android SDK / JDK 17，禁止声称本地已编译通过；构建结果以 GitHub Actions 为准。
- 工作流 `.github/workflows/build-apk.yml`：JDK 17 → Android SDK 34 → `./gradlew test` → 还原 release keystore → `./gradlew assembleRelease` → 上传 `standoutbylogic-release-apk`；`v*` 标签创建 Release。
- 签名固定为 release：Secrets 为 `RELEASE_KEYSTORE_BASE64`、`RELEASE_STORE_PASSWORD`、`RELEASE_KEY_PASSWORD`，alias `standoutbylogic`；本地可通过 `RELEASE_KEYSTORE_FILE` 等环境变量复现。keystore 绝不可更换（换 key 会导致已装用户无法覆盖升级），离线备份在仓库外 `G:\个人文件\claude\sudoku-release-signing\`。
- 工程已推送到 `https://github.com/chrisliu666/StandOutbyLogic-Android`（`main` 分支）；推送即触发构建，改动后确认对应 run 成功再报告完成。
- 改动后至少做静态检查：XML 可解析、资源引用存在、Kotlin 文件逐行自查 API 级别（minSdk 26）。

### 文档要求

- 每次 Android 改动仍须同步更新 `README.md` 与 `AGENTS.md`，中文记录，旧内容不删。
- Web / Electron 的旧文档保留；Android 章节为当前有效实现的说明。

## 历史原文：英文初版

# AGENTS.md

This file provides guidance for Codex and other coding agents working in this repository.

## Project Status

This repository is for a browser-based Sudoku mini game. It is currently in the requirements and documentation stage.

## Product Requirements

Build a Sudoku web game with:

- A puzzle library sourced from publicly available online Sudoku puzzle data.
- Documentation of the selected puzzle source, license, and update process once chosen.
- A fresh and classical UI style.
- Strong focus on direct mouse interaction.
- A clear 9x9 board with visually separated 3x3 boxes.

## Interaction Requirements

Board cells must support these mouse interactions:

- Double-click sets the cell value to `0`.
- Left-click increases the cell value by `1`.
- Right-click decreases the cell value by `1`.
- Mouse wheel up increases the cell value by `1`.
- Mouse wheel down decreases the cell value by `1`.
- Long press clears the cell.
- Single click highlights all cells with the same number.

Use `0` as the internal empty-cell value. Display `0` as an empty cell in the normal game UI.

Keep value changes bounded or cycled within `0` through `9`. If choosing between clamping and cycling during implementation, prefer cycling because it matches repeated click and wheel input.

Prevent browser default behavior where it conflicts with gameplay:

- Disable the context menu on Sudoku board cells for right-click decrement.
- Prevent page scrolling while wheel input is changing a board cell.

Given puzzle clues should be visually distinct and protected from accidental edits unless a deliberate edit mode is added.

## Working Guidelines

- Read existing files before making changes.
- Keep edits focused on the user's request.
- Do not remove or overwrite user changes unless explicitly asked.
- Prefer clear names and simple project structure.
- Add tests or verification steps when behavior is introduced.
- Preserve the documented interaction model unless the user explicitly changes it.

## Commands

No project-specific commands are defined yet.

When build, test, or development commands are added, document them here and in `README.md`.
