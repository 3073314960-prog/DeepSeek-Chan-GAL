package io.github.deepseekchan.character;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.util.Duration;

/**
 * 角色动画管理器。
 *
 * <p>负责 Q 版 DeepSeek 娘的动画，当前包含：</p>
 * <ul>
 *   <li><b>待机动画</b>：非常轻微的上下浮动（幅度 2～5px、周期 2～4 秒）</li>
 *   <li><b>表情切换动画</b>：100～250ms 淡入淡出，避免闪图</li>
 *   <li><b>眨眼动画</b>：第一版仅预留接口，不实现</li>
 * </ul>
 *
 * <p>所有动画均基于 JavaFX Timeline，运行在 JavaFX UI 线程，不额外占用线程资源。</p>
 */
public final class CharacterAnimationManager {

    /** 默认待机浮动幅度（像素），位于规格 2～5px 区间内。 */
    private static final double DEFAULT_IDLE_AMPLITUDE = 3.0;

    /** 默认待机浮动周期（秒），位于规格 2～4s 区间内。 */
    private static final double DEFAULT_IDLE_PERIOD_SECONDS = 3.0;

    /** 表情切换淡出时长。 */
    private static final Duration FADE_OUT = Duration.millis(100);

    /** 表情切换淡入时长（淡出 + 淡入合计 250ms，符合规格）。 */
    private static final Duration FADE_IN = Duration.millis(150);

    /** 待机浮动动画。 */
    private TranslateTransition idleTransition;

    /** 表情切换动画（跟踪淡出阶段）。 */
    private FadeTransition expressionTransition;

    /**
     * 开启待机上下浮动动画，使用默认幅度与周期。
     *
     * @param node 要浮动的节点（通常是角色立绘 ImageView）
     */
    public void startIdle(Node node) {
        startIdle(node, DEFAULT_IDLE_AMPLITUDE, DEFAULT_IDLE_PERIOD_SECONDS);
    }

    /**
     * 开启待机上下浮动动画，可自定义幅度与周期。
     *
     * @param node         要浮动的节点
     * @param amplitudePx  浮动幅度（像素）
     * @param periodSeconds 单次上下往返周期（秒）
     */
    public void startIdle(Node node, double amplitudePx, double periodSeconds) {
        stopIdle();
        node.setTranslateY(0);

        idleTransition = new TranslateTransition(Duration.seconds(periodSeconds), node);
        idleTransition.setByY(-Math.abs(amplitudePx));
        idleTransition.setAutoReverse(true);
        idleTransition.setCycleCount(TranslateTransition.INDEFINITE);
        idleTransition.setInterpolator(Interpolator.EASE_BOTH);
        idleTransition.play();
    }

    /**
     * 停止待机浮动动画。
     */
    public void stopIdle() {
        if (idleTransition != null) {
            idleTransition.stop();
            idleTransition = null;
        }
    }

    /**
     * 播放表情切换淡入淡出动画。
     *
     * <p>先把节点淡出到透明，随后调用 {@code swapImage} 替换立绘，
     * 再淡入回不透明，整体时长约 250ms。</p>
     *
     * @param node      要切换立绘的节点
     * @param swapImage 在淡出完成后执行立绘替换的回调
     */
    public void playExpressionTransition(Node node, Runnable swapImage) {
        if (expressionTransition != null) {
            expressionTransition.stop();
        }
        // 若上一次切换被打断，先复位透明度
        node.setOpacity(1.0);

        FadeTransition fadeOut = new FadeTransition(FADE_OUT, node);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        fadeOut.setOnFinished(event -> {
            if (swapImage != null) {
                swapImage.run();
            }
            FadeTransition fadeIn = new FadeTransition(FADE_IN, node);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        expressionTransition = fadeOut;
        fadeOut.play();
    }

    /**
     * 眨眼动画（预留接口）。
     *
     * <p>第一版不实现，仅保留扩展点，供后续版本接入眨眼动画。</p>
     *
     * @param node 角色眼睛所在节点
     * @return 当前版本恒为 {@code false}
     */
    public boolean startBlink(Node node) {
        return false;
    }
}
