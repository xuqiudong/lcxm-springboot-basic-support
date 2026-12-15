package cn.xuqiudong.basic.framework.code2text.cache.event;

import cn.xuqiudong.basic.framework.code2text.cache.Code2TextCacheManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationListener;

import java.util.List;

/**
 * Code2Text 本节点缓存失效事件监听器。
 *
 * <p>先清理当前节点管理的缓存，再通过已注册的发布器通知其他节点。
 * Caffeine 模式没有跨节点发布器，只执行当前节点清理。</p>
 *
 * @author Vic.xu
 * @since 2026-01-15
 */
public class Code2TextSpringEvictListener
        implements ApplicationListener<Code2TextCacheEvictEvent> {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(Code2TextSpringEvictListener.class);

    /**
     * 当前节点的 Code2Text 缓存管理器。
     */
    private final Code2TextCacheManager cacheManager;

    /**
     * 可选的跨节点缓存失效消息发布器。
     */
    private final List<Code2TextCacheInvalidationPublisher> invalidationPublishers;

    /**
     * 创建缓存失效事件监听器。
     *
     * @param cacheManager           当前节点缓存管理器
     * @param invalidationPublishers 跨节点缓存失效消息发布器，可以为空集合
     */
    public Code2TextSpringEvictListener(
            Code2TextCacheManager cacheManager,
            List<Code2TextCacheInvalidationPublisher> invalidationPublishers) {
        this.cacheManager = cacheManager;
        this.invalidationPublishers = List.copyOf(invalidationPublishers);
    }

    /**
     * 清理当前节点缓存，并按当前配置广播缓存失效消息。
     *
     * @param event 缓存失效事件
     */
    @Override
    public void onApplicationEvent(Code2TextCacheEvictEvent event) {
        LOGGER.debug("监听到 Code2Text 缓存失效事件，准备清理 {} 下的 {} 缓存",
                event.getRegion(),
                event.isAll() ? "全部" : event.getKey());

        if (event.isAll()) {
            cacheManager.invalidateAll(event.getRegion());
        } else {
            cacheManager.invalidate(event.getRegion(), event.getKey());
        }
        for (Code2TextCacheInvalidationPublisher publisher : invalidationPublishers) {
            publisher.publish(event);
        }
    }
}
