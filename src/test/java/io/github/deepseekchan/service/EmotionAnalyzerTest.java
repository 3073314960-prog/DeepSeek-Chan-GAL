package io.github.deepseekchan.service;

import io.github.deepseekchan.model.Emotion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link EmotionAnalyzer} 的关键词情绪判断测试。
 *
 * <p>纯逻辑测试，不消耗 DeepSeek API，也不需要 JavaFX 运行时。</p>
 */
class EmotionAnalyzerTest {

    @Test
    void emptyOrNullTextReturnsNormal() {
        assertEquals(Emotion.NORMAL, EmotionAnalyzer.analyze(null));
        assertEquals(Emotion.NORMAL, EmotionAnalyzer.analyze(""));
        assertEquals(Emotion.NORMAL, EmotionAnalyzer.analyze("   "));
    }

    @Test
    void unmatchedTextReturnsNormal() {
        assertEquals(Emotion.NORMAL, EmotionAnalyzer.analyze("今天天气不错"));
        assertEquals(Emotion.NORMAL, EmotionAnalyzer.analyze("你好呀"));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "哈哈，这个笑话真好笑",
            "太好了，问题解决了",
            "当然可以，我这就帮你",
            "没问题，交给我吧",
            "看到你开心我也开心😊",
            "😄😄"
    })
    void happyKeywordsReturnHappy(String text) {
        assertEquals(Emotion.HAPPY, EmotionAnalyzer.analyze(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "让我想想再回答你",
            "可以这样理解",
            "首先，我们需要明确目标",
            "我来分析一下这个方案"
    })
    void thinkingKeywordsReturnThinking(String text) {
        assertEquals(Emotion.THINKING, EmotionAnalyzer.analyze(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "这个结果似乎不太对",
            "可能是因为网络问题",
            "我不太确定这个答案？",
            "这个问题是？"
    })
    void confusedKeywordsReturnConfused(String text) {
        assertEquals(Emotion.CONFUSED, EmotionAnalyzer.analyze(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "竟然还有这种操作！",
            "原来如此，我明白了！",
            "真的吗！太神奇了",
            "哇！"
    })
    void surprisedKeywordsReturnSurprised(String text) {
        assertEquals(Emotion.SURPRISED, EmotionAnalyzer.analyze(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "别担心，我会帮你的",
            "没关系，慢慢来",
            "一切都会好起来的",
            "放心交给我"
    })
    void comfortKeywordsReturnSmile(String text) {
        assertEquals(Emotion.SMILE, EmotionAnalyzer.analyze(text));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "抱歉，我无法完成这个请求",
            "请求失败了",
            "出现了错误，请重试"
    })
    void errorKeywordsReturnSad(String text) {
        assertEquals(Emotion.SAD, EmotionAnalyzer.analyze(text));
    }

    @Test
    void errorTakesPrecedenceOverOtherEmotions() {
        // 同时命中「错误」与「开心」时，错误优先
        assertEquals(Emotion.SAD, EmotionAnalyzer.analyze("抱歉，哈哈，虽然失败了但没关系"));
    }

    @Test
    void punctuationMapping() {
        assertEquals(Emotion.SURPRISED, EmotionAnalyzer.analyze("！"));
        assertEquals(Emotion.CONFUSED, EmotionAnalyzer.analyze("？"));
    }
}
