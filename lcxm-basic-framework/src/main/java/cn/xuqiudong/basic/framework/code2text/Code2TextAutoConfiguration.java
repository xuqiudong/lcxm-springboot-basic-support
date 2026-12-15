package cn.xuqiudong.basic.framework.code2text;

import cn.xuqiudong.basic.framework.code2text.annotation.Code2Text;
import cn.xuqiudong.basic.framework.code2text.cache.CacheRegionConfigProvider;
import cn.xuqiudong.basic.framework.code2text.cache.CacheRegionFactory;
import cn.xuqiudong.basic.framework.code2text.cache.Code2TextCacheManager;
import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextCacheInvalidationPublisher;
import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextSpringEvictListener;
import cn.xuqiudong.basic.framework.code2text.cache.impl.DefaultCacheRegionConfigProvider;
import cn.xuqiudong.basic.framework.code2text.cache.impl.DefaultCacheRegionFactory;
import cn.xuqiudong.basic.framework.code2text.cache.impl.DefaultCode2TextCacheManager;
import cn.xuqiudong.basic.framework.code2text.cache.runner.Code2TextPreloadRunner;
import cn.xuqiudong.basic.framework.code2text.core.Code2TextResolverRegistry;
import cn.xuqiudong.basic.framework.code2text.helper.Code2TextCacheHelper;
import cn.xuqiudong.basic.framework.code2text.resolver.Code2TextResolver;
import cn.xuqiudong.basic.framework.code2text.resolver.impl.DefaultUserCode2TextResolver;
import cn.xuqiudong.basic.framework.code2text.resolver.impl.EnumCode2TextResolver;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.List;

/**
 * Code2Text 基础自动配置。
 *
 * <p>负责解析器注册、本地缓存和缓存失效事件等通用能力。Redis 二级缓存及
 * 跨节点广播由 {@link Code2TextRedisAutoConfiguration} 按配置装配。</p>
 *
 * @author Vic.xu
 * @see Code2Text
 * @since 2026-01-14
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass(ObjectMapper.class)
@ConditionalOnProperty(prefix = Code2TextProperties.PREFIX, name = "enabled", havingValue = "true",
        matchIfMissing = true)
@EnableConfigurationProperties(Code2TextProperties.class)
public class Code2TextAutoConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(Code2TextAutoConfiguration.class);

    /**
     * 创建缓存区域配置提供者。
     *
     * @param properties Code2Text 配置
     * @return 缓存区域配置提供者
     */
    @Bean
    @ConditionalOnMissingBean
    public CacheRegionConfigProvider cacheRegionConfigProvider(Code2TextProperties properties) {
        LOGGER.info("code2text: DefaultCacheRegionConfigProvider init...");
        return new DefaultCacheRegionConfigProvider(properties);
    }

    /**
     * 创建缓存管理器，统一管理各 Resolver 对应的缓存区域。
     *
     * @return Code2Text 缓存管理器
     */
    @Bean
    @ConditionalOnMissingBean
    public Code2TextCacheManager code2TextCacheManager() {
        LOGGER.info("code2text: DefaultCode2TextCacheManager init...");
        return new DefaultCode2TextCacheManager();
    }

    /**
     * 创建缓存区域工厂。
     *
     * <p>Caffeine 模式不要求存在 Redis Bean；REDIS 模式在实际创建缓存区域时
     * 校验 {@link StringRedisTemplate}，避免默认配置触发 Redis 依赖。</p>
     *
     * @param properties    Code2Text 配置
     * @param redisProvider Redis 操作模板提供者
     * @return 缓存区域工厂
     */
    @Bean
    @ConditionalOnMissingBean
    public CacheRegionFactory cacheRegionFactory(
            Code2TextProperties properties,
            ObjectProvider<StringRedisTemplate> redisProvider) {
        LOGGER.info("code2text: DefaultCacheRegionFactory init...");
        return new DefaultCacheRegionFactory(
                properties.getCache().getMode(),
                redisProvider.getIfAvailable());
    }

    /**
     * 创建 Resolver 注册表，并为需要缓存的 Resolver 创建缓存代理。
     *
     * @param resolverProvider Resolver 提供者
     * @param regionFactory    缓存区域工厂
     * @param cacheManager     缓存管理器
     * @param configProvider   缓存区域配置提供者
     * @return Resolver 注册表
     */
    @Bean
    @ConditionalOnMissingBean
    public Code2TextResolverRegistry code2TextResolverRegistry(
            ObjectProvider<Code2TextResolver> resolverProvider,
            CacheRegionFactory regionFactory,
            Code2TextCacheManager cacheManager,
            CacheRegionConfigProvider configProvider) {
        LOGGER.info("code2text: Code2TextResolverRegistry init...");
        return new Code2TextResolverRegistry(
                resolverProvider,
                regionFactory,
                cacheManager,
                configProvider);
    }

    /**
     * 创建枚举 Code2Text 解析器。
     *
     * @return 枚举解析器
     */
    @Bean
    @ConditionalOnMissingBean
    public EnumCode2TextResolver enumCode2TextResolver() {
        LOGGER.info("code2text: EnumCode2TextResolver init...");
        return new EnumCode2TextResolver();
    }

    /**
     * 创建默认用户编码解析器。
     *
     * @return 默认用户编码解析器
     */
    @Bean
    @ConditionalOnMissingBean
    public DefaultUserCode2TextResolver defaultUserCode2TextResolver() {
        LOGGER.warn("code2text: DefaultUserCode2TextResolver init. "
                + "Please define an implementation class for UserCode2Text by yourself");
        return new DefaultUserCode2TextResolver();
    }

    /**
     * 创建 Spring 缓存失效事件监听器。
     *
     * <p>监听器始终清理当前节点缓存；当 Redis 广播发布器存在时，再将失效消息
     * 发送给其他节点。</p>
     *
     * @param cacheManager      缓存管理器
     * @param publisherProvider 可选的跨节点失效消息发布器
     * @return Spring 缓存失效事件监听器
     */
    @Bean
    @ConditionalOnMissingBean
    public Code2TextSpringEvictListener code2TextEvictSpringListener(
            Code2TextCacheManager cacheManager,
            ObjectProvider<Code2TextCacheInvalidationPublisher> publisherProvider) {
        LOGGER.info("code2text: Spring cache eviction listener init...");
        List<Code2TextCacheInvalidationPublisher> publishers =
                publisherProvider.orderedStream().toList();
        return new Code2TextSpringEvictListener(cacheManager, publishers);
    }

    /**
     * 创建缓存清理助手，向 Spring 容器发布统一的缓存失效事件。
     *
     * @param applicationEventPublisher Spring 事件发布器
     * @return 缓存清理助手
     */
    @Bean
    @ConditionalOnMissingBean
    public Code2TextCacheHelper code2TextCacheHelper(
            ApplicationEventPublisher applicationEventPublisher) {
        LOGGER.info("code2text: cache eviction helper init...");
        Code2TextCacheHelper.setPublisher(applicationEventPublisher);
        return new Code2TextCacheHelper();
    }

    /**
     * 创建缓存预加载执行器。
     *
     * @param cacheManager 缓存管理器
     * @return 缓存预加载执行器
     */
    @Bean
    @ConditionalOnMissingBean
    public Code2TextPreloadRunner code2TextPreloadRunner(Code2TextCacheManager cacheManager) {
        LOGGER.info("code2text: cache preload runner init...");
        return new Code2TextPreloadRunner(cacheManager);
    }
}
