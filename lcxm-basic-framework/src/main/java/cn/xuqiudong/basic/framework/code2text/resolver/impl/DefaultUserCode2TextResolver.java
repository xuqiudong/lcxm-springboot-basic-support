package cn.xuqiudong.basic.framework.code2text.resolver.impl;


import cn.xuqiudong.basic.framework.code2text.model.ResolverMeta;
import cn.xuqiudong.basic.framework.code2text.resolver.Code2TextResolver;
import cn.xuqiudong.basic.framework.code2text.resolver.PlaceholderCode2TextResolver;
import cn.xuqiudong.basic.framework.code2text.type.Code2TextType;
import cn.xuqiudong.basic.framework.code2text.type.UserCode2Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Description:
 * 因为 BaseMpEntity 中 使用了 UserCode2Text 类型，所以这里需要实现一个默认的占位符解析器(但是不做真的解析)
 * 具体实现 由各自的项目自行实现 Code2TextResolver 或Code2TextPreloadable
 *
 * @author Vic.xu
 * @since 2026-03-27 9:36
 */
public class DefaultUserCode2TextResolver implements Code2TextResolver, PlaceholderCode2TextResolver {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultUserCode2TextResolver.class);

    /**
     * 默认实现缺失告警标记，避免批量转换时重复输出相同日志。
     */
    private static final AtomicBoolean MISSING_IMPLEMENTATION_WARNED = new AtomicBoolean();


    @Override
    public Class<? extends Code2TextType> type() {
        return UserCode2Text.class;
    }

    @Override
    public ResolverMeta meta() {
        return new ResolverMeta("default user resolver", DefaultUserCode2TextResolver.class);
    }

    @Override
    public String codeToText(Object code) {
        warnMissingImplementation();
        return "" + code;
    }

    @Override
    public Object textToCode(String text) {
        warnMissingImplementation();
        return text;
    }

    @Override
    public boolean needCache() {
        return false;
    }

    /**
     * 首次使用默认占位实现时输出告警。
     */
    private void warnMissingImplementation() {
        if (MISSING_IMPLEMENTATION_WARNED.compareAndSet(false, true)) {
            LOGGER.warn("[Code2Text] UserCode2Text 使用默认占位 Resolver，请提供业务实现");
        }
    }
}
