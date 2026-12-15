package cn.xuqiudong.basic.framework.code2text.cache.impl;

import cn.xuqiudong.basic.framework.code2text.cache.CacheRegion;
import cn.xuqiudong.basic.framework.code2text.cache.CacheRegionFactory;
import cn.xuqiudong.basic.framework.code2text.cache.model.CacheRegionConfig;
import cn.xuqiudong.basic.framework.code2text.cache.model.Code2TextCacheMode;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 默认缓存区域工厂。
 *
 * <p>CAFFEINE 模式只创建本地缓存；REDIS 模式创建 Caffeine 一级缓存
 * 和 Redis 二级缓存。</p>
 *
 * @author Vic.xu
 * @since 2026-01-14
 */
public class DefaultCacheRegionFactory implements CacheRegionFactory {

    private final StringRedisTemplate redisTemplate;

    /**
     * 当前缓存模式。
     */
    private final Code2TextCacheMode cacheMode;

    /**
     * 创建缓存区域工厂。
     *
     * @param cacheMode     Code2Text 缓存模式
     * @param redisTemplate Redis 操作模板，仅 Redis 模式需要
     */
    public DefaultCacheRegionFactory(Code2TextCacheMode cacheMode,
                                     StringRedisTemplate redisTemplate) {
        this.cacheMode = cacheMode;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public CacheRegion create(String name, CacheRegionConfig cfg) {

        CacheRegion local = new CaffeineCacheRegion(name, cfg);

        if (cacheMode == Code2TextCacheMode.CAFFEINE) {
            return local;
        }
        if (redisTemplate == null) {
            throw new IllegalStateException(
                    "Code2Text 使用 REDIS 缓存模式时必须提供 StringRedisTemplate");
        }

        CacheRegion redis = new RedisCacheRegion(name, cfg, redisTemplate);

        return new CompositeCacheRegion(name, local, redis);
    }
}
