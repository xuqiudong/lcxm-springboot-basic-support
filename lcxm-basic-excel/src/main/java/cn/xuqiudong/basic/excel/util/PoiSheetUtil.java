package cn.xuqiudong.basic.excel.util;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;

import java.util.Objects;

/**
 * 提供可供默认实现和定制实现复用的 POI Sheet 通用操作。
 *
 * <p>工具方法不吞掉 POI 异常。无效区域或重叠合并等问题应由调用方感知，
 * 避免生成结构与预期不一致的 Excel 文件。</p>
 *
 * @author Vic.xu
 * @since 2026-12-09
 */
public final class PoiSheetUtil {

    /**
     * 工具类不允许实例化。
     */
    private PoiSheetUtil() {
    }

    /**
     * 合并指定的零基行列区域。
     *
     * @param sheet    目标 Sheet
     * @param firstRow 起始行索引
     * @param lastRow  结束行索引
     * @param firstCol 起始列索引
     * @param lastCol  结束列索引
     * @return 合并区域在 Sheet 中的索引
     * @throws NullPointerException     Sheet 为空时抛出
     * @throws IllegalArgumentException 区域无效或与已有合并区域冲突时抛出
     */
    public static int mergeCells(Sheet sheet, int firstRow, int lastRow,
                                 int firstCol, int lastCol) {
        Objects.requireNonNull(sheet, "sheet 不能为空");
        CellRangeAddress range = new CellRangeAddress(
                firstRow,
                lastRow,
                firstCol,
                lastCol);
        return sheet.addMergedRegion(range);
    }

    /**
     * 合并调用方已经创建的单元格区域。
     *
     * @param sheet 目标 Sheet
     * @param range 合并区域
     * @return 合并区域在 Sheet 中的索引
     * @throws NullPointerException     Sheet 或区域为空时抛出
     * @throws IllegalArgumentException 区域无效或与已有合并区域冲突时抛出
     */
    public static int mergeCells(Sheet sheet, CellRangeAddress range) {
        Objects.requireNonNull(sheet, "sheet 不能为空");
        Objects.requireNonNull(range, "range 不能为空");
        return sheet.addMergedRegion(range);
    }
}
