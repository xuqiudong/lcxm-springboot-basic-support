package cn.xuqiudong.basic.framework.code2text.cache.event;

/**
 * 向其他应用节点发布 Code2Text 缓存失效消息。
 *
 * <p>仅需要跨节点同步时提供实现；本地缓存模式可以不注册发布器。</p>
 *
 * @author Vic.xu
 * @since 2026-12-15
 */
public interface Code2TextCacheInvalidationPublisher {

    /**
     * 发布缓存失效消息。
     *
     * @param event 缓存失效事件
     */
    void publish(Code2TextCacheEvictEvent event);
}
