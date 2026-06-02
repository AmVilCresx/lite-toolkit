# Lite Toolkit — 智能助手指南

## 项目概述

Java 17 / Maven / JavaFX 17 桌面工具包，提供编码、加密、哈希、格式化、文本处理、图片、时间、转换、网络、代码等本地工具集合。单模块 Maven 项目（`io.github.amvilcresx:lite-toolkit:1.0.0`），非 monorepo。

## 快速开始

### 环境要求

- JDK 17+（自带 `jpackage`，用于打包可执行文件）
- Maven 3.6+
- Windows 10/11（打包脚本依赖 PowerShell 5.1 与 .NET Framework `csc.exe`）

### 常用命令

```bash
# 编译 / 测试 / 运行（建议使用阿里云镜像 settings.xml 加速下载）
mvn -s D:\apache-maven-3.6.0\aliyunxml\settings.xml compile
mvn -s D:\apache-maven-3.6.0\aliyunxml\settings.xml test
mvn -s D:\apache-maven-3.6.0\aliyunxml\settings.xml javafx:run

# 一键打包为单文件便携 exe（输出 target/LiteToolkit-Portable.exe）
package.bat
package.ps1 -Clean        # 打包前先清空 target/
package.ps1 -BuildOnly    # 只生成 app-image 文件夹，不打 exe
package.ps1 -OpenOutput   # 完成后用资源管理器打开输出目录
```

Maven 内置打包 profile：

```bash
mvn -P package-exe clean package -DskipTests        # 产出 app-image（target/jpackage/LiteToolkit/）
mvn -P package-portable clean package -DskipTests    # 内部走 package.ps1，产出单文件 exe
```

## 架构

```
src/main/java/com/toolkit/app/
├── LiteToolkitApp.java          # JavaFX Application 入口；加载 /fxml/main.fxml
├── controller/
│   ├── MainController.java      # 侧边栏 TreeView + 内容区 StackPane
│   ├── SettingsController.java  # 设置弹窗：主题 / 强调色 / 字体大小
│   ├── convert/                 # 进制转换、颜色转换
│   ├── encode/                  # Base64 / URL / Unicode / HTML
│   ├── encryption/              # RSA / AES
│   ├── format/                  # JSON / XML / SQL
│   ├── hash/                    # MD5 / SHA / HMAC
│   ├── image/                   # 二维码 / 图片转 Base64
│   ├── network/                 # IP 工具 / URL 解析
│   ├── text/                    # 随机串 / UUID / 文本 Diff / 字数 / 正则
│   ├── time/                    # 时间戳 / Cron 解析
│   └── tool/                    # Java 代码运行
└── util/
    ├── FontAwesome.java         # 加载 Font Awesome 6 Free-Solid-900.otf
    └── UserPreferences.java     # 持久化到 ~/.lite-toolkit/user.properties
```

### 关键约定

- **入口**：`com.toolkit.app.LiteToolkitApp.start()`（默认窗口 1200×800，最小 900×600）
- **主控制器**：`MainController` 在 `initNavTree()` 构建分类树，在 `initToolMap()` 维护 `显示名 → FXML 路径` 映射；选中叶子节点时 `loadTool()` 切换 `contentArea`
- **新工具步骤**：
  1. 在 `controller/<category>/` 新建控制器类（FXML 通过 `fx:controller` 绑定）
  2. 在 `src/main/resources/fxml/<category>/` 创建 `.fxml`（根容器使用 `styleClass="tool-card"`，标题使用 `styleClass="tool-title"`，输出区使用 `styleClass="output-label"` / `text-area`）
  3. 在 `MainController.initNavTree()` 添加分类/工具项，并在 `initToolMap()` 添加显示名 → FXML 路径
  4. 主题色/字号等样式统一走 CSS 类名（`btn-primary` / `btn-secondary` / `btn-danger`），避免硬编码颜色

### 内置工具清单

| 分类 | 工具 |
|---|---|
| 编码/解码 | Base64 编解码、URL 编解码、Unicode 编解码、HTML 转义 |
| 加密/解密 | RSA 加解密、AES 加解密 |
| 哈希/摘要 | MD5 摘要、SHA 摘要、HMAC |
| 格式化 | JSON 格式化、XML 格式化、SQL 格式化 |
| 文本处理 | 随机字符串、UUID 生成、文本差异对比、字数统计、正则测试 |
| 图片工具 | 图片转 Base64、二维码生成 |
| 时间工具 | 时间戳转换、Cron 解析 |
| 转换工具 | 进制转换、颜色转换 |
| 网络工具 | IP 工具、URL 解析 |
| 代码工具 | Java 代码运行 |

## 资源与样式

- **FXML**：`src/main/resources/fxml/`，顶层为 `main.fxml`（主界面）和 `settings.fxml`（设置弹窗），其余按分类目录组织
- **CSS**：`src/main/resources/css/style-dark.css` / `style-light.css`（运行时按主题切换）；另外存在 `style.css` 与 `light.css` 为旧版/兼容文件
- **图标**：分类图标使用 Unicode 字符（在 `MainController.initNavTree()` 内联），主题切换按钮图标使用 Font Awesome 6 OTF（`/fontawesome/otfs/Font Awesome 6 Free-Solid-900.otf`），应用与设置弹窗图标统一使用 `/icon/tool_icon.svg`（JavaFX 原生支持 SVG），便携 exe 仍依赖 `package.ps1` 中的 `icon.ico` 供 jpackage / C# 编译器使用
- **日志配置**：`src/main/resources/logback.xml` — 控制台 + `logs/toollite.log`，按天滚动保留 30 天；`com.toollite` 命名空间 DEBUG 级别，`javafx` WARN 级别

