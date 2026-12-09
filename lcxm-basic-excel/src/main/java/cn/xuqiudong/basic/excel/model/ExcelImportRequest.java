package cn.xuqiudong.basic.excel.model;

import cn.xuqiudong.basic.excel.callback.ExcelRowReadController;
import cn.xuqiudong.basic.excel.enums.ExcelErrorStrategy;
import cn.xuqiudong.basic.excel.validation.ExcelRowValidator;
import lombok.Getter;

import java.util.List;
import java.util.Objects;

/**
 * 描述一次单 Sheet 导入的配置。
 *
 * <p>未设置 Sheet 名称或序号时读取第一个 Sheet。名称和序号互斥，所有
 * 行号及 Sheet 序号均从 1 开始。该类型为不可变对象。</p>
 *
 * @param <T> 导入 DTO 类型
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelImportRequest<T> {

    /**
     * 导入 DTO 类型。
     */
    private final Class<T> modelClass;

    /**
     * 指定的 Sheet 名称。
     */
    private final String sheetName;

    /**
     * 指定的 Sheet 序号。
     */
    private final Integer sheetNumber;

    /**
     * 表头所在行号。
     */
    private final int headerRowNumber;

    /**
     * 数据起始行号。
     */
    private final int dataStartRowNumber;

    /**
     * 文本是否默认去除前后空白。
     */
    private final boolean trimText;

    /**
     * 行错误处理策略。
     */
    private final ExcelErrorStrategy errorStrategy;

    /**
     * 本次导入使用的显式列定义。
     */
    private final List<ExcelColumnDefinition> columns;

    /**
     * DTO 转换前的行读取控制器。
     */
    private final ExcelRowReadController rowReadController;

    /**
     * DTO 转换后的可选行校验器。
     */
    private final ExcelRowValidator<T> rowValidator;

    /**
     * 根据构建器创建导入请求。
     *
     * @param builder 导入请求构建器
     */
    private ExcelImportRequest(Builder<T> builder) {
        this.modelClass = builder.modelClass;
        this.sheetName = normalize(builder.sheetName);
        this.sheetNumber = builder.sheetNumber;
        if (!sheetName.isEmpty() && sheetNumber != null) {
            throw new IllegalArgumentException("sheetName 与 sheetNumber 不能同时配置");
        }
        if (sheetNumber != null && sheetNumber < 1) {
            throw new IllegalArgumentException("sheetNumber 必须大于 0");
        }
        if (builder.headerRowNumber < 1) {
            throw new IllegalArgumentException("headerRowNumber 必须大于 0");
        }
        if (builder.dataStartRowNumber < 1) {
            throw new IllegalArgumentException("dataStartRowNumber 必须大于 0");
        }
        if (builder.dataStartRowNumber <= builder.headerRowNumber) {
            throw new IllegalArgumentException("dataStartRowNumber 必须位于表头行之后");
        }
        this.headerRowNumber = builder.headerRowNumber;
        this.dataStartRowNumber = builder.dataStartRowNumber;
        this.trimText = builder.trimText;
        this.errorStrategy = builder.errorStrategy;
        this.columns = List.copyOf(builder.columns);
        this.rowReadController = builder.rowReadController;
        this.rowValidator = builder.rowValidator;
    }

    /**
     * 创建导入请求构建器。
     *
     * @param modelClass 导入 DTO 类型
     * @param <T>        导入 DTO 类型
     * @return 导入请求构建器
     */
    public static <T> Builder<T> builder(Class<T> modelClass) {
        return new Builder<>(modelClass);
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
     * 单 Sheet 导入请求构建器。
     *
     * @param <T> 导入 DTO 类型
     * @author Vic.xu
     * @since 2026-11-19
     */
    public static final class Builder<T> {

        /**
         * 导入 DTO 类型。
         */
        private final Class<T> modelClass;

        /**
         * Sheet 名称。
         */
        private String sheetName;

        /**
         * Sheet 序号。
         */
        private Integer sheetNumber;

        /**
         * 表头行号。
         */
        private int headerRowNumber = 1;

        /**
         * 数据起始行号。
         */
        private int dataStartRowNumber = 2;

        /**
         * 文本是否去除前后空白。
         */
        private boolean trimText = true;

        /**
         * 行错误处理策略。
         */
        private ExcelErrorStrategy errorStrategy = ExcelErrorStrategy.FAST_FAIL;

        /**
         * 显式列定义。
         */
        private List<ExcelColumnDefinition> columns = List.of();

        /**
         * 行读取控制器。
         */
        private ExcelRowReadController rowReadController;

        /**
         * 行校验器。
         */
        private ExcelRowValidator<T> rowValidator;

        /**
         * 创建导入请求构建器。
         *
         * @param modelClass 导入 DTO 类型
         */
        private Builder(Class<T> modelClass) {
            this.modelClass = Objects.requireNonNull(modelClass, "modelClass 不能为空");
        }

        /**
         * 按名称选择 Sheet。
         *
         * @param sheetName Sheet 名称
         * @return 当前构建器
         */
        public Builder<T> sheetName(String sheetName) {
            this.sheetName = sheetName;
            return this;
        }

        /**
         * 按从 1 开始的序号选择 Sheet。
         *
         * @param sheetNumber Sheet 序号
         * @return 当前构建器
         */
        public Builder<T> sheetNumber(int sheetNumber) {
            this.sheetNumber = sheetNumber;
            return this;
        }

        /**
         * 设置从 1 开始的表头行号。
         *
         * @param headerRowNumber 表头行号
         * @return 当前构建器
         */
        public Builder<T> headerRowNumber(int headerRowNumber) {
            this.headerRowNumber = headerRowNumber;
            return this;
        }

        /**
         * 设置从 1 开始的数据起始行号。
         *
         * @param dataStartRowNumber 数据起始行号
         * @return 当前构建器
         */
        public Builder<T> dataStartRowNumber(int dataStartRowNumber) {
            this.dataStartRowNumber = dataStartRowNumber;
            return this;
        }

        /**
         * 设置文本是否默认去除前后空白。
         *
         * @param trimText 是否去除前后空白
         * @return 当前构建器
         */
        public Builder<T> trimText(boolean trimText) {
            this.trimText = trimText;
            return this;
        }

        /**
         * 设置行错误处理策略。
         *
         * @param errorStrategy 行错误处理策略
         * @return 当前构建器
         */
        public Builder<T> errorStrategy(ExcelErrorStrategy errorStrategy) {
            this.errorStrategy = Objects.requireNonNull(errorStrategy, "errorStrategy 不能为空");
            return this;
        }

        /**
         * 设置本次导入的完整显式列定义。
         *
         * @param columns 显式列定义
         * @return 当前构建器
         */
        public Builder<T> columns(List<ExcelColumnDefinition> columns) {
            this.columns = List.copyOf(Objects.requireNonNull(columns, "columns 不能为空"));
            return this;
        }

        /**
         * 设置 DTO 转换前的行读取控制器。
         *
         * @param rowReadController 行读取控制器
         * @return 当前构建器
         */
        public Builder<T> rowReadController(ExcelRowReadController rowReadController) {
            this.rowReadController = Objects.requireNonNull(rowReadController,
                    "rowReadController 不能为空");
            return this;
        }

        /**
         * 设置 DTO 转换后的行校验器。
         *
         * @param rowValidator 行校验器
         * @return 当前构建器
         */
        public Builder<T> rowValidator(ExcelRowValidator<T> rowValidator) {
            this.rowValidator = Objects.requireNonNull(rowValidator, "rowValidator 不能为空");
            return this;
        }

        /**
         * 创建不可变导入请求。
         *
         * @return 单 Sheet 导入请求
         */
        public ExcelImportRequest<T> build() {
            return new ExcelImportRequest<>(this);
        }
    }
}
