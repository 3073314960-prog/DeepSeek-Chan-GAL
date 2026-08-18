# 素材许可证说明（Assets License）

本项目中的**程序代码**使用 [Apache License 2.0](./LICENSE)。

但请注意：**角色立绘、UI 图片、字体、音乐、音效等美术/多媒体素材的许可证可能与代码不同。**
程序代码许可证和美术资源许可证是相互独立的。

> ⚠️ **重要**：当前仓库内置的角色立绘（`deepseek_sheet.png`）与背景图（`ocean_background.png`）
> 为 **「不可商用」** 授权，仅供个人学习、非商业用途使用。
> 如需商用，请**自行替换**为允许商用的素材（如自己原创，或 CC0 / CC BY 等可商用许可证素材）。

## 各素材的许可证

| 素材 | 路径 | 许可证 | 说明 |
|------|------|--------|------|
| Q 版 DeepSeek 娘表情图集 | `src/main/resources/assets/character/deepseek_sheet.png` | **不可商用**（仅个人/非商业使用） | 5 列 × 2 行共 10 个表情，顺序见 `CharacterExpressionManager` 注释 |
| 背景图片 | `src/main/resources/assets/backgrounds/ocean_background.png` | **不可商用**（仅个人/非商业使用） | 1672×941，应用默认背景 |
| 图标 | `src/main/resources/assets/icons/` | 待补充 | 当前使用 emoji |
| 音效 / 音乐 | `src/main/resources/assets/sounds/` | 待补充 | 当前未内置音频 |

## 重要约定

1. **不要**把没有明确授权的第三方素材加入本仓库。
2. 若你在本项目中加入了自己的素材，请在本文件补充对应的许可证信息。
3. 若你想替换占位立绘，请把 PNG 放到 `src/main/resources/assets/character/`，
   文件名与 `Emotion` 枚举对应（如 `deepseek_normal.png`），并在本文件更新许可证说明。
4. 正式立绘、字体、音乐等素材建议使用：
   - 自己原创的素材；
   - 明确允许商用/再分发的开源许可证素材（如 CC0、CC BY 等，需遵守署名要求）。

## 免责声明

DeepSeek 及相关商标归其各自权利人所有。本项目为 Unofficial fan-made open source project，
与 DeepSeek 官方不存在隶属、合作或授权关系。
