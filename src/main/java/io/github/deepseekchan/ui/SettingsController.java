package io.github.deepseekchan.ui;

import io.github.deepseekchan.util.ConfigManager;
import io.github.deepseekchan.util.LoggerUtil;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

/**
 * 设置页面控制器。
 *
 * <p>负责加载/保存应用设置。API Key 使用 {@link PasswordField} 输入，
 * 且绝不写入日志。保存成功后由 {@link MainController} 调用
 * {@link GalViewController#applySettings()} 使设置生效。</p>
 */
public final class SettingsController {

    @FXML
    private PasswordField apiKeyField;

    @FXML
    private ComboBox<String> modelField;

    @FXML
    private Slider textSpeedSlider;

    @FXML
    private Label textSpeedValue;

    @FXML
    private Slider scaleSlider;

    @FXML
    private Label scaleValue;

    @FXML
    private ComboBox<String> themeField;

    @FXML
    private CheckBox animationCheck;

    @FXML
    private CheckBox autoEmotionCheck;

    @FXML
    private CheckBox bgmCheck;

    @FXML
    private CheckBox soundCheck;

    @FXML
    private TextField backgroundField;

    private ConfigManager configManager;
    private boolean saved = false;

    /**
     * 注入配置管理器。
     *
     * @param configManager 配置管理器
     */
    public void setConfigManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    /**
     * 返回本次设置是否已保存。
     *
     * @return 保存过为 {@code true}
     */
    public boolean isSaved() {
        return saved;
    }

    /**
     * FXML 加载完成后由 JavaFX 调用。
     */
    @FXML
    private void initialize() {
        modelField.getItems().addAll("deepseek-chat", "deepseek-reasoner");
        themeField.getItems().addAll("ocean");
        themeField.getSelectionModel().select(0);

        textSpeedSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                textSpeedValue.setText(String.format("%.0f 毫秒/字符", newVal.doubleValue())));
        scaleSlider.valueProperty().addListener((obs, oldVal, newVal) ->
                scaleValue.setText(String.format("%.0f%%", newVal.doubleValue() * 100)));

        loadValues();
    }

    /**
     * 把当前配置载入表单。
     */
    private void loadValues() {
        if (configManager == null) {
            return;
        }
        configManager.getApiKey().ifPresent(apiKeyField::setText);
        modelField.setValue(configManager.getModel());
        textSpeedSlider.setValue(configManager.getTextSpeedMs());
        scaleSlider.setValue(configManager.getCharacterScale());
        themeField.setValue(configManager.getTheme());
        animationCheck.setSelected(configManager.isAnimationEnabled());
        autoEmotionCheck.setSelected(configManager.isAutoEmotionEnabled());
        bgmCheck.setSelected(configManager.isBgmEnabled());
        soundCheck.setSelected(configManager.isSoundEnabled());
        configManager.getBackgroundImage().ifPresent(backgroundField::setText);
    }

    /**
     * 点击「保存」：写回配置并关闭窗口。
     */
    @FXML
    private void onSave() {
        if (configManager == null) {
            return;
        }
        configManager.setApiKey(apiKeyField.getText());
        configManager.setModel(modelField.getValue());
        configManager.setTextSpeedMs(textSpeedSlider.getValue());
        configManager.setCharacterScale(scaleSlider.getValue());
        configManager.setTheme(themeField.getValue());
        configManager.setAnimationEnabled(animationCheck.isSelected());
        configManager.setAutoEmotionEnabled(autoEmotionCheck.isSelected());
        configManager.setBgmEnabled(bgmCheck.isSelected());
        configManager.setSoundEnabled(soundCheck.isSelected());
        configManager.setBackgroundImage(backgroundField.getText());
        try {
            configManager.save();
            saved = true;
            close();
        } catch (IOException e) {
            LoggerUtil.getLogger().log(Level.SEVERE, "保存设置失败", e);
            Alert alert = new Alert(Alert.AlertType.ERROR,
                    e.getMessage() == null ? "" : e.getMessage(), ButtonType.OK);
            alert.setTitle("错误");
            alert.setHeaderText("保存设置失败");
            alert.showAndWait();
        }
    }

    /**
     * 点击「取消」：不保存直接关闭。
     */
    @FXML
    private void onCancel() {
        close();
    }

    /**
     * 浏览选择背景图片。
     */
    @FXML
    private void onBrowseBackground() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择背景图片");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "图片", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.webp", "*.bmp"));
        File file = chooser.showOpenDialog(backgroundField.getScene().getWindow());
        if (file != null) {
            backgroundField.setText(file.getAbsolutePath());
        }
    }

    /**
     * 关闭设置窗口。
     */
    private void close() {
        Stage stage = (Stage) apiKeyField.getScene().getWindow();
        if (stage != null) {
            stage.close();
        }
    }
}
