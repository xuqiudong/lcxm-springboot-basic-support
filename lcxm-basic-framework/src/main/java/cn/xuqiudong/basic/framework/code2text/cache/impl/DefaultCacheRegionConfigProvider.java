package cn.xuqiudong.basic.framework.code2text.cache.impl;

import cn.xuqiudong.basic.framework.code2text.Code2TextProperties;
import cn.xuqiudong.basic.framework.code2text.cache.CacheRegionConfigProvider;
import cn.xuqiudong.basic.framework.code2text.cache.model.CacheRegionConfig;

/**
 * 默认缓存区域配置提供者。
 *
 * @author Vic.xu
 * @since 2026-01-14
 */
public class DefaultCacheRegionConfigProvider
        implements CacheRegionConfigProvider {

    /**
     * Code2Text 全局配置。
     */
    private final Code2TextProperties properties;

    /**
     * 创建默认缓存区域配置提供者。
     *
     * @param properties Code2Text 配置
     */
    public DefaultCacheRegionConfigProvider(Code2TextProperties properties) {
        this.properties = properties;
    }

    @Override
    public CacheRegionConfig get(String regionName) {
        Code2TextProperties.Cache cache = properties.getCache();
        CacheRegionConfig config = new CacheRegionConfig();
        config.setLocalTtl(cache.getLocalTtl());
        config.setRedisTtl(cache.getRedisTtl());
        config.setMaxSize(cache.getMaximumSize());
        config.setText2CodeCacheable(cache.isTextToCodeCacheable());
        return config;
    }
}
