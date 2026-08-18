package io.github.deepseekchan.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ConfigManager} 测试。
 *
 * <p>使用临时目录写入 mock 配置，不依赖真实 API Key。</p>
 */
class ConfigManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void missingConfigReturnsDefaults() {
        ConfigManager cm = new ConfigManager(tempDir.resolve("does-not-exist.json"));
        assertTrue(cm.getApiKey().isEmpty());
        assertEquals(ConfigManager.DEFAULT_MODEL, cm.getModel());
        assertEquals(ConfigManager.DEFAULT_BASE_URL, cm.getBaseUrl());
    }

    @Test
    void readsApiKeyModelAndBaseUrlFromConfig() throws Exception {
        Path file = tempDir.resolve("config.local.json");
        Files.writeString(file, """
                {"apiKey":"sk-test-123","model":"deepseek-reasoner","baseUrl":"https://example.com"}
                """);
        ConfigManager cm = new ConfigManager(file);
        assertEquals("sk-test-123", cm.getApiKey().orElse(null));
        assertEquals("deepseek-reasoner", cm.getModel());
        assertEquals("https://example.com", cm.getBaseUrl());
    }

    @Test
    void ignoresBlankApiKeyInConfig() throws Exception {
        Path file = tempDir.resolve("config.local.json");
        Files.writeString(file, "{\"apiKey\":\"   \"}");
        ConfigManager cm = new ConfigManager(file);
        assertTrue(cm.getApiKey().isEmpty());
    }

    @Test
    void fallsBackToDefaultModelWhenBlank() throws Exception {
        Path file = tempDir.resolve("config.local.json");
        Files.writeString(file, "{\"model\":\"  \"}");
        ConfigManager cm = new ConfigManager(file);
        assertEquals(ConfigManager.DEFAULT_MODEL, cm.getModel());
    }

    @Test
    void defaultsForNewSettings() {
        ConfigManager cm = new ConfigManager(tempDir.resolve("nope.json"));
        assertEquals(ConfigManager.DEFAULT_TEXT_SPEED_MS, cm.getTextSpeedMs());
        assertTrue(cm.isAnimationEnabled());
        assertTrue(cm.isAutoEmotionEnabled());
        assertFalse(cm.isBgmEnabled());
        assertFalse(cm.isSoundEnabled());
        assertEquals(ConfigManager.DEFAULT_THEME, cm.getTheme());
        assertEquals(ConfigManager.DEFAULT_CHARACTER_SCALE, cm.getCharacterScale());
        assertTrue(cm.getBackgroundImage().isEmpty());
    }

    @Test
    void saveRoundTripsAllSettings() throws Exception {
        Path file = tempDir.resolve("config.local.json");
        ConfigManager cm = new ConfigManager(file);
        cm.setApiKey("sk-new");
        cm.setModel("deepseek-reasoner");
        cm.setTextSpeedMs(70);
        cm.setAnimationEnabled(false);
        cm.setAutoEmotionEnabled(false);
        cm.setCharacterScale(1.2);
        cm.setTheme("ocean");
        cm.setBackgroundImage("C:/bg.png");
        cm.save();

        ConfigManager reloaded = new ConfigManager(file);
        assertEquals("sk-new", reloaded.getApiKey().orElse(null));
        assertEquals("deepseek-reasoner", reloaded.getModel());
        assertEquals(70.0, reloaded.getTextSpeedMs());
        assertFalse(reloaded.isAnimationEnabled());
        assertFalse(reloaded.isAutoEmotionEnabled());
        assertEquals(1.2, reloaded.getCharacterScale());
        assertEquals("C:/bg.png", reloaded.getBackgroundImage().orElse(null));
    }
}
