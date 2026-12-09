package cn.xuqiudong.basic.excel.util;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;

/**
 * 创建可供常规和定制化 POI 导出复用的默认 Excel 样式。
 *
 * <p>POI 样式只能在所属 Workbook 中使用，因此所有方法都要求传入当前工作簿，
 * 不缓存或跨工作簿共享样式实例。</p>
 *
 * @author Vic.xu
 * @since 2026-12-09
 */
public final class PoiExcelStyleUtil {

    /**
     * 默认标题字号。
     */
    public static final short DEFAULT_TITLE_FONT_SIZE = 16;

    /**
     * 默认表头背景色。
     */
    public static final IndexedColors DEFAULT_HEADER_BACKGROUND = IndexedColors.GREY_25_PERCENT;

    /**
     * 工具类不允许实例化。
     */
    private PoiExcelStyleUtil() {
    }

    /**
     * 创建默认标题样式。
     *
     * @param workbook 当前工作簿
     * @return 标题样式
     */
    public static CellStyle createTitleStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints(DEFAULT_TITLE_FONT_SIZE);
        style.setFont(font);
        return style;
    }

    /**
     * 创建默认表头样式。
     *
     * @param workbook 当前工作簿
     * @return 表头样式
     */
    public static CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        applyThinBorder(style);
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setFillForegroundColor(DEFAULT_HEADER_BACKGROUND.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    /**
     * 创建默认正文样式。
     *
     * @param workbook 当前工作簿
     * @return 正文样式
     */
    public static CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        applyThinBorder(style);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }

    /**
     * 基于正文样式创建带数据格式的列样式。
     *
     * @param workbook  当前工作簿
     * @param baseStyle 基础正文样式
     * @param format    POI 数据格式，为空时直接返回基础样式
     * @return 可供当前列复用的样式
     */
    public static CellStyle createColumnStyle(Workbook workbook,
                                              CellStyle baseStyle,
                                              String format) {
        if (format == null || format.isBlank()) {
            return baseStyle;
        }

        CellStyle style = workbook.createCellStyle();
        style.cloneStyleFrom(baseStyle);
        short dataFormat = workbook.createDataFormat().getFormat(format);
        style.setDataFormat(dataFormat);
        return style;
    }

    /**
     * 为样式设置四周细边框。
     *
     * @param style 待修改样式
     */
    public static void applyThinBorder(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }
}
