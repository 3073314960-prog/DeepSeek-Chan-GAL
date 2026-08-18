package io.github.deepseekchan.model;

/**
 * 角色「Q 版 DeepSeek 娘」的表情枚举。
 *
 * <p>每个枚举值对应一张透明 PNG 角色立绘（位于
 * {@code src/main/resources/assets/character/}）。文件名集中定义在这里，
 * UI 控制器中不写死表情数量，方便以后新增 {@code CRY / EXCITED / ...} 等表情。</p>
 */
public enum Emotion {

    /** 普通 / 默认表情。 */
    NORMAL("deepseek_normal.png", "普通"),

    /** 微笑。 */
    SMILE("deepseek_smile.png", "微笑"),

    /** 开心。 */
    HAPPY("deepseek_happy.png", "开心"),

    /** 害羞。 */
    SHY("deepseek_shy.png", "害羞"),

    /** 思考。 */
    THINKING("deepseek_thinking.png", "思考"),

    /** 惊讶。 */
    SURPRISED("deepseek_surprised.png", "惊讶"),

    /** 疑惑。 */
    CONFUSED("deepseek_confused.png", "疑惑"),

    /** 生气。 */
    ANGRY("deepseek_angry.png", "生气"),

    /** 难过。 */
    SAD("deepseek_sad.png", "难过"),

    /** 困倦。 */
    SLEEPY("deepseek_sleepy.png", "困倦");

    /** 对应立绘资源的文件名（不含目录前缀）。 */
    private final String fileName;

    /** 面向用户的中文显示名。 */
    private final String displayName;

    /**
     * 构造表情枚举值。
     *
     * @param fileName    立绘文件名
     * @param displayName 中文显示名
     */
    Emotion(String fileName, String displayName) {
        this.fileName = fileName;
        this.displayName = displayName;
    }

    /**
     * 返回该表情对应的立绘文件名。
     *
     * @return 文件名，例如 {@code deepseek_normal.png}
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * 返回该表情的中文显示名。
     *
     * @return 例如 {@code 普通}
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * 根据文件名查找对应表情；找不到时回退到 {@link #NORMAL}。
     *
     * @param fileName 立绘文件名
     * @return 匹配的表情，或 {@link #NORMAL}
     */
    public static Emotion fromFileName(String fileName) {
        for (Emotion emotion : values()) {
            if (emotion.fileName.equals(fileName)) {
                return emotion;
            }
        }
        return NORMAL;
    }
}
