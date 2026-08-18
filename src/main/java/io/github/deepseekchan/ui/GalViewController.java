package io.github.deepseekchan.ui;

import io.github.deepseekchan.api.DeepSeekClient;
import io.github.deepseekchan.character.CharacterAnimationManager;
import io.github.deepseekchan.character.CharacterExpressionManager;
import io.github.deepseekchan.model.ChatMessage;
import io.github.deepseekchan.model.Conversation;
import io.github.deepseekchan.model.Emotion;
import io.github.deepseekchan.service.ConversationManager;
import io.github.deepseekchan.service.EmotionAnalyzer;
import io.github.deepseekchan.util.ConfigManager;
import io.github.deepseekchan.util.LoggerUtil;
import io.github.deepseekchan.util.TypewriterEffect;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;

/**
 * GAL 主画面控制器。
 *
 * <p>职责：Q 版 DeepSeek 娘立绘、GAL 对话框、底部输入行，以及对接
 * {@link DeepSeekClient} 的流式回复。角色/动画/情绪/打字机/会话持久化逻辑
 * 均委托给各自独立组件，本类只做编排（MVC 中的 Controller）。</p>
 *
 * <p>当前会话与配置由 {@link MainController} 注入，两个模式共享同一份数据。</p>
 */
public final class GalViewController {

    /** 开场问候语。 */
    private static final String GREETING = "晚上好呀～ 今天想和我聊些什么呢？";

    /** 未配置 API Key 时的提示。 */
    private static final String NO_API_KEY_MESSAGE =
            "请先在「设置」中填写 DeepSeek API Key（或环境变量 DEEPSEEK_API_KEY），我才能陪你聊天哦～";

    /** API 出错时展示给用户的友好提示（不含技术细节）。 */
    private static final String API_ERROR_MESSAGE = "连接 DeepSeek 时出现了一点问题……";

    /** 自动标题的最大长度（字符）。 */
    private static final int MAX_TITLE_LENGTH = 24;

    /** 立绘默认占场景高度的比例。 */
    private static final double CHARACTER_HEIGHT_RATIO = 0.66;

    @FXML
    private StackPane galScene;

    @FXML
    private ImageView backgroundImage;

    @FXML
    private ImageView characterImage;

    @FXML
    private Label dialogText;

    @FXML
    private TextField inputField;

    @FXML
    private VBox bubbleLayer;

    private final CharacterExpressionManager expressionManager = new CharacterExpressionManager();
    private final CharacterAnimationManager animationManager = new CharacterAnimationManager();
    private final TypewriterEffect typewriter = new TypewriterEffect();

    /** 流式回复的累计缓冲。 */
    private final StringBuilder streamBuffer = new StringBuilder();

    private ConfigManager configManager;
    private ConversationManager conversationManager;
    private Conversation conversation;
    private DeepSeekClient client;

    /** 角色缩放比例（来自设置）。 */
    private double characterScale = 1.0;

    /** 会话内容变化时的回调，用于刷新侧栏列表。 */
    private Runnable onConversationUpdated;

    /** 是否正在等待流式回复。 */
    private volatile boolean streaming = false;

