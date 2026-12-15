package cn.xuqiudong.basic.framework.code2text.cache.event;

import cn.xuqiudong.basic.framework.code2text.cache.Code2TextCacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

import java.nio.charset.StandardCharsets;

/**
 * Code2Text Redis 缓存失效消息监听器。
 *
 * <p>接收其他节点广播的失效消息并清理当前节点管理的缓存，不再发布 Spring
 * 失效事件，避免节点间重复广播。</p>
 *
 * @author Vic.xu
 * @since 2026-01-15
 */
public class Code2TextRedisEvictListener implements MessageListener {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(Code2TextRedisEvictListener.class);

    /**
     * 当前节点的 Code2Text 缓存管理器。
     */
    private final Code2TextCacheManager cacheManager;

    /**
     * 创建 Redis 缓存失效消息监听器。
     *
     * @param cacheManager 当前节点缓存管理器
     */
    public Code2TextRedisEvictListener(Code2TextCacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    /**
     * 解析并执行 Redis 缓存失效消息。
     *
     * @param message Redis 消息，格式为 {@code region|key}，{@code *} 表示整个区域
     * @param pattern 匹配到的订阅模式，频道订阅场景未使用
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        String content = new String(message.getBody(), StandardCharsets.UTF_8);
        String[] parts = content.split("\\|", 2);
        if (parts.length != 2 || parts[0].isBlank() || parts[1].isBlank()) {
            LOGGER.warn("[Code2Text] 忽略无效 Redis 缓存失效消息：message={}", content);
            return;
        }

        String region = parts[0];
        String key = "*".equals(parts[1]) ? null : parts[1];
        LOGGER.debug("[Code2Text] 收到 Redis 缓存失效消息：message={}", content);

        if (key == null) {
            cacheManager.invalidateAll(region);
        } else {
            cacheManager.invalidate(region, key);
        }
    }
}
