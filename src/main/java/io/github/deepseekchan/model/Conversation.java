package io.github.deepseekchan.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 一次会话。
 *
 * <p>字段：{@code id}、{@code title}、{@code createdAt}、{@code updatedAt}、
 * {@code messages}。会话以 JSON 文件持久化（见 {@code ConversationManager}）。</p>
 */
public final class Conversation {

    /** 默认会话标题。 */
    public static final String DEFAULT_TITLE = "新会话";

    private String id;
    private String title;
    private Instant createdAt;
    private Instant updatedAt;
    private List<ChatMessage> messages = new ArrayList<>();

    /**
     * 无参构造，供 Jackson 反序列化使用。
     */
    public Conversation() {
    }

    /**
     * 创建一个新会话并生成唯一 id。
     *
     * @param title 标题；为空时使用 {@link #DEFAULT_TITLE}
     * @return 新会话
     */
    public static Conversation newConversation(String title) {
        Conversation conversation = new Conversation();
        conversation.id = UUID.randomUUID().toString();
        conversation.title = (title == null || title.isBlank()) ? DEFAULT_TITLE : title;
        Instant now = Instant.now();
        conversation.createdAt = now;
        conversation.updatedAt = now;
        return conversation;
    }

    /**
     * 追加一条消息并刷新 {@code updatedAt}。
     *
     * @param message 消息
     */
    public void addMessage(ChatMessage message) {
        messages.add(message);
        updatedAt = Instant.now();
    }

    /**
     * 判断标题是否为默认标题（未命名）。
     *
     * <p>{@code @JsonIgnore}：这是派生属性，不参与 JSON 序列化，
     * 避免 Jackson 把 {@code isDefaultTitle()} 当成属性写入/读取。</p>
     *
     * @return 是默认标题时为 {@code true}
     */
    @JsonIgnore
    public boolean isDefaultTitle() {
        return title == null || title.isBlank() || DEFAULT_TITLE.equals(title);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<ChatMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatMessage> messages) {
        this.messages = messages == null ? new ArrayList<>() : messages;
    }
}