    /**
     * FXML 加载完成后由 JavaFX 调用。
     */
    @FXML
    private void initialize() {
        expressionManager.preloadAll();
        characterImage.setImage(expressionManager.getCurrentImage());
        bindCharacterSize();
        loadDefaultBackground();

        dialogText.setOnMouseClicked(this::onDialogClick);
        inputField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onSend();
                event.consume();
            }
        });

        typewriter.start(GREETING, dialogText::setText, null);
    }

    /**
     * 注入配置管理器（由 {@link MainController} 在 FXML 加载后调用）。
     */
    public void setConfigManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    /**
     * 注入会话管理器。
     */
    public void setConversationManager(ConversationManager conversationManager) {
        this.conversationManager = conversationManager;
    }

    /**
     * 设置会话内容变化回调。
     */
    public void setOnConversationUpdated(Runnable onConversationUpdated) {
        this.onConversationUpdated = onConversationUpdated;
    }

    /**
     * 载入一个会话到 GAL 画面。
     */
    public void loadConversation(Conversation conversation) {
        this.conversation = conversation;
        typewriter.stop();
        streamBuffer.setLength(0);
        inputField.clear();

        ChatMessage lastAssistant = lastAssistantMessage();
        if (lastAssistant != null) {
            dialogText.setText(lastAssistant.getContent());
            switchEmotion(analyzeEmotion(lastAssistant.getContent()));
        } else {
            switchEmotion(Emotion.NORMAL);
            typewriter.start(GREETING, dialogText::setText, null);
        }
    }

    /**
     * 应用设置：文字速度、角色缩放、待机动画、API 客户端。
     * 由 {@link MainController} 在启动时和设置保存后调用。
     */
    public void applySettings() {
        if (configManager != null) {
            typewriter.setInterval(Duration.millis(configManager.getTextSpeedMs()));
            characterScale = configManager.getCharacterScale();
            if (configManager.isAnimationEnabled()) {
                animationManager.startIdle(characterImage);
            } else {
                animationManager.stopIdle();
                characterImage.setTranslateY(0);
            }
        }
        updateCharacterSize();
        initClient();
    }

    /**
     * 根据配置初始化 DeepSeek 客户端；未配置 Key 时保持 {@code null}。
     */
    private void initClient() {
        if (configManager == null) {
            client = null;
            return;
        }
        configManager.getApiKey().ifPresentOrElse(
                key -> client = new DeepSeekClient(key, configManager.getBaseUrl(), configManager.getModel()),
                () -> client = null);
    }

    /**
     * 绑定角色立绘尺寸，使其随窗口大小与缩放比例自适应。
     */
    private void bindCharacterSize() {
        galScene.heightProperty().addListener((obs, oldHeight, newHeight) -> updateCharacterSize());
    }

    /**
     * 根据当前场景高度与缩放比例更新立绘尺寸。
     */
    private void updateCharacterSize() {
        double h = galScene.getHeight();
        characterImage.setFitHeight(Math.max(120.0, h * CHARACTER_HEIGHT_RATIO) * characterScale);
    }

    /**
     * 加载默认背景图（若存在），以 cover 方式铺满 GAL 场景；
     * 缺失时保留 CSS 海洋渐变。
     */
    private void loadDefaultBackground() {
        URL url = getClass().getResource("/assets/backgrounds/ocean_background.png");
        if (url == null) {
            return;
        }
        galScene.setStyle(String.format(
                "-fx-background-image: url('%s');"
                        + "-fx-background-size: cover;"
                        + "-fx-background-position: center center;"
                        + "-fx-background-repeat: no-repeat;",
                url.toExternalForm()));
    }

    /**
     * 点击「发送」时调用。
     */
    @FXML
    private void onSend() {
        String text = inputField.getText();
        if (text == null || text.isBlank() || streaming || conversation == null) {
            return;
        }
        inputField.clear();
        conversation.addMessage(ChatMessage.user(text));
        maybeAutoTitle();
        persistConversation();

        if (client == null) {
            speak(NO_API_KEY_MESSAGE, Emotion.NORMAL);
            return;
        }

        switchEmotion(Emotion.THINKING);
        streamBuffer.setLength(0);
        dialogText.setText("……");
        streaming = true;

        client.streamMessage(conversation.getMessages(), this::onStreamToken)
                .whenComplete((unused, error) -> Platform.runLater(() -> {
                    streaming = false;
                    if (error != null) {
                        handleApiError(error);
                    } else {
                        handleStreamComplete();
                    }
                }));
    }

    /**
     * 流式 token 回调（运行在 HttpClient 线程，需切回 FX 线程）。
     */
    private void onStreamToken(String token) {
        Platform.runLater(() -> {
            streamBuffer.append(token);
            dialogText.setText(streamBuffer.toString());
        });
    }

    /**
     * 流式回复完成：记录助手消息、持久化并切换表情。
     */
    private void handleStreamComplete() {
        String full = streamBuffer.toString();
        if (!full.isBlank()) {
            conversation.addMessage(ChatMessage.assistant(full));
            persistConversation();
        }
        switchEmotion(analyzeEmotion(full));
    }

    /**
     * API 出错：记录真实错误到日志，展示友好提示并切换 SAD 表情。
     */
    private void handleApiError(Throwable error) {
        LoggerUtil.getLogger().log(Level.SEVERE, "DeepSeek API 调用失败", error);
        switchEmotion(Emotion.SAD);
        typewriter.start(API_ERROR_MESSAGE, dialogText::setText, null);
    }

    /**
     * 让角色「说出」一段固定文本：切换表情 + 逐字打印。
     */
    private void speak(String text, Emotion emotion) {
        switchEmotion(emotion);
        typewriter.start(text, dialogText::setText, null);
    }

    /**
     * 分析文本情绪；关闭自动表情时恒为 NORMAL。
     */
    private Emotion analyzeEmotion(String text) {
        if (configManager != null && configManager.isAutoEmotionEnabled()) {
            return EmotionAnalyzer.analyze(text);
        }
        return Emotion.NORMAL;
    }

    /**
     * 切换角色表情；表情变化时使用淡入淡出过渡。
     */
    private void switchEmotion(Emotion emotion) {
        if (emotion == expressionManager.getEmotion()) {
            characterImage.setImage(expressionManager.getCurrentImage());
            return;
        }
        animationManager.playExpressionTransition(characterImage, () -> {
            expressionManager.setEmotion(emotion);
            characterImage.setImage(expressionManager.getCurrentImage());
        });
    }

    /**
     * 点击对话框时，若正在逐字打印则立即显示完整文本。
     */
    @FXML
    private void onDialogClick(MouseEvent event) {
        if (typewriter.isActive()) {
            typewriter.skip();
        }
    }

    /**
     * 会话还是默认标题时，用第一条用户消息自动命名。
     */
    private void maybeAutoTitle() {
        if (conversation == null || !conversation.isDefaultTitle()) {
            return;
        }
        for (ChatMessage message : conversation.getMessages()) {
            if (ChatMessage.ROLE_USER.equals(message.getRole())) {
                String content = message.getContent().replace('\n', ' ').trim();
                String title = content.length() > MAX_TITLE_LENGTH
                        ? content.substring(0, MAX_TITLE_LENGTH) + "…"
                        : content;
                conversation.setTitle(title.isEmpty() ? Conversation.DEFAULT_TITLE : title);
                return;
            }
        }
    }

    /**
     * 持久化当前会话并通知侧栏刷新。
     */
    private void persistConversation() {
        if (conversationManager == null || conversation == null) {
            return;
        }
        try {
            conversationManager.saveConversation(conversation);
        } catch (IOException e) {
            LoggerUtil.getLogger().log(Level.WARNING, "保存会话失败", e);
        }
        if (onConversationUpdated != null) {
            onConversationUpdated.run();
        }
    }

    /**
     * 返回当前会话中最后一条助手消息；没有时为 {@code null}。
     */
    private ChatMessage lastAssistantMessage() {
        if (conversation == null) {
            return null;
        }
        for (int i = conversation.getMessages().size() - 1; i >= 0; i--) {
            ChatMessage message = conversation.getMessages().get(i);
            if (ChatMessage.ROLE_ASSISTANT.equals(message.getRole())) {
                return message;
            }
        }
        return null;
    }
}
