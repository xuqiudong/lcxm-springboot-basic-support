package cn.xuqiudong.basic.excel.convert;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

/**
 * 提供 Excel 原始值到常用 Java 类型的严格转换。
 *
 * <p>该组件只处理基础类型，不负责字段级业务转换。无法识别或无法精确转换的
 * 值会抛出异常，由导入流程记录为可定位的单元格错误。</p>
 *
 * @author Vic.xu
 * @since 2026-11-20
 */
public final class ExcelTypeConversion {

    /**
     * 工具类不允许实例化。
     */
    private ExcelTypeConversion() {
    }

    /**
     * 将 Excel 原始值转换为目标字段类型。
     *
     * @param value      Excel 原始值
     * @param targetType DTO 字段类型
     * @param format     文本日期或时间格式
     * @return 转换后的字段值
     * @throws IllegalArgumentException 值与目标类型不兼容时抛出
     */
    public static Object convert(Object value, Class<?> targetType, String format) {
        if (value == null || targetType.isInstance(value)) {
            return value;
        }
        if (targetType == String.class) {
            return value.toString();
        }
        if (value instanceof Date date) {
            Object temporal = convertDate(date, targetType);
            if (temporal != null) {
                return temporal;
            }
        }
        String text = value.toString();
        if (targetType == Boolean.class || targetType == boolean.class) {
            return toBoolean(text);
        }
        if (targetType == Byte.class || targetType == byte.class) {
            return new BigDecimal(text).byteValueExact();
        }
        if (targetType == Short.class || targetType == short.class) {
            return new BigDecimal(text).shortValueExact();
        }
        if (targetType == Integer.class || targetType == int.class) {
            return new BigDecimal(text).intValueExact();
        }
        if (targetType == Long.class || targetType == long.class) {
            return new BigDecimal(text).longValueExact();
        }
        if (targetType == Float.class || targetType == float.class) {
            return Float.valueOf(text);
        }
        if (targetType == Double.class || targetType == double.class) {
            return Double.valueOf(text);
        }
        if (targetType == BigDecimal.class) {
            return new BigDecimal(text);
        }
        if (targetType == Character.class || targetType == char.class) {
            if (text.length() == 1) {
                return text.charAt(0);
            }
            throw new IllegalArgumentException("无法转换为字符: " + text);
        }
        if (targetType == LocalDate.class || targetType == LocalDateTime.class
                || targetType == LocalTime.class) {
            return parseTemporal(text, targetType, format);
        }
        if (targetType.isEnum()) {
            @SuppressWarnings({"rawtypes", "unchecked"})
            Object enumValue = Enum.valueOf((Class<? extends Enum>) targetType, text);
            return enumValue;
        }
        throw new IllegalArgumentException("暂不支持的目标类型: " + targetType.getName());
    }

    /**
     * 将 Excel 日期值转换为 Java 时间类型。
     */
    private static Object convertDate(Date date, Class<?> targetType) {
        if (targetType == LocalDate.class) {
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (targetType == LocalDateTime.class) {
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (targetType == LocalTime.class) {
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalTime();
        }
        return null;
    }

    /**
     * 严格解析布尔值，避免任意文本被静默解释为 false。
     */
    private static boolean toBoolean(String text) {
        if ("true".equalsIgnoreCase(text) || "1".equals(text)) {
            return true;
        }
        if ("false".equalsIgnoreCase(text) || "0".equals(text)) {
            return false;
        }
        throw new IllegalArgumentException("无法转换为布尔值: " + text);
    }

    /**
     * 按字段格式严格解析文本日期或时间。
     */
    private static Object parseTemporal(String text, Class<?> targetType, String format) {
        if (format == null || format.isBlank()) {
            throw new IllegalArgumentException("文本日期或时间转换必须配置 format");
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        try {
            if (targetType == LocalDate.class) {
                return LocalDate.parse(text, formatter);
            }
            if (targetType == LocalDateTime.class) {
                return LocalDateTime.parse(text, formatter);
            }
            return LocalTime.parse(text, formatter);
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("日期或时间格式不匹配: " + text, exception);
        }
    }
}
