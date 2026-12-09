package cn.xuqiudong.basic.excel.util;

import cn.xuqiudong.basic.excel.exception.ExcelException;
import cn.xuqiudong.basic.excel.exception.ExcelExceptionCategory;

/**
 * 提供 Excel 列标与零基列索引之间的转换。
 *
 * @author Vic.xu
 * @since 2026-12-09
 */
public final class ExcelColumnUtil {

    /**
     * 工具类不允许实例化。
     */
    private ExcelColumnUtil() {
    }

    /**
     * 将 A、Z、AA 等 Excel 列标转换为从零开始的列索引。
     *
     * @param column Excel 列标
     * @return 从零开始的列索引
     * @throws ExcelException 列标为空或包含非英文字母时抛出
     */
    public static int toColumnIndex(String column) {
        if (column == null || column.isBlank()) {
            throw invalidColumn(column);
        }

        long result = 0;
        long maximumColumnNumber = (long) Integer.MAX_VALUE + 1;
        String normalizedColumn = column.trim().toUpperCase();
        for (char character : normalizedColumn.toCharArray()) {
            if (character < 'A' || character > 'Z') {
                throw invalidColumn(column);
            }
            int digit = character - 'A' + 1;
            if (result > (maximumColumnNumber - digit) / 26) {
                throw invalidColumn(column);
            }
            result = result * 26 + digit;
        }
        return (int) result - 1;
    }

    /**
     * 将从零开始的列索引转换为 A、Z、AA 等 Excel 列标。
     *
     * @param columnIndex 从零开始的列索引
     * @return Excel 列标
     * @throws ExcelException 列索引小于零时抛出
     */
    public static String toColumnName(int columnIndex) {
        if (columnIndex < 0) {
            throw new ExcelException(
                    ExcelExceptionCategory.CONFIGURATION,
                    "Excel 列索引不能小于 0: " + columnIndex);
        }

        StringBuilder result = new StringBuilder();
        long remaining = (long) columnIndex + 1;
        while (remaining > 0) {
            int remainder = (int) ((remaining - 1) % 26);
            result.append((char) ('A' + remainder));
            remaining = (remaining - 1) / 26;
        }
        return result.reverse().toString();
    }

    /**
     * 创建统一的无效列标异常。
     *
     * @param column 原始列标
     * @return 配置异常
     */
    private static ExcelException invalidColumn(String column) {
        return new ExcelException(
                ExcelExceptionCategory.CONFIGURATION,
                "无效的 Excel 列标: " + column);
    }
}
