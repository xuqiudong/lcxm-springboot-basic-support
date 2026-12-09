package cn.xuqiudong.basic.excel.model;

import lombok.Getter;

import java.lang.reflect.Field;
import java.util.Objects;

/**
 * 值转换过程中使用的 Excel 单元格上下文。
 *
 * <p>所有对外行号、列号和 Sheet 序号均从 1 开始。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelCellContext {

    /**
     * 所属 Sheet 名称。
     */
    private final String sheetName;

    /**
     * 从 1 开始的 Sheet 序号。
     */
    private final int sheetNumber;

    /**
     * 从 1 开始的原始行号。
     */
    private final int rowNumber;

    /**
     * 从 1 开始的原始列号。
     */
    private final int columnNumber;

    /**
     * DTO 字段名称。
     */
    private final String fieldName;

    /**
     * 当前 DTO 字段，可用于读取字段上的扩展注解；旧构造方式创建的上下文中为空。
     */
    private final Field field;

    /**
     * 字段格式表达式。
     *
     * <p>导入时仅用于将文本单元格解析为日期或时间；数值单元格由其 Excel
     * 单元格类型和目标字段类型决定解释方式。导出时作为 Excel 单元格显示格式。</p>
     */
    private final String format;

    /**
     * 创建转换器使用的单元格上下文。
     *
     * @param sheetName    Sheet 名称
     * @param sheetNumber  从 1 开始的 Sheet 序号
     * @param rowNumber    从 1 开始的行号
     * @param columnNumber 从 1 开始的列号
     * @param fieldName    DTO 字段名称
     * @param format       字段格式表达式
     */
    public ExcelCellContext(String sheetName, int sheetNumber, int rowNumber,
                            int columnNumber, String fieldName, String format) {
        if (sheetNumber < 1 || rowNumber < 1 || columnNumber < 1) {
            throw new IllegalArgumentException("sheetNumber、rowNumber 和 columnNumber 必须大于 0");
        }
        this.sheetName = sheetName;
        this.sheetNumber = sheetNumber;
        this.rowNumber = rowNumber;
        this.columnNumber = columnNumber;
        this.fieldName = fieldName;
        this.field = null;
        this.format = format;
    }

    /**
     * 创建包含 DTO 字段元信息的转换上下文。
     *
     * @param sheetName    Sheet 名称
     * @param sheetNumber  从 1 开始的 Sheet 序号
     * @param rowNumber    从 1 开始的原始行号
     * @param columnNumber 从 1 开始的原始列号
     * @param field        当前 DTO 字段
     * @param format       字段格式表达式
     */
    public ExcelCellContext(String sheetName, int sheetNumber, int rowNumber,
                            int columnNumber, Field field, String format) {
        if (sheetNumber < 1 || rowNumber < 1 || columnNumber < 1) {
            throw new IllegalArgumentException("sheetNumber、rowNumber 和 columnNumber 必须大于 0");
        }
        this.sheetName = sheetName;
        this.sheetNumber = sheetNumber;
        this.rowNumber = rowNumber;
        this.columnNumber = columnNumber;
        this.field = Objects.requireNonNull(field, "field 不能为空");
        this.fieldName = field.getName();
        this.format = format;
    }
}
