package cn.xuqiudong.basic.excel.model;

import lombok.Getter;

import java.util.List;
import java.util.Objects;

/**
 * 描述一个待导出的 Sheet。
 *
 * <p>显式列定义为空时读取 DTO 上的 {@code @ExcelColumn}。该类型会对数据
 * 和列定义进行防御性复制。</p>
 *
 * @param <T> 导出 DTO 类型
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelExportSheet<T> {

    /**
     * 可选的工作表标题；为空时不创建标题行。
     */
    private final String title;

    /**
     * Sheet 名称。
     */
    private final String sheetName;

    /**
     * 导出 DTO 类型。
     */
    private final Class<T> modelClass;

    /**
     * 待导出的数据。
     */
    private final List<T> data;

    /**
     * 本 Sheet 使用的显式列定义。
     */
    private final List<ExcelColumnDefinition> columns;

    /**
     * 创建不可变导出 Sheet 定义。
     *
     * @param sheetName  Sheet 名称
     * @param modelClass 导出 DTO 类型
     * @param data       待导出数据
     * @param columns    显式列定义，为空时使用 DTO 注解
     */
    public ExcelExportSheet(String sheetName, Class<T> modelClass, List<T> data,
                            List<ExcelColumnDefinition> columns) {
        this("", sheetName, modelClass, data, columns);
    }

    /**
     * 创建带可选标题的不可变导出 Sheet 定义。
     *
     * @param title      工作表标题，为空时不创建标题行
     * @param sheetName  Sheet 名称
     * @param modelClass 导出 DTO 类型
     * @param data       待导出数据
     * @param columns    显式列定义，为空时使用 DTO 注解
     */
    public ExcelExportSheet(String title, String sheetName, Class<T> modelClass, List<T> data,
                            List<ExcelColumnDefinition> columns) {
        this.title = normalize(title);
        this.sheetName = requireText(sheetName, "sheetName 不能为空");
        this.modelClass = Objects.requireNonNull(modelClass, "modelClass 不能为空");
        this.data = List.copyOf(Objects.requireNonNull(data, "data 不能为空"));
        this.columns = List.copyOf(Objects.requireNonNull(columns, "columns 不能为空"));
    }

    /**
     * 使用 DTO 注解创建导出 Sheet 定义。
     *
     * @param sheetName  Sheet 名称
     * @param modelClass 导出 DTO 类型
     * @param data       待导出数据
     * @param <T>        导出 DTO 类型
     * @return 导出 Sheet 定义
     */
    public static <T> ExcelExportSheet<T> of(String sheetName, Class<T> modelClass,
                                             List<T> data) {
        return new ExcelExportSheet<>(sheetName, modelClass, data, List.of());
    }

    /**
     * 使用 DTO 注解创建带标题的导出 Sheet 定义。
     *
     * @param title      工作表标题
     * @param sheetName  Sheet 名称
     * @param modelClass 导出 DTO 类型
     * @param data       待导出数据
     * @param <T>        导出 DTO 类型
     * @return 导出 Sheet 定义
     */
    public static <T> ExcelExportSheet<T> of(String title, String sheetName,
                                             Class<T> modelClass, List<T> data) {
        return new ExcelExportSheet<>(title, sheetName, modelClass, data, List.of());
    }

    /**
     * 清理可选文本配置。
     */
    private static String normalize(String value) {
        return value == null ? "" : value.trim();
    }

    /**
     * 校验并清理必需文本。
     *
     * @param value   原始文本
     * @param message 校验失败消息
     * @return 去除前后空白后的文本
     */
    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
