package io.github.deepseekchan.service;

import io.github.deepseekchan.model.Conversation;
import io.github.deepseekchan.util.JsonUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * 会话管理器：负责会话的创建、保存、删除、读取与列表。
 *
 * <p>第一版使用 JSON 文件持久化，目录为 {@code userData/conversations/}
 * （已被 .gitignore 忽略，不会提交聊天记录）。以后可平滑升级为 SQLite。</p>
 */
public final class ConversationManager {

    /** 会话存储目录默认路径（相对工作目录）。 */
    private static final String DEFAULT_DIRECTORY = "userData/conversations";

    private final Path directory;

    /**
     * 使用默认目录构造。
     */
    public ConversationManager() {
        this(Path.of(DEFAULT_DIRECTORY));
    }

    /**
     * 使用指定目录构造（便于测试）。
     *
     * @param directory 会话存储目录
     */
    public ConversationManager(Path directory) {
        this.directory = directory;
    }

    /**
     * 创建一个新会话并立即持久化。
     *
     * @param title 标题；为空时使用默认标题
     * @return 新会话
     * @throws IOException 写入失败时抛出
     */
    public Conversation createConversation(String title) throws IOException {
        Conversation conversation = Conversation.newConversation(title);
        saveConversation(conversation);
        return conversation;
    }

    /**
     * 保存（覆盖写）一个会话到 JSON 文件。
     *
     * @param conversation 会话
     * @throws IOException 写入失败时抛出
     */
    public void saveConversation(Conversation conversation) throws IOException {
        if (conversation == null || conversation.getId() == null) {
            throw new IllegalArgumentException("会话缺少 id，无法保存");
        }
        Files.createDirectories(directory);
        Path file = directory.resolve(conversation.getId() + ".json");
        JsonUtil.mapper().writeValue(file.toFile(), conversation);
    }

    /**
     * 删除指定 id 的会话文件。
     *
     * @param id 会话 id
     * @throws IOException 删除失败时抛出
     */
    public void deleteConversation(String id) throws IOException {
        Files.deleteIfExists(directory.resolve(id + ".json"));
    }

    /**
     * 读取指定 id 的会话。
     *
     * @param id 会话 id
     * @return 会话；不存在或解析失败时为 {@link Optional#empty()}
     */
    public Optional<Conversation> loadConversation(String id) {
        Path file = directory.resolve(id + ".json");
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(JsonUtil.mapper().readValue(file.toFile(), Conversation.class));
        } catch (IOException e) {
            return Optional.empty();
        }
    }

    /**
     * 列出所有会话，按更新时间倒序（最近更新在前）。
     *
     * @return 会话列表（可能为空）
     */
    public List<Conversation> listConversations() {
        List<Conversation> conversations = new ArrayList<>();
        if (!Files.isDirectory(directory)) {
            return conversations;
        }
        try (Stream<Path> files = Files.list(directory)) {
            files.filter(path -> path.getFileName().toString().endsWith(".json"))
                    .forEach(path -> {
                        try {
                            conversations.add(
                                    JsonUtil.mapper().readValue(path.toFile(), Conversation.class));
                        } catch (IOException ignored) {
                            // 跳过损坏的会话文件
                        }
                    });
        } catch (IOException ignored) {
            // 目录不可读时返回空列表
        }
        conversations.sort(Comparator.comparing(
                Conversation::getUpdatedAt,
                Comparator.nullsLast(Comparator.reverseOrder())));
        return conversations;
    }
}
