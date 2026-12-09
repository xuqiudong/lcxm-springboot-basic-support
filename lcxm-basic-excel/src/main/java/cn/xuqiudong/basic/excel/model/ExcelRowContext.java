package cn.xuqiudong.basic.excel.model;

import lombok.Getter;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DTO 转换前提供给行读取控制器的原始行上下文。
 *
 * <p>单元格映射以从 1 开始的列号为键，并保持原始列顺序。上下文会复制
 * 调用方数据，防止回调修改导入器内部状态。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelRowContext {

    /**
     * Sheet 名称。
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
     * 以从 1 开始的列号为键的原始单元格值。
     */
    private final Map<Integer, Object> cellValues;

    /**
     * 创建原始行上下文。
     *
     * @param sheetName   Sheet 名称
     * @param sheetNumber Sheet 序号
     * @param rowNumber   原始行号
     * @param cellValues  原始单元格值
     */
    public ExcelRowContext(String sheetName, int sheetNumber, int rowNumber,
                           Map<Integer, Object> cellValues) {
        this.sheetName = sheetName;
        this.sheetNumber = sheetNumber;
        this.rowNumber = rowNumber;
        this.cellValues = Collections.unmodifiableMap(new LinkedHashMap<>(cellValues));
    }

}
