package cn.xuqiudong.basic.framework.code2text.cache.model;

/**
 * Code2Text 缓存模式。
 *
 * <p>Redis 模式仍保留 Caffeine 一级缓存，并增加 Redis 二级缓存。</p>
 *
 * @author Vic.xu
 * @since 2026-12-15
 */
public enum Code2TextCacheMode {

    /**
     * 仅使用本地 Caffeine 缓存。
     */
    CAFFEINE,

    /**
     * 使用 Caffeine 一级缓存和 Redis 二级缓存。
     */
    REDIS
}
