package cn.xuqiudong.basic.excel.exception;

import java.util.Objects;

/**
 * Excel 文件、结构、配置及读写失败时抛出的模块统一异常。
 *
 * <p>可定位到具体数据行列的转换或校验问题不抛出本异常，而是写入导入结果。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
public class ExcelException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 异常类别。
     */
    private final ExcelExceptionCategory category;

    /**
     * 创建 Excel 模块异常。
     *
     * @param category 异常类别
     * @param message  异常消息
     */
    public ExcelException(ExcelExceptionCategory category, String message) {
        super(message);
        this.category = Objects.requireNonNull(category, "category 不能为空");
    }

    /**
     * 创建包含原始异常的 Excel 模块异常。
     *
     * @param category 异常类别
     * @param message  异常消息
     * @param cause    原始异常
     */
    public ExcelException(ExcelExceptionCategory category, String message, Throwable cause) {
        super(message, cause);
        this.category = Objects.requireNonNull(category, "category 不能为空");
    }

    /**
     * 获取异常类别。
     *
     * @return 异常类别
     */
    public ExcelExceptionCategory getCategory() {
        return category;
    }
}
