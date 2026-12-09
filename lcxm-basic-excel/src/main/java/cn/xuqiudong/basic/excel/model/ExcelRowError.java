package cn.xuqiudong.basic.excel.model;

import lombok.Getter;

import java.util.Objects;

/**
 * 描述导入过程中可定位到具体行列的数据错误。
 *
 * <p>文件不可读、Sheet 不存在及表头缺失等结构错误不使用本模型，
 * 而是抛出 Excel 模块异常。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelRowError {

    /**
     * Sheet 名称。
     */
    private final String sheetName;

    /**
     * 从 1 开始的原始行号。
     */
    private final int rowNumber;

    /**
     * 从 1 开始的原始列号。
     */
    private final int columnNumber;

    /**
     * 可直接展示或记录的错误消息。
     */
    private final String message;

    /**
     * 创建行级错误。
     *
     * @param sheetName    Sheet 名称
     * @param rowNumber    原始行号
     * @param columnNumber 原始列号
     * @param message      错误消息
     */
    public ExcelRowError(String sheetName, int rowNumber, int columnNumber, String message) {
        this.sheetName = Objects.requireNonNull(sheetName, "sheetName 不能为空");
        if (rowNumber < 1) {
            throw new IllegalArgumentException("rowNumber 必须大于 0");
        }
        if (columnNumber < 1) {
            throw new IllegalArgumentException("columnNumber 必须大于 0");
        }
        this.rowNumber = rowNumber;
        this.columnNumber = columnNumber;
        this.message = Objects.requireNonNull(message, "message 不能为空");
    }

}
