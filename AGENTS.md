# Lite Toolkit — 智能助手指南

## 项目概述

Java 17 / Maven / JavaFX 17 桌面工具包。单模块项目，非 monorepo。

## 构建与运行

```bash
mvn compile                    # 编译
mvn test                       # 运行所有测试 (JUnit 5)
mvn javafx:run                 # 启动 JavaFX 应用
mvn javafx:run -D javafx.args="--params"  # 传递应用参数
```

## 架构说明

- **入口类**：`com.toolkit.app.LiteToolkitApp` (JavaFX `Application.start()`)
- **主控制器**：`com.toolkit.app.controller.MainController` — 将工具 FXML 加载到 `StackPane`
- **工具注册**：`MainController.initToolMap()` 映射显示名称 → FXML 路径。添加工具需要：(1) 创建控制器，(2) 在 `src/main/resources/fxml/<category>/` 创建 FXML，(3) 在 `initToolMap()` 添加条目
- **FXML 资源**：`src/main/resources/fxml/` — 每个工具对应一个 `.fxml` 文件
- **CSS 主题**：`src/main/resources/css/style-dark.css` 和 `style-light.css`，运行时通过系统属性切换
- **图标**：Font Awesome 6 OTF 字体，由 `com.toolkit.app.util.FontAwesome` 从 `/fontawesome/otfs/Font Awesome 6 Free-Solid-900.otf` 加载
- **日志**：SLF4J + Logback，输出到控制台 + `logs/toollite.log`（滚动保留30天）

## 系统属性

| 属性 | 默认值 | 用途 |
|---|---|---|
| `lite-toolkit.theme` | `light` | UI 主题（`dark` / `light`） |
| `lite-toolkit.fontsize` | `14` | UI 字体大小（px） |
| `lite-toolkit.accent` | `#1a73e8` | 强调色 |

**注意**：设置通过 `System.setProperty()` 仅在运行时生效，不会持久化到磁盘。重启应用后恢复默认值。

## 核心依赖

- **Hutool 5.8.38** — 加密（RSA、AES、MD5、SHA、HMAC）、Base64、URL 编码及通用工具
- **ZXing 3.5.3** — 二维码生成
- **JavaFX 17.0.2** — 控件、FXML、图形、媒体

## 常见问题

- `FontAwesome.load()` 必须在使用字体图标前调用（`LiteToolkitApp.start()` 和 `MainController.applyTheme()` 已自动处理）
- FXML 加载路径在 `initToolMap()` 中硬编码——拼写错误或缺少 FXML 会在 UI 中静默显示 "load failed"
- `target/` 目录包含预编译类文件，勿修改
- 根目录存在 `console.log` 和 `crash.log`，是运行时产生的日志文件
