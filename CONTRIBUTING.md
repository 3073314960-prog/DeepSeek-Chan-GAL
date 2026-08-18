# 贡献指南（Contributing）

感谢你对 **DeepSeek Chan GAL** 的关注！🎉

这是一个 Unofficial fan-made open source project，欢迎各种形式的贡献：
报告 bug、提建议、改进文档、修复问题、实现新功能。

## 开发环境

- JDK 21（LTS）
- 使用项目自带的 Gradle Wrapper（无需手动安装 Gradle）

## 快速开始

```bash
git clone https://github.com/<your-name>/DeepSeek-Chan-GAL.git
cd DeepSeek-Chan-GAL
./gradlew build      # Windows: gradlew.bat build
```

## 提交 PR 的流程

1. Fork 本仓库，clone 到本地。
2. 新建一个描述性的分支，例如 `feat/typewriter-speed` 或 `fix/streaming-error`。
3. 修改代码，保持单一职责、写好 JavaDoc。
4. 运行测试与构建：

   ```bash
   ./gradlew test      # Windows: gradlew.bat test
   ./gradlew build     # Windows: gradlew.bat build
   ```

5. 提交并推送到你的 Fork，然后发起 Pull Request。

## 代码风格

- 遵循现有代码风格（4 空格缩进、UTF-8）。
- 所有 public API 写 JavaDoc。
- 逻辑分层清晰：UI / API / 数据 / 角色逻辑 / 动画 / 配置分离，不要把逻辑都堆进 Controller。
- 中文注释欢迎，英文亦可，保持文件内一致。

## 安全红线（重要）

- ❌ 绝不提交 API Key、`.env`、`config.local.json`、聊天记录（`userData/`）、日志（`logs/`）。
- ❌ 绝不在日志或异常消息里打印 API Key。
- ✅ 新增依赖前确认许可证兼容（优先 Apache 2.0 / MIT / BSD / CC0 等宽松许可证）。

## 提交信息（Commit message）

建议使用简短、清晰的英文描述，例如：

```
Add character expression system
Fix streaming token parsing
Add GitHub Actions workflow
```

## 报告问题

- Bug 报告：使用 `.github/ISSUE_TEMPLATE/bug_report.md` 模板。
- 功能请求：使用 `.github/ISSUE_TEMPLATE/feature_request.md` 模板。

再次感谢你的贡献！🐳
