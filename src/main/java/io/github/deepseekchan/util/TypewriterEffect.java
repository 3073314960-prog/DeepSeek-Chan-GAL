package io.github.deepseekchan.util;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.function.Consumer;

/**
 * 逐字打印动画（打字机效果）。
 *
 * <p>以 GALGAME 的方式逐字显示文本：文字不是一次性显示，而是按固定间隔
 * 逐个字符（按 Unicode 码点，正确支持中文与 emoji）出现。基于 JavaFX
 * {@link Timeline} 实现，运行在 UI 线程，不会阻塞 JavaFX UI Thread。</p>
 *
 * <p>用法：</p>
 * <pre>{@code
 * TypewriterEffect tw = new TypewriterEffect();
 * tw.start("晚上好呀～", textLabel::setText, () -> System.out.println("done"));
 * // 点击对话框时立即显示完整文本：
 * tw.skip();
 * }</pre>
 */
public final class TypewriterEffect {

    /** 默认每字符间隔（40ms，约 25 字/秒，符合阅读节奏）。 */
    public static final Duration DEFAULT_CHAR_INTERVAL = Duration.millis(40);

    /** 每字符间隔。 */
    private Duration charInterval;

    /** 底层 Timeline。 */
    private Timeline timeline;

    /** 逐字回调。 */
    private Consumer<String> onPartial;

    /** 完成回调。 */
    private Runnable onComplete;

    /** 完整文本。 */
    private String fullText;

    /** 是否正在打印。 */
    private boolean active;

    /**
     * 使用默认速度构造。
     */
    public TypewriterEffect() {
        this(DEFAULT_CHAR_INTERVAL);
    }

    /**
     * 使用自定义速度构造。
     *
     * @param charInterval 每个字符的间隔
     */
    public TypewriterEffect(Duration charInterval) {
        this.charInterval = charInterval == null ? DEFAULT_CHAR_INTERVAL : charInterval;
    }

    /**
     * 动态设置文字速度（每字符间隔）。
     *
     * @param charInterval 每字符间隔；为 {@code null} 时使用默认值
     */
    public void setInterval(Duration charInterval) {
        this.charInterval = charInterval == null ? DEFAULT_CHAR_INTERVAL : charInterval;
    }

    /**
     * 开始逐字打印一段文本。
     *
     * @param text       完整文本
     * @param onPartial  每追加一个字符时回调（参数为当前已显示的部分文本）
     * @param onComplete 全部打印完成后的回调，可为 {@code null}
     */
    public void start(String text, Consumer<String> onPartial, Runnable onComplete) {
        stop();
        this.fullText = text == null ? "" : text;
        this.onPartial = onPartial;
        this.onComplete = onComplete;

        if (this.fullText.isEmpty()) {
            if (onPartial != null) {
                onPartial.accept("");
            }
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        int[] codePoints = fullText.codePoints().toArray();
        StringBuilder sb = new StringBuilder(codePoints.length);
        int[] index = {0};

        timeline = new Timeline();
        timeline.setCycleCount(codePoints.length);
        timeline.getKeyFrames().add(new KeyFrame(charInterval, event -> {
            sb.appendCodePoint(codePoints[index[0]++]);
            if (onPartial != null) {
                onPartial.accept(sb.toString());
            }
        }));
        timeline.setOnFinished(event -> {
            active = false;
            if (onComplete != null) {
                onComplete.run();
            }
        });

        active = true;
        timeline.play();
    }

    /**
     * 立即显示完整文本（跳过剩余动画）。
     *
     * <p>如果动画已结束或未开始，则不做任何操作。</p>
     */
    public void skip() {
        if (!active) {
            return;
        }
        stop();
        if (onPartial != null) {
            onPartial.accept(fullText);
        }
        if (onComplete != null) {
            onComplete.run();
        }
    }

    /**
     * 停止打印动画（不触发完成回调）。
     */
    public void stop() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
        active = false;
    }

    /**
     * 返回当前是否正在打印。
     *
     * @return 正在打印时为 {@code true}
     */
    public boolean isActive() {
        return active;
    }
}
