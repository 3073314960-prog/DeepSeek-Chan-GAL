package io.github.deepseekchan.ui;

import io.github.deepseekchan.model.Conversation;
import io.github.deepseekchan.service.ConversationManager;
import io.github.deepseekchan.util.ConfigManager;
import io.github.deepseekchan.util.LoggerUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;

/**
 * 主窗口控制器。
 *
 * <p>只负责「外层布局」的交互：左侧会话列表（新建/选择/重命名/删除）、设置、关于。
 * 中间 GAL 主画面由 {@link GalViewController} 独立管理，会话数据统一由
 * {@link ConversationManager} 持久化、设置统一由 {@link ConfigManager} 管理，
 * 两个模式共享同一份数据。</p>
 */
public final class MainController {

    /** 侧栏时间显示格式。 */
    private static final DateTimeFormatter TIME_FORMATTER =
            DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(ZoneId.systemDefault());

    @FXML
    private ListView<Conversation> sessionListView;

    @FXML
    private GalViewController galViewController;

    private final ConversationManager conversationManager = new ConversationManager();
    private final ConfigManager configManager = new ConfigManager();

    /** 当前已载入 GAL 画面的会话 id（避免刷新时重复载入、打断流式输出）。 */
    private String loadedConversationId;

    /**
     * FXML 加载完成后由 JavaFX 调用，初始化左侧栏与会话列表。
     */
    @FXML
    private void initialize() {
        galViewController.setConversationManager(conversationManager);
        galViewController.setConfigManager(configManager);
        galViewController.setOnConversationUpdated(this::refreshSessionList);

        sessionListView.setCellFactory(listView -> new ConversationCell());

        sessionListView.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldValue, selected) -> {
                    if (selected == null || selected.getId().equals(loadedConversationId)) {
                        return;
                    }
                    loadedConversationId = selected.getId();
                    galViewController.loadConversation(selected);
                });

        ContextMenu menu = new ContextMenu();
        MenuItem renameItem = new MenuItem("重命名");
        renameItem.setOnAction(event -> renameSelected());
        MenuItem deleteItem = new MenuItem("删除");
        deleteItem.setOnAction(event -> deleteSelected());
        menu.getItems().addAll(renameItem, deleteItem);
        sessionListView.setContextMenu(menu);

        refreshSessionList();
        if (sessionListView.getItems().isEmpty()) {
            newConversation();
        } else {
            selectAndLoad(sessionListView.getItems().get(0));
        }
        galViewController.applySettings();
    }

    /**
     * 重新从磁盘读取会话列表并刷新侧栏，尽量保持当前会话选中。
     */
    private void refreshSessionList() {
        List<Conversation> conversations = conversationManager.listConversations();
        sessionListView.getItems().setAll(conversations);
        if (loadedConversationId != null) {
            for (Conversation conversation : conversations) {
                if (conversation.getId().equals(loadedConversationId)) {
                    sessionListView.getSelectionModel().select(conversation);
                    break;
                }
            }
        }
        sessionListView.refresh();
    }

    /**
     * 点击「新会话」时调用。
     */
    @FXML
    private void onNewSession() {
        newConversation();
    }

    /**
     * 创建新会话并载入。
     */
    private void newConversation() {
        try {
            Conversation conversation = conversationManager.createConversation(Conversation.DEFAULT_TITLE);
            selectAndLoad(conversation);
        } catch (IOException e) {
            showError("新建会话失败", e);
        }
    }

    /**
     * 选中并载入指定会话。
     */
    private void selectAndLoad(Conversation conversation) {
        loadedConversationId = conversation.getId();
        refreshSessionList();
        sessionListView.getSelectionModel().select(conversation);
        galViewController.loadConversation(conversation);
    }

    /**
     * 重命名当前选中的会话。
     */
    private void renameSelected() {
        Conversation conversation = sessionListView.getSelectionModel().getSelectedItem();
        if (conversation == null) {
            return;
        }
        TextInputDialog dialog = new TextInputDialog(conversation.getTitle());
        dialog.setTitle("重命名");
        dialog.setHeaderText("为会话起个新名字");
        dialog.setContentText("标题：");
        dialog.showAndWait().ifPresent(title -> {
            String trimmed = title == null ? "" : title.trim();
            if (!trimmed.isEmpty()) {
                conversation.setTitle(trimmed);
                save(conversation);
                refreshSessionList();
            }
        });
    }

    /**
     * 删除当前选中的会话。
     */
    private void deleteSelected() {
        Conversation conversation = sessionListView.getSelectionModel().getSelectedItem();
        if (conversation == null) {
            return;
        }
        try {
            conversationManager.deleteConversation(conversation.getId());
        } catch (IOException e) {
            showError("删除会话失败", e);
            return;
        }
        loadedConversationId = null;
        refreshSessionList();
        if (sessionListView.getItems().isEmpty()) {
            newConversation();
        } else {
            selectAndLoad(sessionListView.getItems().get(0));
        }
    }

    /**
     * 保存会话，失败时提示。
     */
    private void save(Conversation conversation) {
        try {
            conversationManager.saveConversation(conversation);
        } catch (IOException e) {
            showError("保存会话失败", e);
        }
    }

    /**
     * 弹出错误提示（记录日志，不向普通用户暴露堆栈）。
     */
    private void showError(String header, Exception e) {
        LoggerUtil.getLogger().log(Level.WARNING, header, e);
        Alert alert = new Alert(Alert.AlertType.ERROR,
                e.getMessage() == null ? "" : e.getMessage(), ButtonType.OK);
        alert.setTitle("错误");
        alert.setHeaderText(header);
        alert.showAndWait();
    }

    /**
     * 点击「设置」：打开设置对话框，保存后应用设置。
     */
    @FXML
    private void onSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/settings.fxml"));
            Parent root = loader.load();
            SettingsController controller = loader.getController();
            controller.setConfigManager(configManager);

            Stage stage = new Stage();
            stage.setTitle("设置");
            Scene scene = new Scene(root, 540, 680);
            scene.getStylesheets().add(Objects.requireNonNull(
                    getClass().getResource("/css/settings.css")).toExternalForm());
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(sessionListView.getScene().getWindow());
            stage.showAndWait();

            if (controller.isSaved()) {
                galViewController.applySettings();
            }
        } catch (IOException e) {
            showError("打开设置失败", e);
        }
    }

    /**
     * 点击「关于」时调用，展示免责声明。
     */
    @FXML
    private void onAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "", ButtonType.OK);
        alert.setTitle("关于");
        alert.setHeaderText("DeepSeek 娘 GAL");
        alert.setContentText("一个可爱的开源 GAL 风格桌面客户端，由 DeepSeek AI 驱动。\n\n"
                + "Unofficial fan-made open source project.\n"
                + "本项目与 DeepSeek 官方不存在隶属、合作或授权关系。\n"
                + "DeepSeek 及相关商标归其各自权利人所有。");
        alert.showAndWait();
    }

    /**
     * 会话列表单元格：显示标题 + 最后更新时间。
     */
    private static final class ConversationCell extends ListCell<Conversation> {
        @Override
        protected void updateItem(Conversation item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
                return;
            }
            Label title = new Label(item.getTitle());
            title.getStyleClass().add("session-title");

            Label time = new Label(formatTime(item.getUpdatedAt()));
            time.getStyleClass().add("session-time");

            VBox box = new VBox(2);
            box.getChildren().addAll(title, time);
            setGraphic(box);
        }
    }

    /**
     * 格式化时间戳为短时间字符串。
     */
    private static String formatTime(Instant instant) {
        return instant == null ? "" : TIME_FORMATTER.format(instant);
    }
}
