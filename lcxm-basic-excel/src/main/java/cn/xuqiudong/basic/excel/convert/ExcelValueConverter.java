package cn.xuqiudong.basic.excel.convert;

import cn.xuqiudong.basic.excel.model.ExcelCellContext;

/**
 * 定义字段值在 Excel 单元格值与 Java 字段值之间的双向转换。
 *
 * <p>实现类应保持无状态并保证线程安全。转换失败时应抛出带有明确原因的
 * 运行时异常，导入器会将异常转换为包含行列位置的错误。</p>
 *
 * @param <T> Java 字段类型
 * @author Vic.xu
 * @since 2026-11-19
 */
public interface ExcelValueConverter<T> {

    /**
     * 将 Excel 原始值转换为 Java 字段值。
     *
     * @param value   Excel 原始值
     * @param context 当前单元格上下文
     * @return Java 字段值
     */
    T read(Object value, ExcelCellContext context);

    /**
     * 将 Java 字段值转换为可写入 Excel 的值。
     *
     * @param value   Java 字段值
     * @param context 当前单元格上下文
     * @return Excel 输出值
     */
    Object write(T value, ExcelCellContext context);
}
