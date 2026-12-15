package cn.xuqiudong.basic.framework.code2text;

import cn.xuqiudong.basic.framework.code2text.cache.CacheRegionBundle;
import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextCacheEvictEvent;
import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextRedisEvictListener;
import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextSpringEvictListener;
import cn.xuqiudong.basic.framework.code2text.cache.event.RedisCacheEvictPublisher;
import cn.xuqiudong.basic.framework.code2text.cache.impl.CaffeineCacheRegion;
import cn.xuqiudong.basic.framework.code2text.cache.impl.DefaultCode2TextCacheManager;
import cn.xuqiudong.basic.framework.code2text.cache.model.CacheRegionConfig;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PropertiesLoaderUtils;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Code2Text Redis 多节点缓存失效手工集成测试。
 *
 * <p>前置条件：本机 Redis 使用测试资源中的连接信息，且允许 Pub/Sub。
 * 该测试使用 {@code manual} 标签，默认 Maven 构建不执行。</p>
 *
 * @author Vic.xu
 * @since 2026-12-15
 */
@Tag("manual")
public class Code2TextRedisMultiNodeIntegrationTest {

    private static final Properties REDIS_PROPERTIES = loadRedisProperties();

    private static final String REDIS_HOST = REDIS_PROPERTIES.getProperty(
            "spring.data.redis.host",
            "localhost");

    private static final int REDIS_PORT = Integer.parseInt(REDIS_PROPERTIES.getProperty(
            "spring.data.redis.port",
            "6379"));

    private static final int REDIS_DATABASE = Integer.parseInt(REDIS_PROPERTIES.getProperty(
            "spring.data.redis.database",
            "0"));

    private static final String REDIS_PASSWORD = REDIS_PROPERTIES.getProperty(
            "spring.data.redis.password");

    /**
     * 验证节点 A 发布失效消息后，节点 B 的本地缓存被清理，且不会循环广播。
     *
     * @throws Exception Redis 连接关闭或等待异步消息失败
     */
    @Test
    public void shouldInvalidateRemoteNodeCacheOnce() throws Exception {
        LettuceConnectionFactory nodeAConnectionFactory = createConnectionFactory();
        LettuceConnectionFactory nodeBConnectionFactory = createConnectionFactory();
        RedisMessageListenerContainer nodeAContainer = null;
        RedisMessageListenerContainer nodeBContainer = null;

        try {
            assertThat(ping(nodeAConnectionFactory)).isEqualTo("PONG");
            assertThat(ping(nodeBConnectionFactory)).isEqualTo("PONG");

            StringRedisTemplate nodeATemplate = createRedisTemplate(nodeAConnectionFactory);
            DefaultCode2TextCacheManager nodeACacheManager = new DefaultCode2TextCacheManager();
            DefaultCode2TextCacheManager nodeBCacheManager = new DefaultCode2TextCacheManager();
            CacheRegionConfig config = new CacheRegionConfig();
            String regionName = "integration-" + UUID.randomUUID();
            String cacheKey = "code-1";
            CaffeineCacheRegion nodeARegion = new CaffeineCacheRegion(regionName, config);
            CaffeineCacheRegion nodeBRegion = new CaffeineCacheRegion(regionName, config);
            nodeACacheManager.registerBundle(new CacheRegionBundle(regionName, nodeARegion, null));
            nodeBCacheManager.registerBundle(new CacheRegionBundle(regionName, nodeBRegion, null));
            nodeARegion.put(cacheKey, "node-a-value");
            nodeBRegion.put(cacheKey, "node-b-value");

            AtomicInteger receivedMessageCount = new AtomicInteger();
            CountDownLatch nodeBReceived = new CountDownLatch(1);
            MessageListener messageCounter = (message, pattern) -> {
                receivedMessageCount.incrementAndGet();
                nodeBReceived.countDown();
            };
            nodeAContainer = createListenerContainer(
                    nodeAConnectionFactory,
                    new Code2TextRedisEvictListener(nodeACacheManager),
                    null);
            nodeBContainer = createListenerContainer(
                    nodeBConnectionFactory,
                    new Code2TextRedisEvictListener(nodeBCacheManager),
                    messageCounter);

            RedisCacheEvictPublisher redisPublisher = new RedisCacheEvictPublisher(nodeATemplate);
            Code2TextSpringEvictListener nodeASpringListener =
                    new Code2TextSpringEvictListener(nodeACacheManager, List.of(redisPublisher));
            nodeASpringListener.onApplicationEvent(
                    new Code2TextCacheEvictEvent(regionName, cacheKey));

            assertThat(nodeARegion.get(cacheKey)).isNull();
            assertThat(nodeBReceived.await(3, TimeUnit.SECONDS)).isTrue();
            awaitCacheInvalidation(nodeBRegion, cacheKey);
            TimeUnit.MILLISECONDS.sleep(300);
            assertThat(nodeBRegion.get(cacheKey)).isNull();
            assertThat(receivedMessageCount.get()).isEqualTo(1);

            System.out.printf(
                    "Redis multi-node invalidation passed: region=%s, messages=%d%n",
                    regionName,
                    receivedMessageCount.get());
        } finally {
            stopContainer(nodeBContainer);
            stopContainer(nodeAContainer);
            nodeBConnectionFactory.destroy();
            nodeAConnectionFactory.destroy();
        }
    }

