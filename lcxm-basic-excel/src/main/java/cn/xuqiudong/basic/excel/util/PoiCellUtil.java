package cn.xuqiudong.basic.excel.util;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.FormulaEvaluator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Objects;

/**
 * 提供 POI 单元格与常用 Java 值之间的通用读写操作。
 *
 * <p>该工具只处理底层值，不负责文本清理、字段转换、格式设置或错误收集，
 * 可供默认实现及业务自定义的 POI 导入导出实现复用。</p>
 *
 * @author Vic.xu
 * @since 2026-12-09
 */
public final class PoiCellUtil {

    /**
     * Excel 存储纯时间值时使用的日期基准。
     */
    private static final LocalDate EXCEL_TIME_BASE_DATE = LocalDate.of(1899, 12, 30);

    /**
     * 工具类不允许实例化。
     */
    private PoiCellUtil() {
    }

    /**
     * 读取单元格结果值，公式单元格先计算再按结果类型读取。
     *
     * @param cell      POI 单元格
     * @param evaluator 当前工作簿的公式计算器
     * @return 字符串、数字、日期、布尔值或 {@code null}
     */
    public static Object readValue(Cell cell, FormulaEvaluator evaluator) {
        Objects.requireNonNull(cell, "cell 不能为空");
        Objects.requireNonNull(evaluator, "evaluator 不能为空");
        CellType type = cell.getCellType();
        if (type == CellType.FORMULA) {
            type = evaluator.evaluateFormulaCell(cell);
        }

        return switch (type) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> readNumericValue(cell);
            case BOOLEAN -> cell.getBooleanCellValue();
            default -> null;
        };
    }

    /**
     * 按 Java 值类型写入 POI 单元格。
     *
     * @param cell  POI 单元格
     * @param value 待写入值，为空时保留空白单元格
     */
    public static void writeValue(Cell cell, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof String text) {
            cell.setCellValue(text);
        } else if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
        } else if (value instanceof Boolean booleanValue) {
            cell.setCellValue(booleanValue);
        } else if (value instanceof Date date) {
            cell.setCellValue(date);
        } else if (value instanceof LocalDate localDate) {
            cell.setCellValue(toDate(localDate.atStartOfDay()));
        } else if (value instanceof LocalDateTime localDateTime) {
            cell.setCellValue(toDate(localDateTime));
        } else if (value instanceof LocalTime localTime) {
            cell.setCellValue(toDate(localTime.atDate(EXCEL_TIME_BASE_DATE)));
        } else if (value instanceof Enum<?> enumValue) {
            cell.setCellValue(enumValue.name());
        } else {
            cell.setCellValue(value.toString());
        }
    }

    /**
     * 区分 Excel 数字与日期单元格。
     *
     * @param cell 数字类型单元格
     * @return {@link Date} 或保持精度语义的 {@link BigDecimal}
     */
    private static Object readNumericValue(Cell cell) {
        if (DateUtil.isCellDateFormatted(cell)) {
            return cell.getDateCellValue();
        }
        return BigDecimal.valueOf(cell.getNumericCellValue());
    }

    /**
     * 按系统默认时区将本地日期时间转换为 POI 支持的日期值。
     *
     * @param value 本地日期时间
     * @return 旧式日期值
     */
    private static Date toDate(LocalDateTime value) {
        return Date.from(value.atZone(ZoneId.systemDefault()).toInstant());
    }
}
