package io.github.deepseekchan.service;

import io.github.deepseekchan.model.ChatMessage;
import io.github.deepseekchan.model.Conversation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * {@link ConversationManager} 的持久化测试（使用临时目录，不污染真实数据）。
 */
class ConversationManagerTest {

    @TempDir
    Path tempDir;

    @Test
    void createAndLoadConversation() throws Exception {
        ConversationManager cm = new ConversationManager(tempDir);
        Conversation c = cm.createConversation("测试会话");
        c.addMessage(ChatMessage.user("你好"));
        cm.saveConversation(c);

        Conversation loaded = cm.loadConversation(c.getId()).orElseThrow();
        assertEquals("测试会话", loaded.getTitle());
        assertEquals(1, loaded.getMessages().size());
        assertEquals("你好", loaded.getMessages().get(0).getContent());
        assertEquals("user", loaded.getMessages().get(0).getRole());
    }

    @Test
    void messageRoundTripsTimestamp() throws Exception {
        ConversationManager cm = new ConversationManager(tempDir);
        Conversation c = cm.createConversation("x");
        c.addMessage(ChatMessage.assistant("回复"));
        cm.saveConversation(c);

        ChatMessage m = cm.loadConversation(c.getId()).orElseThrow().getMessages().get(0);
        assertEquals("assistant", m.getRole());
        assertEquals("回复", m.getContent());
        assertNotNull(m.getTimestamp());
    }

    @Test
    void listConversationsReturnsAll() throws Exception {
        ConversationManager cm = new ConversationManager(tempDir);
        cm.createConversation("A");
        cm.createConversation("B");
        assertEquals(2, cm.listConversations().size());
    }

    @Test
    void listConversationsEmptyWhenNoFiles() {
        ConversationManager cm = new ConversationManager(tempDir.resolve("empty-dir"));
        assertTrue(cm.listConversations().isEmpty());
    }

    @Test
    void deleteConversationRemovesFile() throws Exception {
        ConversationManager cm = new ConversationManager(tempDir);
        Conversation c = cm.createConversation("待删除");
        cm.deleteConversation(c.getId());
        assertTrue(cm.loadConversation(c.getId()).isEmpty());
        assertTrue(cm.listConversations().isEmpty());
    }

    @Test
    void loadMissingConversationReturnsEmpty() {
        ConversationManager cm = new ConversationManager(tempDir);
        assertFalse(cm.loadConversation("no-such-id").isPresent());
    }

    @Test
    void defaultTitleAppliedWhenBlank() throws Exception {
        ConversationManager cm = new ConversationManager(tempDir);
        Conversation c = cm.createConversation(null);
        assertEquals(Conversation.DEFAULT_TITLE, c.getTitle());
        assertTrue(c.isDefaultTitle());
    }

    @Test
    void newestConversationListedFirst() throws Exception {
        ConversationManager cm = new ConversationManager(tempDir);
        Conversation older = cm.createConversation("旧会话");
        Thread.sleep(5); // 确保时间戳不同
        Conversation newer = cm.createConversation("新会话");
        cm.saveConversation(newer); // 刷新 newer.updatedAt

        List<Conversation> list = cm.listConversations();
        assertEquals(2, list.size());
        assertEquals("新会话", list.get(0).getTitle());
    }
}
