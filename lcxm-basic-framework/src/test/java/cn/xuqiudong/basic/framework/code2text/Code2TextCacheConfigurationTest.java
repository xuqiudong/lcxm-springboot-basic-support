package cn.xuqiudong.basic.framework.code2text;

import cn.xuqiudong.basic.framework.code2text.cache.CacheRegion;
import cn.xuqiudong.basic.framework.code2text.cache.event.RedisCacheEvictPublisher;
import cn.xuqiudong.basic.framework.code2text.cache.impl.CaffeineCacheRegion;
import cn.xuqiudong.basic.framework.code2text.cache.impl.DefaultCacheRegionFactory;
import cn.xuqiudong.basic.framework.code2text.cache.model.CacheRegionConfig;
import cn.xuqiudong.basic.framework.code2text.cache.model.Code2TextCacheMode;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Code2Text 缓存模式及默认自动配置测试。
 *
 * @author Vic.xu
 * @since 2026-12-15
 */
public class Code2TextCacheConfigurationTest {

    /**
     * 同时加载基础和 Redis 自动配置，验证无显式配置时只启用本地缓存链路。
     */
    @Test
    public void shouldUseCaffeineWithoutRedisComponentsByDefault() {
        ApplicationContextRunner contextRunner = new ApplicationContextRunner()
                .withUserConfiguration(
                        Code2TextAutoConfiguration.class,
                        Code2TextRedisAutoConfiguration.class);

        contextRunner.run(context -> {
            Code2TextProperties properties = context.getBean(Code2TextProperties.class);
            assertThat(properties.getCache().getMode())
                    .isEqualTo(Code2TextCacheMode.CAFFEINE);
            assertThat(context).doesNotHaveBean(RedisCacheEvictPublisher.class);
            assertThat(context).doesNotHaveBean(RedisMessageListenerContainer.class);
        });
    }

    /**
     * 验证 Caffeine 模式不依赖 Redis 操作模板。
     */
    @Test
    public void shouldCreateLocalRegionWithoutRedisTemplate() {
        DefaultCacheRegionFactory factory = new DefaultCacheRegionFactory(
                Code2TextCacheMode.CAFFEINE,
                null);

        CacheRegion region = factory.create("test", new CacheRegionConfig());

        assertThat(region).isInstanceOf(CaffeineCacheRegion.class);
    }

    /**
     * 验证显式选择 REDIS 模式但缺少 Redis 操作模板时给出明确错误。
     */
    @Test
    public void shouldRejectRedisModeWithoutRedisTemplate() {
        DefaultCacheRegionFactory factory = new DefaultCacheRegionFactory(
                Code2TextCacheMode.REDIS,
                null);

        assertThatThrownBy(() -> factory.create("test", new CacheRegionConfig()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("StringRedisTemplate");
    }
}
