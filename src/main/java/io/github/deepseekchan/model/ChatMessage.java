package io.github.deepseekchan.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.Objects;

/**
 * 一条对话消息。
 *
 * <p>字段：{@code role}（角色）、{@code content}（内容）、{@code timestamp}（时间戳）。
 * 角色取值使用 OpenAI 兼容的字符串：{@code user} / {@code assistant} / {@code system}。
 * 通过 {@link JsonCreator} 支持 Jackson 反序列化，用于会话 JSON 持久化。</p>
 */
public final class ChatMessage {

    /** 角色：用户。 */
    public static final String ROLE_USER = "user";

    /** 角色：助手（DeepSeek）。 */
    public static final String ROLE_ASSISTANT = "assistant";

    /** 角色：系统提示词。 */
    public static final String ROLE_SYSTEM = "system";

    private final String role;
    private final String content;
    private final Instant timestamp;

    /**
     * 构造一条消息（同时作为 Jackson 反序列化的入口）。
     *
     * @param role      角色（{@code user} / {@code assistant} / {@code system}）
     * @param content   消息内容
     * @param timestamp 时间戳；为 {@code null} 时取当前时间
     */
    @JsonCreator
    public ChatMessage(
            @JsonProperty("role") String role,
            @JsonProperty("content") String content,
            @JsonProperty("timestamp") Instant timestamp) {
        this.role = role == null ? ROLE_USER : role;
        this.content = content == null ? "" : content;
        this.timestamp = timestamp == null ? Instant.now() : timestamp;
    }

    /**
     * 创建一条用户消息（时间戳为当前时间）。
     *
     * @param content 消息内容
     * @return 用户消息
     */
    public static ChatMessage user(String content) {
        return new ChatMessage(ROLE_USER, Objects.requireNonNull(content, "content"), Instant.now());
    }

    /**
     * 创建一条助手消息（时间戳为当前时间）。
     *
     * @param content 消息内容
     * @return 助手消息
     */
    public static ChatMessage assistant(String content) {
        return new ChatMessage(ROLE_ASSISTANT, Objects.requireNonNull(content, "content"), Instant.now());
    }

    /**
     * 创建一条系统消息（时间戳为当前时间）。
     *
     * @param content 消息内容
     * @return 系统消息
     */
    public static ChatMessage system(String content) {
        return new ChatMessage(ROLE_SYSTEM, Objects.requireNonNull(content, "content"), Instant.now());
    }

    /**
     * 返回消息角色。
     *
     * @return 角色字符串
     */
    public String getRole() {
        return role;
    }

    /**
     * 返回消息内容。
     *
     * @return 消息内容
     */
    public String getContent() {
        return content;
    }

    /**
     * 返回消息时间戳。
     *
     * @return 时间戳
     */
    public Instant getTimestamp() {
        return timestamp;
    }
}
