package io.github.deepseekchan.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * 日志工具类。
 *
 * <p>把应用日志写入 {@code logs/app.log}（已被 .gitignore 忽略），
 * 并关闭控制台输出，避免 API Key 等敏感信息意外泄漏到终端。</p>
 *
 * <p>用法：{@code LoggerUtil.getLogger().log(Level.SEVERE, "msg", exception)}</p>
 */
public final class LoggerUtil {

    /** 日志文件名。 */
    private static final String LOG_DIR = "logs";

    /** 日志文件。 */
    private static final String LOG_FILE = "app.log";

    /** 单例 Logger。 */
    private static final Logger LOGGER = Logger.getLogger("deepseek-chan");

    private static volatile boolean initialized = false;

    private LoggerUtil() {
        // 工具类
    }

    /**
     * 返回应用全局 Logger。
     *
     * @return Logger 实例
     */
    public static Logger getLogger() {
        initializeIfNeeded();
        return LOGGER;
    }

    /**
     * 初始化文件日志（懒加载、线程安全、只执行一次）。
     */
    private static synchronized void initializeIfNeeded() {
        if (initialized) {
            return;
        }
        try {
            Path logDir = Path.of(LOG_DIR);
            Files.createDirectories(logDir);
            FileHandler handler = new FileHandler(
                    logDir.resolve(LOG_FILE).toString(),
                    1024 * 1024,   // 单个文件 1MB
                    3,             // 保留 3 个历史文件
                    true);         // 追加写
            handler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(handler);
            LOGGER.setLevel(Level.INFO);
            LOGGER.setUseParentHandlers(false);
        } catch (IOException ex) {
            // 无法写文件时退回控制台，但不影响应用运行
            LOGGER.setUseParentHandlers(true);
            LOGGER.log(Level.WARNING, "无法初始化日志文件 logs/app.log", ex);
        }
        initialized = true;
    }
}
