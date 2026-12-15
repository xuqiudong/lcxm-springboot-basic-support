package cn.xuqiudong.basic.framework.code2text;

import cn.xuqiudong.basic.framework.code2text.cache.Code2TextCacheManager;
import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextRedisEvictListener;
import cn.xuqiudong.basic.framework.code2text.cache.event.RedisCacheEvictPublisher;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

/**
 * Code2Text Redis 广播自动配置。
 *
 * <p>仅当 Code2Text 使用 REDIS 模式且开启广播时，才创建发布器、监听器和
 * Redis 消息容器。此配置不会探测 Redis 是否可连接，连接失败由 Redis 客户端
 * 按正常异常链路报告。</p>
 *
 * @author Vic.xu
 * @since 2026-12-15
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnClass({StringRedisTemplate.class, RedisMessageListenerContainer.class})
@ConditionalOnProperty(prefix = Code2TextProperties.PREFIX, name = "enabled", havingValue = "true",
        matchIfMissing = true)
@ConditionalOnProperty(prefix = Code2TextProperties.PREFIX + ".cache", name = "mode",
        havingValue = "REDIS")
@ConditionalOnProperty(prefix = Code2TextProperties.PREFIX + ".cache",
        name = "redis-broadcast-enabled", havingValue = "true", matchIfMissing = true)
@AutoConfigureAfter({Code2TextAutoConfiguration.class, RedisAutoConfiguration.class})
public class Code2TextRedisAutoConfiguration {

    /**
     * 创建 Redis 缓存失效消息发布器。
     *
     * @param redisTemplate Redis 操作模板
     * @return Redis 缓存失效消息发布器
     */
    @Bean
    @ConditionalOnMissingBean
    public RedisCacheEvictPublisher redisCacheEvictPublisher(
            StringRedisTemplate redisTemplate) {
        return new RedisCacheEvictPublisher(redisTemplate);
    }

    /**
     * 创建 Redis 缓存失效消息监听器。
     *
     * @param cacheManager Code2Text 缓存管理器
     * @return Redis 缓存失效消息监听器
     */
    @Bean
    @ConditionalOnMissingBean
    public Code2TextRedisEvictListener redisCacheEvictListener(
            Code2TextCacheManager cacheManager) {
        return new Code2TextRedisEvictListener(cacheManager);
    }

    /**
     * 创建 Redis 消息监听容器并订阅 Code2Text 缓存失效频道。
     *
     * @param connectionFactory Redis 连接工厂
     * @param listener          Redis 缓存失效消息监听器
     * @return Redis 消息监听容器
     */
    @Bean(name = "code2TextRedisMessageListenerContainer")
    @ConditionalOnMissingBean(name = "code2TextRedisMessageListenerContainer")
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            Code2TextRedisEvictListener listener) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(
                listener,
                new ChannelTopic(RedisCacheEvictPublisher.CHANNEL));
        return container;
    }
}
