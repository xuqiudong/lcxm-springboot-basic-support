package cn.xuqiudong.basic.framework.code2text.cache.runner;

import cn.xuqiudong.basic.framework.code2text.cache.Code2TextCacheManager;
import cn.xuqiudong.basic.framework.code2text.cache.Code2TextPreloadable;
import cn.xuqiudong.basic.framework.code2text.cache.proxy.CachedResolverProxy;
import cn.xuqiudong.basic.framework.code2text.core.Code2TextResolverRegistry;
import cn.xuqiudong.basic.framework.code2text.resolver.Code2TextResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * Code2Text 缓存预加载执行器。
 *
 * @author Vic.xu
 * @since 2026-01-16
 */
public class Code2TextPreloadRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(Code2TextPreloadRunner.class);

    /**
     * Code2Text 缓存管理器。
     */
    private final Code2TextCacheManager cacheManager;

    /**
     * 创建 Code2Text 缓存预加载执行器。
     *
     * @param cacheManager 缓存管理器
     */
    public Code2TextPreloadRunner(Code2TextCacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Collection<Code2TextResolver> allResolvers = Code2TextResolverRegistry.getAllResolvers();
        if (allResolvers.isEmpty()) {
            return;
        }
        // 从缓存代理中还原 Resolver，只收集显式支持预加载的实现。
        List<Code2TextPreloadable> preloadableResolvers = new ArrayList<>();
        for (Code2TextResolver resolver : allResolvers) {
            Code2TextResolver target = resolver;
            if (target instanceof CachedResolverProxy proxy) {
                target = proxy.getDelegate();
            }

            if (!(target instanceof Code2TextPreloadable preloadable)) {
                continue;
            }
            preloadableResolvers.add(preloadable);
        }

        if (preloadableResolvers.isEmpty()) {
            LOGGER.info("code2text: 没有需要预加载的Code2TextResolver");
            return;
        }
        LOGGER.info("code2text: 开始预加载 resolver 缓存数据, 共 {} 个预加载resolver", preloadableResolvers.size());
        // 只有实现 Code2TextPreloadable 的 Resolver 才会进入预加载流程。
        for (Code2TextPreloadable preloadable : preloadableResolvers) {
            String region = preloadable.getRegion();
            Map<String, String> data = preloadable.preload();
            if (data == null || data.isEmpty()) {
                LOGGER.info("code2text: 预加载 {} 缓存数据为空", region);
                continue;
            }
            LOGGER.info("code2text: 预加载 {} 缓存数据完成, size: {}", region, data.size());
            cacheManager.preload(region, data);
        }
    }
}
