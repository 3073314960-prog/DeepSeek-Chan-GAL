# DeepSeek Chan GAL

A cute open-source GAL-style desktop client powered by DeepSeek AI.

🐳 DeepSeek AI
🎮 GALGAME Interface
💙 Chibi DeepSeek Chan
☕ Java + JavaFX

> **DeepSeek 娘 GAL** —— 一个可爱的、开源的非官方 DeepSeek AI 桌面 GAL 对话界面。

<p align="center">
  <img src="docs/screenshots/gal-mode.png" alt="DeepSeek Chan GAL" width="600">
</p>

---

## 项目简介

DeepSeek Chan GAL 是一款**非官方、开源**的桌面视觉小说（GALGAME）风格 AI 对话客户端：

用户输入文字 → 调用 DeepSeek API → DeepSeek 返回回答 → **Q 版 DeepSeek 娘**显示对应表情 →
GAL 对话框**逐字显示**回复。

角色「Q 版 DeepSeek 娘」拥有蓝色长发、蓝色眼睛、日式女仆装与鲸鱼主题装饰（鲸鱼发饰），
主要作为桌面助手 / AI 看板娘，可爱、不性感化。

---

## 🚀 快速运行（Quick Start）

只需三步：

1. **安装 JDK 21**（LTS，一次性）：<https://adoptium.net/>
   （Windows 也可 `winget install EclipseAdoptium.Temurin.21.JDK`）
2. **启动**：
   - Windows：双击 **`run.bat`**
   - macOS / Linux：`./run.sh`（或 `bash run.sh`）
   - 首次运行会自动下载 Gradle（约 130MB），请耐心等待 1~2 分钟
3. **填 API Key**：在应用内「设置」页粘贴 DeepSeek API Key
   （或用环境变量 `DEEPSEEK_API_KEY`，见下方「API Key 配置」）

---

## 截图（Screenshots）

| 主界面 | GAL 模式 | 设置 | 表情 |
|--------|----------|------|------|
| ![main](docs/screenshots/main.png) | ![gal](docs/screenshots/gal-mode.png) | ![settings](docs/screenshots/settings.png) | ![expressions](docs/screenshots/expressions.png) |

> 截图占位：正式截图放在 `docs/screenshots/`，替换上面的文件即可。

---

## 功能（Features）

- 🐳 **GALGAME 风格界面**：海洋蓝主题、玻璃质感、圆角、蓝色光晕、二次元看板娘
- 💙 **Q 版 DeepSeek 娘**：10 种表情立绘（普通/微笑/开心/害羞/思考/惊讶/疑惑/生气/难过/困倦），透明 PNG
- 🎭 **自动表情判断**：根据回复关键词判断情绪，切换立绘（预留 AI 情绪分类升级接口）
- ✨ **逐字打印动画**：GAL 风格打字机效果，可调速、点击立即显示完整文本、不阻塞 UI
- 🏊 **角色动画**：待机轻微上下浮动、表情淡入淡出切换（预留眨眼接口）
- ⚡ **Streaming 流式回复**：DeepSeek 返回 token 实时显示
- 💬 **多会话管理**：新建 / 保存 / 删除 / 历史会话，JSON 持久化
- ⚙️ **设置页**：API Key（密码框）、模型、文字速度、角色缩放、动画/自动表情/音乐/音效开关、主题、背景图
- 🔒 **安全**：API Key 从环境变量或本地配置读取，绝不提交到 Git、绝不打印到日志

---

## 安装（Installation）

### 环境要求

- **JDK 21**（LTS）
- Windows 10 / 11 可直接运行；代码保留了 macOS / Linux 兼容性

### 获取代码

```bash
git clone https://github.com/<your-name>/DeepSeek-Chan-GAL.git
cd DeepSeek-Chan-GAL
```

---

## 构建（Build）

项目使用 [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)，
无需手动安装 Gradle。

```bash
# 运行测试
./gradlew test        # Windows: gradlew.bat test

# 构建（含测试 + jar）
./gradlew build       # Windows: gradlew.bat build

# 直接运行
./gradlew run         # Windows: gradlew.bat run
```

构建产物位于 `build/libs/`。

---

## API Key 配置

> ⚠️ **绝不要把 API Key 写进代码或提交到 Git。**

方式一：环境变量（推荐，优先级最高）

```bash
# Windows (PowerShell)
$env:DEEPSEEK_API_KEY = "sk-你的key"

# macOS / Linux
export DEEPSEEK_API_KEY="sk-你的key"
```

方式二：应用内「设置」页面填写（保存到本地 `config.local.json`，已被 `.gitignore` 忽略）。

也可参考 [`.env.example`](./.env.example)。

---

## Roadmap

- [x] JavaFX 主窗口与 GAL 界面
- [x] 角色立绘系统（占位图 + 加载缓存）
- [x] 表情系统 + 关键词自动情绪判断
- [x] 逐字打印动画
- [x] DeepSeek API（非流式 + Streaming）
- [x] 历史会话持久化（JSON）
- [x] 设置页
- [x] 单元测试
- [x] GitHub Actions 自动化构建
- [ ] 简洁模式（常规 AI Chat UI）
- [ ] Markdown 渲染 / 代码高亮
- [ ] Live2D / Spine 立绘
- [ ] TTS 语音、角色语音
- [ ] 桌面宠物模式 / 透明窗口 / 置顶 / 系统托盘 / 快捷键呼出
- [ ] DeepSeek Reasoner、多模型切换
- [ ] 插件系统、角色换装、主题商店、角色好感度

---

## Contributing

欢迎贡献！请先阅读 [CONTRIBUTING.md](./CONTRIBUTING.md) 与
[CODE_OF_CONDUCT.md](./CODE_OF_CONDUCT.md)。

---

## License

程序代码：[Apache License 2.0](./LICENSE)

美术/多媒体素材的许可证可能与代码不同，详见 [ASSETS_LICENSE.md](./ASSETS_LICENSE.md)。

> ⚠️ **注意**：当前内置的角色立绘与背景素材为 **「不可商用」** 授权，
> 仅供个人学习与非商业用途。如需商用，请自行替换为可商用素材。

---

## Disclaimer

> This is an **unofficial fan-made open-source project**.
>
> This project is **not affiliated with, endorsed by, or sponsored by DeepSeek**.
>
> DeepSeek and related trademarks belong to their respective owners.

---

## 技术栈

- **Java 21**（LTS）
- **JavaFX 21**（UI）
- **Gradle 8**（构建，含 Wrapper）
- **Jackson**（JSON 处理）
- **JDK `java.net.http.HttpClient`**（HTTP 客户端，含 SSE Streaming）
- **JUnit 5**（测试）
- **GitHub Actions**（CI）

---

## 目录结构

```
src/
└─ main/
   ├─ java/io/github/deepseekchan/
   │  ├─ App.java
   │  ├─ api/          DeepSeekClient, DeepSeekException
   │  ├─ model/        ChatMessage, Conversation, Emotion
   │  ├─ service/      ConversationManager, EmotionAnalyzer
   │  ├─ ui/           MainController, GalViewController, SettingsController
   │  ├─ character/    CharacterExpressionManager, CharacterAnimationManager
   │  └─ util/         TypewriterEffect, ConfigManager, LoggerUtil, JsonUtil
   └─ resources/
      ├─ css/          main.css, gal.css, settings.css
      ├─ fxml/         main.fxml, gal-view.fxml, settings.fxml
      └─ assets/       character/, backgrounds/, icons/, sounds/
```
