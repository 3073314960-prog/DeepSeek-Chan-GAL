package io.github.deepseekchan.character;

import io.github.deepseekchan.model.Emotion;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Q 版 DeepSeek 娘立绘的加载与缓存管理器。
 *
 * <p>支持两种立绘来源：</p>
 * <ol>
 *   <li><b>表情图集</b>：一张图（{@code deepseek_sheet.png}）按网格包含多个表情。
 *       默认网格为 5 列 × 2 行，共 10 个表情，顺序与 {@link Emotion} 枚举的
 *       声明顺序一致（第一排 normal/smile/happy/shy/thinking，
 *       第二排 surprised/confused/angry/sad/sleepy）。加载时按网格裁剪并缓存。</li>
 *   <li><b>独立立绘</b>：{@code deepseek_&lt;表情&gt;.png}，用于图集之外的新表情
 *       （如 cry/excited 等）或图集缺失时的回退。</li>
 * </ol>
 *
 * <p>对 {@link Image} 做缓存，避免重复加载；表情数量不写死在 UI 控制器里。</p>
 */
public final class CharacterExpressionManager {

    /** 立绘资源目录（classpath 前缀）。 */
    private static final String CHARACTER_DIR = "/assets/character/";

    /** 表情图集文件名。 */
    private static final String ATLAS_FILE = "deepseek_sheet.png";

    /** 图集网格列数。 */
    private static final int ATLAS_COLS = 5;

    /** 图集网格行数。 */
    private static final int ATLAS_ROWS = 2;

    /** 立绘缓存，按表情索引。 */
    private final Map<Emotion, Image> cache = new EnumMap<>(Emotion.class);

    /** 图集缓存（懒加载，失败为 null）。 */
    private Image atlasImage;

    /** 是否已尝试加载过图集。 */
    private boolean atlasTried = false;

    /** 当前表情。 */
    private Emotion currentEmotion = Emotion.NORMAL;

    /**
     * 设置当前表情。
     *
     * @param emotion 目标表情，不允许为 {@code null}
     */
    public void setEmotion(Emotion emotion) {
        this.currentEmotion = Objects.requireNonNull(emotion, "emotion");
    }

    /**
     * 返回当前表情。
     *
     * @return 当前表情
     */
    public Emotion getEmotion() {
        return currentEmotion;
    }

    /**
     * 返回指定表情的立绘图片，优先命中缓存。
     *
     * @param emotion 目标表情
     * @return 立绘图片；资源缺失且无回退时可能为 {@code null}
     */
    public Image getImage(Emotion emotion) {
        Objects.requireNonNull(emotion, "emotion");
        return cache.computeIfAbsent(emotion, this::loadEmotion);
    }

    /**
     * 返回当前表情的立绘图片。
     *
     * @return 当前立绘图片
     */
    public Image getCurrentImage() {
        return getImage(currentEmotion);
    }

    /**
     * 预加载所有表情立绘，便于快速切换、避免首次切换时的加载卡顿。
     */
    public void preloadAll() {
        for (Emotion emotion : Emotion.values()) {
            getImage(emotion);
        }
    }

    /**
     * 加载某个表情的立绘：优先从图集裁剪，超出网格或图集缺失时回退独立文件。
     */
    private Image loadEmotion(Emotion emotion) {
        int cellIndex = emotion.ordinal();
        if (cellIndex < ATLAS_COLS * ATLAS_ROWS) {
            Image atlas = getAtlas();
            if (atlas != null) {
                Image cell = cropCell(atlas, cellIndex % ATLAS_COLS, cellIndex / ATLAS_COLS);
                if (cell != null) {
                    return cell;
                }
            }
        }
        // 回退：独立文件（图集之外的扩展表情，或图集缺失时）
        Image single = loadImage(CHARACTER_DIR + emotion.getFileName());
        if (single == null && emotion != Emotion.NORMAL) {
            single = loadImage(CHARACTER_DIR + Emotion.NORMAL.getFileName());
        }
        return single;
    }

    /**
     * 懒加载并缓存图集。
     */
    private Image getAtlas() {
        if (!atlasTried) {
            atlasTried = true;
            atlasImage = loadImage(CHARACTER_DIR + ATLAS_FILE);
        }
        return atlasImage;
    }

    /**
     * 从图集裁剪指定网格位置的一格。
     *
     * @param atlas 图集
     * @param col   列（从 0 开始）
     * @param row   行（从 0 开始）
     * @return 裁剪出的立绘；越界或为空时为 {@code null}
     */
    private Image cropCell(Image atlas, int col, int row) {
        int cellW = (int) Math.floor(atlas.getWidth() / ATLAS_COLS);
        int cellH = (int) Math.floor(atlas.getHeight() / ATLAS_ROWS);
        if (cellW <= 0 || cellH <= 0) {
            return null;
        }
        int x = col * cellW;
        int y = row * cellH;
        int maxX = Math.min(x + cellW, (int) atlas.getWidth());
        int maxY = Math.min(y + cellH, (int) atlas.getHeight());
        int width = maxX - x;
        int height = maxY - y;
        if (width <= 0 || height <= 0) {
            return null;
        }

        PixelReader reader = atlas.getPixelReader();
        WritableImage cell = new WritableImage(width, height);
        PixelWriter writer = cell.getPixelWriter();
        for (int py = 0; py < height; py++) {
            for (int px = 0; px < width; px++) {
                writer.setArgb(px, py, reader.getArgb(x + px, y + py));
            }
        }
        return cell;
    }

    /**
     * 从 classpath 同步读取一张 PNG；失败返回 {@code null}。
     */
    private Image loadImage(String path) {
        try (InputStream in = CharacterExpressionManager.class.getResourceAsStream(path)) {
            if (in == null) {
                return null;
            }
            // 同步加载（requestedWidth/Height 为 0 表示使用原始尺寸）
            return new Image(in, 0, 0, true, true);
        } catch (Exception ex) {
            return null;
        }
    }
}
