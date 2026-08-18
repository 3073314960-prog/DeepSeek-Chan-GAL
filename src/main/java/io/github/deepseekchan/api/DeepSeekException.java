package io.github.deepseekchan.api;

/**
 * DeepSeek API 调用异常。
 *
 * <p>携带面向开发者/日志的真实错误信息。UI 层不应把本异常的堆栈直接展示给
 * 普通用户，而应记录日志并显示友好提示。</p>
 */
public final class DeepSeekException extends RuntimeException {

    /**
     * 构造异常。
     *
     * @param message 错误信息
     */
    public DeepSeekException(String message) {
        super(message);
    }

    /**
     * 构造带原因的异常。
     *
     * @param message 错误信息
     * @param cause   原始异常
     */
    public DeepSeekException(String message, Throwable cause) {
        super(message, cause);
    }
}
