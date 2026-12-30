## 本版本说明

本仓库是 [Mercury000/xiaoaiisland](https://github.com/Mercury000/xiaoaiisland) 的独立维护分支，在保留上游课程表超级岛功能的基础上，新增按节次提醒与阶段显示控制，并使用 **Miuix 0.9.4** 全量重构设置界面。

### 相较上游的新增与改进


| 项目 | 上游行为 | 本分支新增或改进 |
|------|----------|------------------|
| 按起始节次设置课前提醒 | 所有课程共用一个提前提醒时间 | 保留默认时间，并为第 1～30 节分别设置覆盖规则；未设置的节次使用默认值 |
| 三阶段独立开关 | 按阶段设置岛的消失时间，通知另设消失阶段与时长 | 课前、课中、课后分别启用或关闭；每阶段的显示时长同时控制岛与通知 |
| 阶段恢复与提醒策略 | 岛和通知使用各自的消失设置 | 阶段关闭或到期后一起隐藏，下一个启用阶段可重新显示；每节课仅首次显示时提醒，后续阶段切换和修改设置后恢复显示保持静默 |
| Miuix 界面重构 | 使用 Miuix 组件 | 首页、模块状态卡、设置页、提示卡、规则列表和弹窗统一使用 Miuix，导航迁移至 Miuix NavDisplay；保留深浅色、莫奈取色、标题栏模糊和双栏布局 |
| 关于与第三方库 | 关于页内展示开源引用 | 新增独立的第三方库页面，集中展示库及许可证 |

**按节次提醒示例：** 在“课前提醒”中将默认提前时间设为 15 分钟，第 1 节设为 30 分钟，第 5 节设为 0 分钟，则第 1 节课提前 30 分钟提醒，第 5 节课在上课时提醒，其余课程提前 15 分钟提醒。规则对所有星期共用；连堂课程只按起始节次提醒一次，例如第 1～2 节使用第 1 节规则。

**阶段显示示例：** 在“阶段显示与时长”中开启课前和课后、关闭课中，课程开始时岛与通知一起隐藏，下课后重新显示。每个阶段均可单独设置秒、分钟或小时，默认全部启用、各显示 60 分钟。

### 升级注意事项

- 本分支最低要求 **Android 13（API 33）**；实际超级岛功能仍需 **HyperOS 3**。
- 原先岛与通知分别消失的设置已改为每阶段统一显示时长，升级后请在“阶段显示与时长”中检查配置；旧通知消失阶段与时长不再使用。
- 本分支 APK 请从 [本仓库 Releases](https://github.com/nairain233/xiaoaiisland/releases) 下载。

---

# 课程表超级岛

> LSPosed 模块，将超级小爱（亦可使用wakeup或拾光课程表作为数据源）的**课程表提醒通知**升级为小米**超级岛**（Dynamic Island）形态，支持倒计时/正计时/下课三阶段动态内容，以及完全自定义的显示模板。

---

## 功能

| 功能 | 说明 |
|------|------|
| 超级岛注入 | 劫持 `com.miui.voiceassist` 发送课程提醒通知并注入 `miui.focus.param` 参数；支持自定义提醒时机 |
| 按节次课前提醒 | 默认提前时间 + 起始节次覆盖规则；支持上课时提醒，连堂课程仅提醒一次 |
| 三阶段状态 | **课前**（倒计时）→ **上课中**（正计时）→ **下课后**（正计时）自动切换 |
| 自定义模板 | 每阶段的岛A（左）、岛B（右）、息屏文字、展开态岛均可独立配置 |
| 阶段显示与时长 | 三个阶段分别设置启用开关和显示时长；关闭或到期后岛与通知一起隐藏，后续开启阶段可恢复 |
| 点击跳转 | 点击超级岛可跳转到小爱同学课表页 |
| 上课静音 | 超级岛内嵌"上课静音 / 解除静音"快捷按钮；同时支持自动化 |
| 自动叫醒 | 按上午、下午首节课的节次设置多个叫醒时间。同一分钟只创建一个闹钟，已过的时间自动跳过 |
| 假期/调休  | 支持从网络获取/自行添加假期或调休，假期日不提醒，调休日按指定周次星期 |

---

## 环境要求

- **设备**：运行 HyperOS 3 的小米/红米手机；本分支最低 Android 13（API 33）
- **框架**：[LSPosed](https://github.com/LSPosed/LSPosed)（API101）

---

## 安装

1. 在 [本仓库 Releases](https://github.com/nairain233/xiaoaiisland/releases) 下载最新 APK 并安装
2. 打开 LSPosed 管理器 → 模块 → 找到**课程表超级岛** → 启用模块
3. 作用域勾选推荐作用域
4. 重启所有作用域
5. 打开模块主界面，确认"模块已激活"状态

tip：使用其他课表软件作为数据源时，请关闭软件内部课程提醒

---

## 自定义显示

**可用变量：**

| 变量       | 含义                                               |
| ---------- | -------------------------------------------------- |
| `{课名}`   | 课程名称（如"高等数学"）                           |
| `{开始}`   | 上课时间（如"08:00"）                              |
| `{结束}`   | 下课时间（如"09:40"）                              |
| `{教室}`   | 上课地点（如"教科A-101"）                          |
| `{节次}`   | 上课节次（如“1-2”）                                |
| `{教师}`   | 教师姓名（如“张三”）                               |
| `{倒计时}` | 按三阶段分别为距离上课倒计时/距离下课倒计时/不支持 |
| `{正计时}` | 按三阶段分别为不支持/已经上课正计时/已经下课正计时 |

**注意：同一阶段仅可存在一个计时类型**

### 状态栏岛显示模板

在模块主界面的"状态栏岛显示自定义"卡片中，可为三个阶段分别配置：

| 阶段 | 触发时机 | 岛A默认 | 岛B默认 | 息屏默认 |
|------|---------|---------|---------|---------|
| 上课前 | 通知发出 → 上课前 | `{教室}` | `{开始}上课` | `{教室}｜{开始}上课` |
| 上课中 | 上课时刻到达 | `{课名}` | `{结束}下课` | `{课名}｜{结束}下课` |
| 下课后 | 下课时刻到达 | `{课名}` | `已经下课` | `{课名}｜已经下课` |

### 展开态岛显示模板

在模块主界面的"状态栏岛显示自定义"卡片中，可为三个阶段分别配置：

| 阶段   | 触发时机          | 主要标题 | 次要文本1         | 次要文本2 | 前置文本1 | 前置文本2 | 主要小文本1 | 主要小文本2 |
| ------ | ----------------- | -------- | ----------------- | --------- | --------- | --------- | ----------- | ----------- |
| 上课前 | 通知发出 → 上课前 | `{课名}` | `{开始} \| {结束}` | 空        | `即将上课` | `地点`    | `{倒计时}`  | `{教室}`    |
| 上课中 | 上课时刻到达      | `{课名}` | `{开始} \| {结束}` | 空        | `距离下课` | `地点`    | `{倒计时}`  | `{教室}`    |
| 下课后 | 下课时刻到达      | `{课名}` | `{开始} \| {结束}` | 空        | `已经下课` | `地点`    | `{正计时}`  | `{教室}`    |

---

## 构建

### 环境要求

- JDK 21
- Gradle 9.5.0（项目 Wrapper）／Android Gradle Plugin 9.3.3
- Kotlin 2.4.20／Compose 1.12.0／Miuix 0.9.4
- Android SDK Platform 37
- Android Build-Tools 37.0.0

### 依赖准备

项目当前使用 `libxposed` API 101：

- `compileOnly("io.github.libxposed:api:101.0.0")`
- `implementation("io.github.libxposed:service:101.0.0")`

### Release 签名配置（本地）

`assembleRelease` 强制要求存在：`build/config/signing.properties`

示例：

```properties
storeFile=D:/keystore/release.jks
storePassword=你的Store密码
keyAlias=你的别名
keyPassword=你的Key密码
```

注意：
- `storeFile` 必须指向存在的 `.jks` 文件
- 仅 `Release` 需要该文件，`Debug` 不需要
- 缺失时会报：`缺少build/config/signing.properties签名配置文件`

### 构建命令（Gradle）

```bash
# Debug
./gradlew assembleDebug

# Release
./gradlew assembleRelease
```

### 构建命令（Python 脚本）

```bash
python build/build.py
```

脚本支持 Debug / Release / clean 后构建，并在构建失败时自动尝试一次恢复重试。

### 输出路径

- Debug：`build/debug/courseisland_<version>_debug.apk`
- Release：`build/release/courseisland_<version>.apk`

### 版本管理

版本号由 `app/build.gradle` 自动生成，格式为 `yyyymmddxx`（年月日 + 当日序号）：

- `versionCode`：如 `2026040816`
- `versionName`：
  - Debug：`2026040816_debug`
  - Release：`2026040816`

### CI / 发布（GitHub Actions）

- `CI Debug Build`：执行 `./gradlew --no-daemon clean assembleDebug`
- `Release Build & Publish`：先跑 `debug-check`，通过后再执行 `assembleRelease` 并发布 release

### CI Release 所需 Secrets

`Release Build & Publish` 工作流会生成 `build/config/signing.properties`，依赖以下 Secrets：

- `SIGNING_KEYSTORE_BASE64`：Base64 编码的 `.jks` 文件内容
- `SIGNING_STORE_PASSWORD`
- `SIGNING_KEY_ALIAS`
- `SIGNING_KEY_PASSWORD`
- `RELEASE_TOKEN`：可选；用于推送 tag（未设置时回退到 `github.token`）

---

## 项目结构

```text
xiaoailand/
├── app/                                    # 主模块
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/xiaoai/islandnotify/
│       │   ├── ModuleEntry.java            # 模块入口（LSPosed 回调分发）
│       │   ├── MainActivity.java           # 壳 Activity（承载 Compose）
│       │   ├── MainComposeEntry.kt         # Miuix 页面与配置交互
│       │   ├── MiuixAppShell.kt            # 主题、导航与双栏宿主
│       │   ├── MiuixComponents.kt          # 页面框架、提示与表单弹窗
│       │   ├── hook/                       # com.xiaoai.islandnotify.hook 子包，集中存放 Hook
│       │   │   ├── MainHook.java           # 课程通知与调度 Hook
│       │   │   ├── SystemUiHook.java       # 超级岛显示 Hook
│       │   │   ├── DeskClockHook.java      # 自动叫醒 Hook
│       │   │   ├── WakeupHook.java         # Wakeup 课表同步
│       │   │   ├── ShiguangHook.java       # 拾光课表同步
│       │   │   └── IslandContentBuilder.java # 超级岛通知内容
│       │   ├── MiuiSettingsInvoker.java    # 小爱静音/勿扰接口
│       │   ├── TimeTableHelperInvoker.java # 小爱课表刷新接口
│       │   ├── AlarmScheduler.java         # 宿主精确闹钟
│       │   ├── CourseScheduleParser.java   # 课程解析
│       │   ├── ReminderConfig.java         # 默认与按起始节次提醒配置
│       │   ├── StageDisplayState.java      # 三阶段显示生命周期
│       │   ├── TimeoutConfig.java          # 超时配置
│       │   ├── ConfigDefaults.java         # 默认配置
│       │   ├── ConfigMigration.java        # 配置迁移
│       │   ├── PrefsAccess.java            # 配置读写
│       │   ├── HolidayManager.java         # 节假日逻辑
│       │   └── modernhook/                 # libxposed API 101 适配封装
│       ├── resources/META-INF/xposed/
│       │   ├── java_init.list
│       │   ├── scope.list
│       │   └── module.prop
│       └── res/                            # drawable / values / values-night / mipmap-*
├── .github/workflows/
│   ├── ci-debug.yml
│   ├── release.yml
│   └── sync-release-to-xposed-repo.yml
├── build/                                  # 本地构建脚本与产物目录
│   └── build.py
├── gradle/wrapper/                         # Gradle Wrapper
├── settings.gradle
├── build.gradle
├── gradle.properties
├── version.properties
└── README.md
```

## 静态检查与兼容性

以下任务不会递增 `version.properties` 中的构建计数：

```bash
./gradlew :app:lintDebug :app:testDebugUnitTest :app:compileDebugJavaWithJavac :app:compileDebugKotlin
```
