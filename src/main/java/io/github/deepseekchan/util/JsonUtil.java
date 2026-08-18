package io.github.deepseekchan.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * 全局共享的 Jackson {@link ObjectMapper}。
 *
 * <p>统一注册 Java 时间模块并把时间序列化为 ISO-8601 字符串（而不是数字），
 * 供会话持久化等场景使用。所有模块共享同一个线程安全的实例。</p>
 */
public final class JsonUtil {

    private static final ObjectMapper MAPPER = createMapper();

    private JsonUtil() {
        // 工具类
    }

    private static ObjectMapper createMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    /**
     * 返回共享的 ObjectMapper。
     *
     * @return ObjectMapper 实例
     */
    public static ObjectMapper mapper() {
        return MAPPER;
    }
}
