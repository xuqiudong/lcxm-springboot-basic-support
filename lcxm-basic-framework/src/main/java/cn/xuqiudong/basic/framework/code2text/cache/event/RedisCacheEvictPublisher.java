package cn.xuqiudong.basic.framework.code2text.cache.event;

import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 通过 Redis Pub/Sub 发布 Code2Text 缓存失效消息。
 *
 * @author Vic.xu
 * @see Code2TextRedisEvictListener
 * @since 2026-01-15
 */
public class RedisCacheEvictPublisher implements Code2TextCacheInvalidationPublisher {

    /**
     * Redis 缓存失效消息使用的频道。
     */
    public static final String CHANNEL = "code2text:cache:evict";

    /**
     * Redis 操作模板。
     */
    private final StringRedisTemplate redisTemplate;

    /**
     * 创建 Redis 缓存失效消息发布器。
     *
     * @param redisTemplate Redis 操作模板
     */
    public RedisCacheEvictPublisher(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 将缓存失效事件序列化后发布到固定频道。
     *
     * @param event 缓存失效事件
     */
    @Override
    public void publish(Code2TextCacheEvictEvent event) {
        redisTemplate.convertAndSend(CHANNEL, serialize(event));
    }

    /**
     * 将事件转换为轻量的频道消息。
     *
     * @param event 缓存失效事件
     * @return {@code region|key} 格式的消息，全部失效时 key 为 {@code *}
     */
    private String serialize(Code2TextCacheEvictEvent event) {
        if (event.getKey() == null) {
            return event.getRegion() + "|*";
        }
        return event.getRegion() + "|" + event.getKey();
    }
}