## 系统属性（用户偏好）

通过 `com.toolkit.app.util.UserPreferences` 持久化到 `<config-dir>/user.properties`，重启应用后保留。`<config-dir>` 默认为 `~/.lite-toolkit`，可在设置面板（设置 → 配置目录）中修改；切换后会同步写入新旧两个位置，下次启动从默认位置读取即可自动跳转到新位置。

| 属性 | 默认值 | 用途 |
|---|---|---|
| `lite-toolkit.config-dir` | `~/.lite-toolkit` | 配置目录路径（保存位置由设置面板控制） |
| `lite-toolkit.theme` | `light` | UI 主题（`dark` / `light`） |
| `lite-toolkit.fontsize` | `14` | UI 字体大小（px），通过设置面板滑块调节（10–24） |
| `lite-toolkit.accent` | `#1a73e8` | 强调色，提供 8 个预设 + 自定义 ColorPicker |

## 核心依赖

| 依赖 | 版本 | 用途 |
|---|---|---|
| `org.openjfx:javafx-{controls,fxml,graphics,media}` | 17.0.2 | UI 控件、FXML、图形、媒体 |
| `cn.hutool:hutool-all` | 5.8.38 | 加密（RSA、AES、MD5、SHA、HMAC）、Base64、URL 编码、ID/随机数等 |
| `com.google.zxing:core` / `javase` | 3.5.3 | 二维码生成 |
| `org.fxmisc.richtext:richtextfx` | 0.11.0 | Java 代码运行工具的 `CodeArea` 代码输入区 |
| `ch.qos.logback:logback-classic` + `org.slf4j:slf4j-api` | 1.4.14 / 2.0.9 | 日志 |
| `org.junit.jupiter:junit-jupiter` | 5.10.2 | 单元测试（test scope） |

## 测试

`src/test/java/` 下的测试直接使用 Hutool 工具方法（不依赖 JavaFX 启动），覆盖三大工具域：

```
src/test/java/com/toolkit/app/
├── text/TextUtilTest.java          # 随机字符串、UUID
├── encoding/EncodingUtilTest.java  # Base64、URL、Unicode、HTML 转义
└── encryption/EncryptionUtilTest.java  # RSA 加解密、AES、HMAC
```

运行 `mvn test` 即可，无需图形环境。

## 打包产物

`package.ps1` 流程（自动检测 Maven / `jpackage` / `csc.exe` / JavaFX 仓库路径；缺失时进入交互式提示）：

1. `mvn clean package -DskipTests` → `target/lite-toolkit-1.0.0.jar`（fat jar，含 Hutool/Zxing/Logback/SLF4J）
2. 拷贝 fat jar + JavaFX 模块 jar 到 `target/jpackage-staging/`
3. `jpackage --type app-image` → `target/jpackage/LiteToolkit/`（含 `LiteToolkit.exe`、JRE、自带模块路径）
4. ZIP 压缩 app-image → 用 C# 编译自解压壳（`/target:winexe`，可选 `icon.ico`）→ 把 ZIP 追加到 exe 末尾，尾部 8 字节为 ZIP 起始偏移
5. 首次运行自解压到 `%TEMP%\LiteToolkit\` 并写 marker 文件；后续运行若 marker 匹配则跳过解压

最终产物：`target/LiteToolkit-Portable.exe`（约 74 MB，含 JRE，单文件免安装）。

## 常见问题

- `FontAwesome.load()` 必须在使用字体图标前调用（`LiteToolkitApp.start()` 经 `MainController.initialize()` → `applyTheme()` 链式调用；主题切换时也会重新 `load()` 一次以防字体未就绪）
- FXML 路径在 `MainController.initToolMap()` 硬编码——拼写错误或缺少 FXML 会在右侧内容区显示 `"load failed: <原因>"`，并在 `logs/toollite.log` 记录 ERROR
- `target/` 含预编译类文件与打包中间产物，勿手工修改
- 根目录的 `console.log` / `crash.log` 由 PowerShell 脚本输出，与应用 SLF4J 日志（`logs/toollite.log`）不同
- 用户偏好文件 `~/.lite-toolkit/user.properties` 存储于用户主目录，删除即恢复默认
- `package.ps1` 在非交互式 shell（如 CI）中运行时，缺失的工具会直接抛错而非提示输入；可通过环境变量 `MAVEN_HOME` / `JAVA_HOME` / `MAVEN_SETTINGS` / `OPENJFX_REPO` 预置路径
- JavaFX 模块 jar 必须存在于本地仓库：`javafx-{base,controls,fxml,graphics,media}-17.0.2-win.jar`，路径通过 `settings.xml` 的 `<localRepository>` 推导（也可设 `OPENJFX_REPO` / `JAVAFX_REPO` 覆盖）