    /**
     * 创建并启动一个独立的 Redis 连接工厂，用于模拟应用节点。
     *
     * @return Redis 连接工厂
     */
    private LettuceConnectionFactory createConnectionFactory() {
        RedisStandaloneConfiguration configuration =
                new RedisStandaloneConfiguration(REDIS_HOST, REDIS_PORT);
        configuration.setDatabase(REDIS_DATABASE);
        if (StringUtils.hasText(REDIS_PASSWORD)) {
            configuration.setPassword(RedisPassword.of(REDIS_PASSWORD));
        }
        LettuceConnectionFactory connectionFactory = new LettuceConnectionFactory(configuration);
        connectionFactory.afterPropertiesSet();
        connectionFactory.start();
        return connectionFactory;
    }

    /**
     * 读取测试资源中的 Redis 连接配置，避免在测试代码中重复维护连接信息。
     *
     * @return Redis 测试配置
     */
    private static Properties loadRedisProperties() {
        try {
            return PropertiesLoaderUtils.loadProperties(
                    new ClassPathResource("application.properties"));
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load Redis test properties", exception);
        }
    }

    /**
     * 创建与指定节点连接工厂绑定的 Redis 操作模板。
     *
     * @param connectionFactory Redis 连接工厂
     * @return Redis 操作模板
     */
    private StringRedisTemplate createRedisTemplate(
            LettuceConnectionFactory connectionFactory) {
        StringRedisTemplate redisTemplate = new StringRedisTemplate(connectionFactory);
        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }

    /**
     * 创建缓存失效消息监听容器。
     *
     * @param connectionFactory Redis 连接工厂
     * @param evictListener     Code2Text 缓存失效监听器
     * @param extraListener     可选的消息计数监听器
     * @return 已启动的 Redis 消息监听容器
     */
    private RedisMessageListenerContainer createListenerContainer(
            LettuceConnectionFactory connectionFactory,
            Code2TextRedisEvictListener evictListener,
            MessageListener extraListener) {
        ChannelTopic topic = new ChannelTopic(RedisCacheEvictPublisher.CHANNEL);
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(evictListener, topic);
        if (extraListener != null) {
            container.addMessageListener(extraListener, topic);
        }
        container.afterPropertiesSet();
        container.start();
        return container;
    }

    /**
     * 检查 Redis 连接和认证配置。
     *
     * @param connectionFactory Redis 连接工厂
     * @return Redis PING 命令响应
     * @throws Exception Redis 连接关闭失败
     */
    private String ping(LettuceConnectionFactory connectionFactory) throws Exception {
        try (RedisConnection connection = connectionFactory.getConnection()) {
            return connection.ping();
        }
    }

    /**
     * 等待节点完成本地缓存失效。
     *
     * @param cacheRegion 节点本地缓存区域
     * @param cacheKey    待失效的缓存键
     * @throws InterruptedException 等待过程中线程被中断
     */
    private void awaitCacheInvalidation(
            CaffeineCacheRegion cacheRegion,
            String cacheKey) throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(3).toNanos();
        while (cacheRegion.get(cacheKey) != null && System.nanoTime() < deadline) {
            TimeUnit.MILLISECONDS.sleep(20);
        }
    }

    /**
     * 停止 Redis 消息监听容器。
     *
     * @param container 待停止的容器，可为 {@code null}
     */
    private void stopContainer(RedisMessageListenerContainer container) {
        if (container != null) {
            container.stop();
            try {
                container.destroy();
            } catch (Exception exception) {
                throw new IllegalStateException("Failed to destroy Redis listener container", exception);
            }
        }
    }
}
