package cn.xuqiudong.basic.framework.code2text.resolver;

/**
 * Code2Text 占位解析器标记接口。
 *
 * <p>占位解析器用于提供框架默认或兜底实现，并单独注册到后备解析器集合。
 * 查询时优先使用相同类型的普通 {@link Code2TextResolver}，仅在没有普通实现时
 * 才使用占位实现。因此，业务项目可以注册相同类型的普通解析器覆盖框架默认行为，
 * 且优先级不受 Spring Bean 收集顺序影响。</p>
 *
 * @author Vic.xu
 * @since 2026-06-22 10:59
 */
public interface PlaceholderCode2TextResolver {
}
