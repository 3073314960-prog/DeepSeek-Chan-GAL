package io.github.deepseekchan;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * 应用入口。
 *
 * <p>加载主窗口布局（{@code /fxml/main.fxml}）、应用全局样式表并显示主舞台。
 * 所有具体 UI 逻辑都被拆分到各个控制器中，本类只负责引导（bootstrap）。</p>
 */
public final class App extends Application {

    /** 主窗口默认宽度（像素）。 */
    private static final double DEFAULT_WIDTH = 1200.0;

    /** 主窗口默认高度（像素）。 */
    private static final double DEFAULT_HEIGHT = 800.0;

    /** 主窗口最小宽度（像素）。 */
    private static final double MIN_WIDTH = 980.0;

    /** 主窗口最小高度（像素）。 */
    private static final double MIN_HEIGHT = 660.0;

    /**
     * JavaFX 应用启动回调。
     *
     * @param stage 由 JavaFX 运行时提供的主舞台
     * @throws IOException 当 FXML 资源无法读取时抛出
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/css/main.css")).toExternalForm());
        scene.getStylesheets().add(
                Objects.requireNonNull(getClass().getResource("/css/gal.css")).toExternalForm());

        stage.setTitle("DeepSeek 娘 GAL");
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * 程序入口。JavaFX 启动器会调用 {@link #start(Stage)}。
     *
     * @param args 命令行参数（暂未使用）
     */
    public static void main(String[] args) {
        launch(args);
    }
}
