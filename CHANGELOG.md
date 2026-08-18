# 更新日志（Changelog）

本项目遵循 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/) 格式，
版本号遵循 [Semantic Versioning](https://semver.org/lang/zh-CN/)。

## [Unreleased]

### Added

- 初始工程结构（Gradle + JavaFX 21 + Java 21）
- 主窗口与 GAL 界面（海洋蓝主题、玻璃质感、蓝色光晕）
- Q 版 DeepSeek 娘立绘系统（10 种表情占位图 + 图片缓存）
- 关键词自动情绪判断（`EmotionAnalyzer`）
- 角色动画（待机浮动、表情淡入淡出，预留眨眼接口）
- 逐字打印动画（`TypewriterEffect`，可调速、点击跳过）
- DeepSeek API 客户端（非流式 + SSE Streaming）
- 历史会话持久化（JSON，`ConversationManager`）
- 设置页（API Key 密码框、模型、文字速度、缩放、开关等）
- 单元测试（EmotionAnalyzer / ConversationManager / ConfigManager / DeepSeekClient 解析）
- GitHub Actions 自动化构建（Ubuntu + Windows）
- 开源文档（README / LICENSE / CONTRIBUTING / CODE_OF_CONDUCT / SECURITY / ASSETS_LICENSE）

### Changed

- （暂无）

### Fixed

- （暂无）

## [0.1.0] - 首个里程碑版本

- 完成 Phase 1～Phase 12，具备可运行的 GAL 对话核心体验。
