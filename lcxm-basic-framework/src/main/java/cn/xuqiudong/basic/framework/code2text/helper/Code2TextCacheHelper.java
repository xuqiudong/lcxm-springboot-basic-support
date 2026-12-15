package cn.xuqiudong.basic.framework.code2text.helper;

import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextCacheEvictEvent;
import cn.xuqiudong.basic.framework.code2text.cache.event.Code2TextSpringEvictListener;
import cn.xuqiudong.basic.framework.code2text.type.Code2TextType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.util.Assert;

/**
 * Code2Text 缓存失效工具。
 *
 * <p>通过 Spring 事件清理当前节点缓存；当配置了跨节点发布器时，再由事件监听器
 * 广播缓存失效消息。</p>
 *
 * @author Vic.xu
 * @since 2026-01-15
 */
public class Code2TextCacheHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(Code2TextCacheHelper.class);

    /**
     * Spring 事件发布器，由自动配置初始化。
     */
    private static volatile ApplicationEventPublisher publisher;

    /**
     * 设置 Spring 事件发布器。
     *
     * @param eventPublisher Spring 事件发布器
     */
    public static void setPublisher(ApplicationEventPublisher eventPublisher) {
        publisher = eventPublisher;
    }

    /**
     * 清理指定类型和编码的缓存。
     *
     * @param typeClass Code2Text 类型
     * @param code      需要失效的编码
     */
    public static void evict(Class<? extends Code2TextType> typeClass, String code) {
        publish(typeClass, code);
    }

    /**
     * 清理指定类型的全部缓存。
     *
     * @param typeClass Code2Text 类型
     */
    public static void evictAll(Class<? extends Code2TextType> typeClass) {
        publish(typeClass, null);
    }

    /**
     * 发布统一的缓存失效事件。
     *
     * @param typeClass Code2Text 类型
     * @param code      需要失效的编码，{@code null} 表示清理整个缓存区域
     * @see Code2TextSpringEvictListener
     */
    private static void publish(Class<? extends Code2TextType> typeClass, String code) {
        Assert.isTrue(Code2TextType.class.isAssignableFrom(typeClass),
                typeClass.getName() + " is not a Code2TextType class");
        if (publisher == null) {
            LOGGER.error("[Code2Text] 缓存失效事件发布失败：Code2Text 尚未初始化");
            return;
        }
        publisher.publishEvent(new Code2TextCacheEvictEvent(typeClass.getSimpleName(), code));
    }
}
