package cn.xuqiudong.basic.excel;

import cn.xuqiudong.basic.excel.model.ExcelExportSheet;
import cn.xuqiudong.basic.excel.model.ExcelImportRequest;
import cn.xuqiudong.basic.excel.model.ExcelImportResult;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Excel 导入导出的静态工具入口。
 *
 * <p>简单场景使用便捷重载；需要指定 Sheet、列映射或回调时，传入完整请求对象。</p>
 *
 * @author Vic.xu
 * @since 2026-11-20
 */
public final class ExcelUtil {

    /**
     * 默认 POI 导入器，工具实例生命周期内复用。
     */
    private static final PoiExcelImporter IMPORTER = new PoiExcelImporter();

    /**
     * 默认 POI 导出器，工具实例生命周期内复用。
     */
    private static final PoiExcelExporter EXPORTER = new PoiExcelExporter();

    /**
     * 禁止实例化静态工具类。
     */
    private ExcelUtil() {
    }

    /**
     * 按默认配置从输入流导入第一个 Sheet。
     *
     * @param inputStream Excel 输入流，由调用方关闭
     * @param modelClass  导入 DTO 类型
     * @param <T>         导入 DTO 类型
     * @return 导入记录和错误
     */
    public static <T> ExcelImportResult<T> read(InputStream inputStream, Class<T> modelClass) {
        return read(inputStream, ExcelImportRequest.builder(modelClass).build());
    }

    /**
     * 按指定请求从输入流导入一个 Sheet。
     *
     * @param inputStream Excel 输入流，由调用方关闭
     * @param request     导入请求
     * @param <T>         导入 DTO 类型
     * @return 导入记录和错误
     */
    public static <T> ExcelImportResult<T> read(InputStream inputStream,
                                                ExcelImportRequest<T> request) {
        return IMPORTER.read(inputStream, request);
    }

    /**
     * 按默认配置从文件导入第一个 Sheet。
     *
     * @param file       Excel 文件
     * @param modelClass 导入 DTO 类型
     * @param <T>        导入 DTO 类型
     * @return 导入记录和错误
     */
    public static <T> ExcelImportResult<T> read(File file, Class<T> modelClass) {
        return read(file, ExcelImportRequest.builder(modelClass).build());
    }

    /**
     * 按指定请求从文件导入一个 Sheet。
     *
     * @param file    Excel 文件
     * @param request 导入请求
     * @param <T>     导入 DTO 类型
     * @return 导入记录和错误
     */
    public static <T> ExcelImportResult<T> read(File file, ExcelImportRequest<T> request) {
        Objects.requireNonNull(file, "file 不能为空");
        return IMPORTER.read(file, request);
    }

    /**
     * 按默认配置从路径导入第一个 Sheet。
     *
     * @param path       Excel 文件路径
     * @param modelClass 导入 DTO 类型
     * @param <T>        导入 DTO 类型
     * @return 导入记录和错误
     */
    public static <T> ExcelImportResult<T> read(Path path, Class<T> modelClass) {
        return read(path, ExcelImportRequest.builder(modelClass).build());
    }

    /**
     * 按指定请求从路径导入一个 Sheet。
     *
     * @param path    Excel 文件路径
     * @param request 导入请求
     * @param <T>     导入 DTO 类型
     * @return 导入记录和错误
     */
    public static <T> ExcelImportResult<T> read(Path path, ExcelImportRequest<T> request) {
        Objects.requireNonNull(path, "path 不能为空");
        return IMPORTER.read(path, request);
    }

    /**
     * 将单个 Sheet 写入输出流。
     *
     * @param outputStream Excel 输出流，由调用方关闭
     * @param sheetName    Sheet 名称
     * @param modelClass   DTO 类型
     * @param data         导出数据
     * @param <T>          DTO 类型
     */
    public static <T> void write(OutputStream outputStream, String sheetName,
                                 Class<T> modelClass, List<T> data) {
        write(outputStream, List.of(ExcelExportSheet.of(sheetName, modelClass, data)));
    }

    /**
     * 将带标题的单个 Sheet 写入输出流。
     *
     * @param outputStream Excel 输出流，由调用方关闭
     * @param title        工作表标题
     * @param sheetName    Sheet 名称
     * @param modelClass   DTO 类型
     * @param data         导出数据
     * @param <T>          DTO 类型
     */
    public static <T> void write(OutputStream outputStream, String title, String sheetName,
                                 Class<T> modelClass, List<T> data) {
        ExcelExportSheet<T> sheet = ExcelExportSheet.of(title, sheetName, modelClass, data);
        write(outputStream, List.of(sheet));
    }

    /**
     * 将多个 Sheet 写入输出流。
     *
     * @param outputStream Excel 输出流，由调用方关闭
     * @param sheets       Sheet 定义，至少包含一个 Sheet
     */
    public static void write(OutputStream outputStream,
                             List<? extends ExcelExportSheet<?>> sheets) {
        EXPORTER.write(outputStream, sheets);
    }

    /**
     * 将单个 Sheet 写入文件。
     *
     * @param file       Excel 文件
     * @param sheetName  Sheet 名称
     * @param modelClass DTO 类型
     * @param data       导出数据
     * @param <T>        DTO 类型
     */
    public static <T> void write(File file, String sheetName, Class<T> modelClass,
                                 List<T> data) {
        write(file, List.of(ExcelExportSheet.of(sheetName, modelClass, data)));
    }

    /**
     * 将带标题的单个 Sheet 写入文件。
     */
    public static <T> void write(File file, String title, String sheetName,
                                 Class<T> modelClass, List<T> data) {
        ExcelExportSheet<T> sheet = ExcelExportSheet.of(title, sheetName, modelClass, data);
        write(file, List.of(sheet));
    }

    /**
     * 将多个 Sheet 写入文件。
     *
     * @param file   Excel 文件
     * @param sheets Sheet 定义，至少包含一个 Sheet
     */
    public static void write(File file, List<? extends ExcelExportSheet<?>> sheets) {
        Objects.requireNonNull(file, "file 不能为空");
        EXPORTER.write(file, sheets);
    }

    /**
     * 将单个 Sheet 写入路径。
     *
     * @param path       Excel 文件路径
     * @param sheetName  Sheet 名称
     * @param modelClass DTO 类型
     * @param data       导出数据
     * @param <T>        DTO 类型
     */
    public static <T> void write(Path path, String sheetName, Class<T> modelClass,
                                 List<T> data) {
        write(path, List.of(ExcelExportSheet.of(sheetName, modelClass, data)));
    }

    /**
     * 将带标题的单个 Sheet 写入路径。
     */
    public static <T> void write(Path path, String title, String sheetName,
                                 Class<T> modelClass, List<T> data) {
        ExcelExportSheet<T> sheet = ExcelExportSheet.of(title, sheetName, modelClass, data);
        write(path, List.of(sheet));
    }

    /**
     * 将多个 Sheet 写入路径。
     *
     * @param path   Excel 文件路径
     * @param sheets Sheet 定义，至少包含一个 Sheet
     */
    public static void write(Path path, List<? extends ExcelExportSheet<?>> sheets) {
        Objects.requireNonNull(path, "path 不能为空");
        EXPORTER.write(path, sheets);
    }
}
