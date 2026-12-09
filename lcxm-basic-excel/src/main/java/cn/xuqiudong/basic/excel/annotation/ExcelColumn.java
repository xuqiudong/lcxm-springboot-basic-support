package cn.xuqiudong.basic.excel.annotation;

import cn.xuqiudong.basic.excel.convert.ExcelValueConverter;
import cn.xuqiudong.basic.excel.convert.NoopExcelValueConverter;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 描述 DTO 字段与 Excel 列之间的映射关系。
 *
 * <p>导入时优先使用 {@link #col()} 固定列位置，未配置时使用
 * {@link #header()} 匹配表头；导出时使用 {@link #header()} 作为列标题。
 * 显式列定义存在时，本注解不参与该次操作的列映射。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ExcelColumn {

    /**
     * 导入匹配的表头及导出的列标题。
     *
     * @return 表头名称
     */
    String header() default "";

    /**
     * 导入使用的固定 Excel 列标，例如 {@code A}、{@code BC}。
     *
     * <p>该属性仅影响导入；配置后优先于表头定位。</p>
     *
     * @return Excel 列标
     */
    String col() default "";

    /**
     * 标识导入时对应列是否必须存在。
     *
     * <p>该属性只检查列结构，不校验单元格值是否为空。</p>
     *
     * @return {@code true} 表示列必须存在
     */
    boolean required() default false;

    /**
     * 导出列顺序，数值越小越靠前。
     *
     * <p>未配置时保留 DTO 字段的定义顺序。</p>
     *
     * @return 导出顺序
     */
    int order() default Integer.MAX_VALUE;

    /**
     * 导入文本日期解析和导出单元格显示使用的格式表达式。
     *
     * <p>导入时，字符串单元格映射为日期或时间类型时按 Java 时间格式解析；
     * Excel 日期/数值单元格按单元格类型及目标字段类型转换。导出时，该值
     * 作为 Excel 单元格数字格式传给 POI，例如 {@code yyyy-MM-dd}、
     * {@code 0.00} 或 {@code #,##0}。</p>
     *
     * @return 格式表达式
     */
    String format() default "";

    /**
     * 导出列宽，单位为 Excel 字符宽度。
     *
     * @return 大于零时覆盖默认列宽，负数表示使用默认值
     */
    int width() default -1;

    /**
     * 字段值转换器。
     *
     * <p>显式转换器同时用于导入解析和导出格式化，优先于 Code2Text
     * 适配和内置基础类型转换。</p>
     *
     * @return 转换器类型
     */
    Class<? extends ExcelValueConverter<?>> converter() default NoopExcelValueConverter.class;
}
