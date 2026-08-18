package io.github.deepseekchan.service;

import io.github.deepseekchan.model.Emotion;

import java.util.List;

/**
 * 基于关键词的回复情绪分析器（第一阶段版本）。
 *
 * <p>不调用任何 AI，仅根据文本关键词做简单判断，返回对应的
 * {@link Emotion}。本类完全独立于 UI（不依赖任何 JavaFX 类型），
 * 便于以后无缝升级为 AI 情绪分类。</p>
 *
 * <p>规则按优先级从高到低匹配，命中即返回：</p>
 * <ol>
 *   <li>{@link Emotion#SAD} —— 错误/失败（最高优先级，任何报错优先体现）</li>
 *   <li>{@link Emotion#SMILE} —— 安慰</li>
 *   <li>{@link Emotion#HAPPY} —— 开心</li>
 *   <li>{@link Emotion#THINKING} —— 思考</li>
 *   <li>{@link Emotion#SURPRISED} —— 惊讶</li>
 *   <li>{@link Emotion#CONFUSED} —— 疑惑</li>
 * </ol>
 *
 * <p>没有命中任何关键词时返回 {@link Emotion#NORMAL}。</p>
 */
public final class EmotionAnalyzer {

    private EmotionAnalyzer() {
        // 工具类，禁止实例化
    }

    /** 按优先级排序的情绪规则。 */
    private static final List<Rule> RULES = List.of(
            new Rule(Emotion.SAD, "抱歉", "无法", "失败", "出现错误", "错误"),
            new Rule(Emotion.SMILE, "别担心", "没关系", "会好起来", "放心"),
            new Rule(Emotion.HAPPY, "哈哈", "太好了", "当然可以", "没问题", "😊", "😄"),
            new Rule(Emotion.THINKING, "让我想想", "可以这样理解", "首先", "分析一下"),
            new Rule(Emotion.SURPRISED, "竟然", "原来如此", "真的吗", "！", "!"),
            new Rule(Emotion.CONFUSED, "似乎", "可能", "不确定", "？", "?")
    );

    /**
     * 分析一段文本对应的情绪。
     *
     * @param text 待分析的文本（通常为 DeepSeek 的回复）
     * @return 命中的情绪；无匹配或输入为空时返回 {@link Emotion#NORMAL}
     */
    public static Emotion analyze(String text) {
        if (text == null || text.isBlank()) {
            return Emotion.NORMAL;
        }
        for (Rule rule : RULES) {
            if (rule.matches(text)) {
                return rule.emotion();
            }
        }
        return Emotion.NORMAL;
    }

    /**
     * 单条情绪规则：情绪 + 一组触发关键词。
     */
    private static final class Rule {
        private final Emotion emotion;
        private final List<String> keywords;

        Rule(Emotion emotion, String... keywords) {
            this.emotion = emotion;
            this.keywords = List.of(keywords);
        }

        Emotion emotion() {
            return emotion;
        }

        boolean matches(String text) {
            for (String keyword : keywords) {
                if (text.contains(keyword)) {
                    return true;
                }
            }
            return false;
        }
    }
}
