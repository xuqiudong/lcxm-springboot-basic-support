package cn.xuqiudong.basic.third.common.util;

import cn.xuqiudong.basic.third.common.exception.ThirdException;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * third 模块内部使用的 JSON 序列化工具。
 *
 * <p>映射器在类初始化阶段完成配置，后续只执行线程安全的序列化操作。</p>
 *
 * @author Vic.xu
 * @since 2026-11-26
 */
public final class ThirdJsonUtil {

    private static final ObjectMapper OBJECT_MAPPER = createObjectMapper();

    private ThirdJsonUtil() {
    }

    /**
     * 将对象序列化为 JSON。
     *
     * @param value 待序列化对象
     * @return JSON 字符串；对象为 {@code null} 时返回 {@code null}
     * @throws ThirdException 对象无法序列化时抛出
     */
    public static String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new ThirdException("third json serialization failed", e);
        }
    }

    /**
     * 创建模块内部固定配置的 JSON 映射器。
     *
     * @return 已完成配置的映射器
     */
    private static ObjectMapper createObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.setDefaultPropertyInclusion(JsonInclude.Include.NON_NULL);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        return objectMapper;
    }
}
