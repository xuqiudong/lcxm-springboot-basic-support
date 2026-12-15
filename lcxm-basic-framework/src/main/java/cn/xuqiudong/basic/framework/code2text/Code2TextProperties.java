package cn.xuqiudong.basic.framework.code2text;

import cn.xuqiudong.basic.framework.code2text.cache.model.Code2TextCacheMode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Code2Text 配置属性。
 *
 * @author Vic.xu
 * @since 2026-12-15
 */
@Getter
@Setter
@ConfigurationProperties(prefix = Code2TextProperties.PREFIX)
public class Code2TextProperties {

    /**
     * Code2Text 配置前缀。
     */
    public static final String PREFIX = "lcxm.framework.code2text";

    /**
     * 是否启用 Code2Text 自动配置。
     */
    private boolean enabled = true;

    /**
     * 缓存配置。
     */
    private Cache cache = new Cache();

    /**
     * Code2Text 缓存配置。
     *
     * @author Vic.xu
     * @since 2026-12-15
     */
    @Getter
    @Setter
    public static class Cache {

        /**
         * 缓存模式，默认仅使用本地 Caffeine。
         */
        private Code2TextCacheMode mode = Code2TextCacheMode.CAFFEINE;

        /**
         * Caffeine 缓存有效期。
         */
        private Duration localTtl = Duration.ofMinutes(10);

        /**
         * Redis 缓存有效期。
         */
        private Duration redisTtl = Duration.ofHours(2);

        /**
         * 单个缓存区域的本地最大条目数。
         */
        private int maximumSize = 2000;

        /**
         * 是否缓存 text 到 code 的反向转换。
         */
        private boolean textToCodeCacheable = true;

        /**
         * Redis 模式下是否通过 Pub/Sub 广播缓存失效消息。
         */
        private boolean redisBroadcastEnabled = true;
    }
}
