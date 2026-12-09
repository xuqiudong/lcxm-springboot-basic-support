package cn.xuqiudong.basic.excel.model;

import cn.xuqiudong.basic.excel.convert.ExcelValueConverter;
import lombok.Getter;

import java.util.Objects;

/**
 * 描述一次导入或导出操作使用的显式列定义。
 *
 * <p>请求包含显式列定义时，将其作为本次操作的完整映射，不再合并 DTO
 * 上的 {@code @ExcelColumn}。该类型为不可变对象，可安全地在多个请求间复用。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelColumnDefinition {

    /**
     * DTO 字段名称。
     */
    private final String fieldName;

    /**
     * 导入匹配的表头及导出的列标题。
     */
    private final String header;

    /**
     * 导入使用的固定 Excel 列标。
     */
    private final String col;

    /**
     * 导入时对应列是否必须存在。
     */
    private final boolean required;

    /**
     * 导出列顺序。
     */
    private final int order;

    /**
     * 导入解析或导出显示格式。
     */
    private final String format;

    /**
     * 导出列宽。
     */
    private final int width;

    /**
     * 本次操作使用的显式字段转换器。
     */
    private final ExcelValueConverter<?> converter;

    /**
     * 根据构建器创建显式列定义。
     *
     * @param builder 列定义构建器
     */
    private ExcelColumnDefinition(Builder builder) {
        this.fieldName = requireText(builder.fieldName, "fieldName 不能为空");
        this.header = normalize(builder.header);
        this.col = normalize(builder.col).toUpperCase();
        this.required = builder.required;
        this.order = builder.order;
        this.format = normalize(builder.format);
        if (builder.width == 0 || builder.width < -1) {
            throw new IllegalArgumentException("width 必须大于 0 或等于 -1");
        }
        this.width = builder.width;
        this.converter = builder.converter;
    }

    /**
     * 创建列定义构建器。
     *
     * @param fieldName DTO 字段名称
     * @return 列定义构建器
     */
    public static Builder builder(String fieldName) {
        return new Builder(fieldName);
    }

    /**
     * 清理可选文本配置。
     *
     * @param value 原始配置
     * @return 去除前后空白后的配置，原值为空时返回空字符串
     */
    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * 校验必需文本配置。
     *
     * @param value   原始配置
     * @param message 校验失败消息
     * @return 去除前后空白后的配置
     */
    private static String requireText(String value, String message) {
        String normalized = normalize(value);
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return normalized;
    }

    /**
     * 显式列定义构建器。
     *
     * @author Vic.xu
     * @since 2026-11-19
     */
    public static final class Builder {

        /**
         * DTO 字段名称。
         */
        private final String fieldName;

        /**
         * 表头名称。
         */
        private String header;

        /**
         * 固定 Excel 列标。
         */
        private String col;

        /**
         * 对应列是否必须存在。
         */
        private boolean required;

        /**
         * 导出列顺序。
         */
        private int order = Integer.MAX_VALUE;

        /**
         * 格式表达式。
         */
        private String format;

        /**
         * 导出列宽。
         */
        private int width = -1;

        /**
         * 显式字段转换器。
         */
        private ExcelValueConverter<?> converter;

        /**
         * 创建构建器。
         *
         * @param fieldName DTO 字段名称
         */
        private Builder(String fieldName) {
            this.fieldName = Objects.requireNonNull(fieldName, "fieldName 不能为空");
        }

        /**
         * 设置表头名称。
         *
         * @param header 表头名称
         * @return 当前构建器
         */
        public Builder header(String header) {
            this.header = header;
            return this;
        }

        /**
         * 设置导入使用的固定 Excel 列标。
         *
         * @param col Excel 列标
         * @return 当前构建器
         */
        public Builder col(String col) {
            this.col = col;
            return this;
        }

        /**
         * 设置导入时对应列是否必须存在。
         *
         * @param required 是否必须存在
         * @return 当前构建器
         */
        public Builder required(boolean required) {
            this.required = required;
            return this;
        }

        /**
         * 设置导出列顺序。
         *
         * @param order 导出顺序
         * @return 当前构建器
         */
        public Builder order(int order) {
            this.order = order;
            return this;
        }

        /**
         * 设置导入解析或导出显示格式。
         *
         * @param format 格式表达式
         * @return 当前构建器
         */
        public Builder format(String format) {
            this.format = format;
            return this;
        }

        /**
         * 设置导出列宽。
         *
         * @param width 列宽，必须大于零
         * @return 当前构建器
         */
        public Builder width(int width) {
            this.width = width;
            return this;
        }

        /**
         * 设置本次操作使用的显式字段转换器。
         *
         * @param converter 字段转换器
         * @return 当前构建器
         */
        public Builder converter(ExcelValueConverter<?> converter) {
            this.converter = Objects.requireNonNull(converter, "converter 不能为空");
            return this;
        }

        /**
         * 创建不可变列定义。
         *
         * @return 显式列定义
         */
        public ExcelColumnDefinition build() {
            return new ExcelColumnDefinition(this);
        }
    }
}
