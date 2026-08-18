package io.github.deepseekchan.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * {@link Emotion} 枚举的基础测试，用于验证测试基础设施可用。
 * 后续 Phase 10 会为 EmotionAnalyzer / ConversationManager / ConfigManager
 * 等模块补充完整测试。
 */
class EmotionTest {

    @Test
    void hasAllExpectedEmotions() {
        Emotion[] emotions = Emotion.values();
        assertEquals(10, emotions.length, "第一版应包含 10 种基础表情");
    }

    @Test
    void everyEmotionHasFileNameAndDisplayName() {
        for (Emotion emotion : Emotion.values()) {
            assertNotNull(emotion.getFileName(), emotion.name() + " 缺少文件名");
            assertNotNull(emotion.getDisplayName(), emotion.name() + " 缺少显示名");
        }
    }

    @Test
    void fromFileNameFallsBackToNormal() {
        assertSame(Emotion.NORMAL, Emotion.fromFileName("deepseek_normal.png"));
        assertSame(Emotion.HAPPY, Emotion.fromFileName("deepseek_happy.png"));
        assertSame(Emotion.NORMAL, Emotion.fromFileName("does_not_exist.png"));
    }
}
