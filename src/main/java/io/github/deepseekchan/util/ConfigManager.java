package io.github.deepseekchan.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * 应用配置管理器（设置存储）。
 *
 * <p>负责读取/保存应用设置。API Key 的读取优先级为：</p>
 * <ol>
 *   <li>环境变量 {@code DEEPSEEK_API_KEY}</li>
 *   <li>本地配置文件 {@code config.local.json}（已被 .gitignore 忽略）</li>
 * </ol>
 *
 * <p>本类<b>绝不</b>把 API Key 输出到日志或控制台，配置文件本身也不会被提交。</p>
 */
public final class ConfigManager {

    /** 环境变量名：DeepSeek API Key。 */
    public static final String ENV_API_KEY = "DEEPSEEK_API_KEY";

    /** 默认模型。 */
    public static final String DEFAULT_MODEL = "deepseek-chat";

    /** 默认 API 地址。 */
    public static final String DEFAULT_BASE_URL = "https://api.deepseek.com";

    /** 默认主题。 */
    public static final String DEFAULT_THEME = "ocean";

    /** 默认文字速度（毫秒/字符）。 */
    public static final double DEFAULT_TEXT_SPEED_MS = 40.0;

    /** 默认角色缩放比例。 */
    public static final double DEFAULT_CHARACTER_SCALE = 1.0;

    private static final String DEFAULT_CONFIG_FILE = "config.local.json";

    private final Path configFile;
    private final ObjectNode config;

    /**
     * 使用默认配置文件路径构造。
     */
    public ConfigManager() {
        this(Path.of(DEFAULT_CONFIG_FILE));
    }

    /**
     * 使用指定配置文件路径构造（便于测试）。
     *
     * @param configFile 配置文件路径
     */
    public ConfigManager(Path configFile) {
        this.configFile = configFile;
        this.config = loadConfig();
    }

    // ==================== 读取 ====================

    /**
     * 读取 API Key：优先环境变量，其次本地配置。
     *
     * @return API Key；都没有时为 {@link Optional#empty()}
     */
    public Optional<String> getApiKey() {
        String env = System.getenv(ENV_API_KEY);
        if (env != null && !env.isBlank()) {
            return Optional.of(env.trim());
        }
        String key = text("apiKey");
        return isBlank(key) ? Optional.empty() : Optional.of(key.trim());
    }

    /** @return 模型名 */
    public String getModel() {
        return blankOr(text("model"), DEFAULT_MODEL);
    }

    /** @return API 地址 */
    public String getBaseUrl() {
        return blankOr(text("baseUrl"), DEFAULT_BASE_URL);
    }

    /** @return 文字速度（毫秒/字符） */
    public double getTextSpeedMs() {
        return doubleValue("textSpeedMs", DEFAULT_TEXT_SPEED_MS);
    }

    /** @return 是否开启角色待机动画 */
    public boolean isAnimationEnabled() {
        return booleanValue("animationEnabled", true);
    }

    /** @return 是否开启自动表情判断 */
    public boolean isAutoEmotionEnabled() {
        return booleanValue("autoEmotion", true);
    }

    /** @return 是否开启背景音乐 */
    public boolean isBgmEnabled() {
        return booleanValue("bgmEnabled", false);
    }

    /** @return 是否开启音效 */
    public boolean isSoundEnabled() {
        return booleanValue("soundEnabled", false);
    }

    /** @return 主题标识 */
    public String getTheme() {
        return blankOr(text("theme"), DEFAULT_THEME);
    }

    /** @return 角色缩放比例 */
    public double getCharacterScale() {
        double scale = doubleValue("characterScale", DEFAULT_CHARACTER_SCALE);
        return scale <= 0 ? DEFAULT_CHARACTER_SCALE : scale;
    }

    /** @return 背景图片路径；未配置时为 {@link Optional#empty()} */
    public Optional<String> getBackgroundImage() {
        String bg = text("backgroundImage");
        return isBlank(bg) ? Optional.empty() : Optional.of(bg.trim());
    }

    // ==================== 写入 ====================

    /** @param apiKey API Key */
    public void setApiKey(String apiKey) {
        config.put("apiKey", apiKey == null ? "" : apiKey.trim());
    }

    /** @param model 模型名 */
    public void setModel(String model) {
        config.put("model", model == null ? "" : model.trim());
    }

    /** @param baseUrl API 地址 */
    public void setBaseUrl(String baseUrl) {
        config.put("baseUrl", baseUrl == null ? "" : baseUrl.trim());
    }

    /** @param ms 文字速度（毫秒/字符） */
    public void setTextSpeedMs(double ms) {
        config.put("textSpeedMs", ms);
    }

    /** @param enabled 是否开启角色动画 */
    public void setAnimationEnabled(boolean enabled) {
        config.put("animationEnabled", enabled);
    }

    /** @param enabled 是否开启自动表情 */
    public void setAutoEmotionEnabled(boolean enabled) {
        config.put("autoEmotion", enabled);
    }

    /** @param enabled 是否开启背景音乐 */
    public void setBgmEnabled(boolean enabled) {
        config.put("bgmEnabled", enabled);
    }

    /** @param enabled 是否开启音效 */
    public void setSoundEnabled(boolean enabled) {
        config.put("soundEnabled", enabled);
    }

    /** @param theme 主题标识 */
    public void setTheme(String theme) {
        config.put("theme", theme == null ? "" : theme.trim());
    }

    /** @param scale 角色缩放比例 */
    public void setCharacterScale(double scale) {
        config.put("characterScale", scale);
    }

    /** @param path 背景图片路径；为空表示清除 */
    public void setBackgroundImage(String path) {
        config.put("backgroundImage", path == null ? "" : path.trim());
    }

    /**
     * 把当前配置写入配置文件。
     *
     * @throws IOException 写入失败时抛出
     */
    public void save() throws IOException {
        Path absolute = configFile.toAbsolutePath();
        Path parent = absolute.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        JsonUtil.mapper().writerWithDefaultPrettyPrinter().writeValue(absolute.toFile(), config);
    }

    // ==================== 内部工具 ====================

    private ObjectNode loadConfig() {
        try {
            if (Files.exists(configFile)) {
                JsonNode node = JsonUtil.mapper().readTree(configFile.toFile());
                if (node.isObject()) {
                    return (ObjectNode) node;
                }
            }
        } catch (Exception ignored) {
            // 配置损坏时回退默认值
        }
        return JsonUtil.mapper().createObjectNode();
    }

    private String text(String key) {
        JsonNode node = config.get(key);
        return node == null ? null : node.asText();
    }

    private double doubleValue(String key, double defaultValue) {
        JsonNode node = config.get(key);
        return (node == null || !node.isNumber()) ? defaultValue : node.asDouble();
    }

    private boolean booleanValue(String key, boolean defaultValue) {
        JsonNode node = config.get(key);
        return (node == null || !node.isBoolean()) ? defaultValue : node.asBoolean();
    }

    private String blankOr(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
