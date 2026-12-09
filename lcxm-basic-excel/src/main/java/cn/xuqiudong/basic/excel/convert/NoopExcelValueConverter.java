package cn.xuqiudong.basic.excel.convert;

import cn.xuqiudong.basic.excel.model.ExcelCellContext;

/**
 * 标识字段未显式配置值转换器。
 *
 * <p>Java 注解属性不允许使用 {@code null} 作为默认值，因此该类型作为
 * {@link cn.xuqiudong.basic.excel.annotation.ExcelColumn#converter()} 的未配置标记。
 * 元数据解析时识别该类型后，应继续尝试 Code2Text 适配或内置基础类型转换，
 * 不应实例化并调用本类型。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
public final class NoopExcelValueConverter implements ExcelValueConverter<Object> {

    /**
     * 原样返回输入值。
     *
     * @param value   Excel 原始值
     * @param context 当前单元格上下文
     * @return 输入值
     */
    @Override
    public Object read(Object value, ExcelCellContext context) {
        return value;
    }

    /**
     * 原样返回字段值。
     *
     * @param value   Java 字段值
     * @param context 当前单元格上下文
     * @return 输入值
     */
    @Override
    public Object write(Object value, ExcelCellContext context) {
        return value;
    }
}
