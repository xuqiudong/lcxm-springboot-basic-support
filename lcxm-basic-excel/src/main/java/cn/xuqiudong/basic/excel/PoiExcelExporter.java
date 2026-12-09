package cn.xuqiudong.basic.excel;

import cn.xuqiudong.basic.excel.annotation.ExcelColumn;
import cn.xuqiudong.basic.excel.convert.ExcelValueConverter;
import cn.xuqiudong.basic.excel.exception.ExcelException;
import cn.xuqiudong.basic.excel.exception.ExcelExceptionCategory;
import cn.xuqiudong.basic.excel.metadata.ExcelModelMetadata;
import cn.xuqiudong.basic.excel.model.ExcelCellContext;
import cn.xuqiudong.basic.excel.model.ExcelColumnDefinition;
import cn.xuqiudong.basic.excel.model.ExcelExportSheet;
import cn.xuqiudong.basic.excel.util.PoiCellUtil;
import cn.xuqiudong.basic.excel.util.PoiExcelStyleUtil;
import cn.xuqiudong.basic.excel.util.PoiSheetUtil;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * 基于 Apache POI 的常规工作簿导出器。
 *
 * <p>公共 {@code write} 方法负责资源和异常边界；标题、表头、数据、样式及
 * 单元格写入分别由独立的 {@code protected} 方法完成。定制导出器可以继承本类，
 * 仅覆盖需要调整的步骤，并复用其余标准流程。</p>
 *
 * @author Vic.xu
 * @since 2026-11-20
 */
public class PoiExcelExporter {

    /**
     * 未配置格式时日期字段的默认显示格式。
     */
    protected static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 未配置格式时日期时间字段的默认显示格式。
     */
    protected static final String DEFAULT_DATE_TIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 未配置格式时纯时间字段的默认显示格式。
     */
    protected static final String DEFAULT_TIME_FORMAT = "HH:mm:ss";

    /**
     * 默认标题行高，单位为 point。
     */
    protected static final float DEFAULT_TITLE_ROW_HEIGHT = 26F;

    /**
     * 将多个 Sheet 写入调用方提供的输出流。
     *
     * @param outputStream Excel 输出流，由调用方关闭
     * @param sheets       Sheet 定义，至少包含一个
     * @throws ExcelException 配置不合法或工作簿写入失败时抛出
     */
    public void write(OutputStream outputStream,
                      List<? extends ExcelExportSheet<?>> sheets) {
        Objects.requireNonNull(outputStream, "outputStream 不能为空");
        validateSheets(sheets);

        try (Workbook workbook = createWorkbook()) {
            writeSheets(workbook, sheets);
            workbook.write(outputStream);
        } catch (ExcelException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ExcelException(
                    ExcelExceptionCategory.WRITE,
                    "写入 Excel 失败",
                    exception);
        }
    }

    /**
     * 将多个 Sheet 写入文件，并关闭内部打开的输出流。
     *
     * @param file   Excel 文件
     * @param sheets Sheet 定义
     */
    public void write(File file, List<? extends ExcelExportSheet<?>> sheets) {
        Objects.requireNonNull(file, "file 不能为空");
        write(file.toPath(), sheets);
    }

    /**
     * 将多个 Sheet 写入路径，并关闭内部打开的输出流。
     *
     * @param path   Excel 文件路径
     * @param sheets Sheet 定义
     */
    public void write(Path path, List<? extends ExcelExportSheet<?>> sheets) {
        Objects.requireNonNull(path, "path 不能为空");
        validateXlsxPath(path);

        try (OutputStream outputStream = Files.newOutputStream(path)) {
            write(outputStream, sheets);
        } catch (IOException exception) {
            throw new ExcelException(
                    ExcelExceptionCategory.FILE,
                    "无法写入 Excel 文件: " + path,
                    exception);
        }
    }

    /**
     * 创建本次导出使用的工作簿。
     *
     * <p>子类可以覆盖该方法提供其他 POI Workbook 实现，但必须保证生成的文件
     * 类型与公共 API 约定一致。</p>
     *
     * @return 新工作簿
     */
    protected Workbook createWorkbook() {
        return new XSSFWorkbook();
    }

    /**
     * 校验 Sheet 集合存在且名称不重复。
     */
    protected void validateSheets(List<? extends ExcelExportSheet<?>> sheets) {
        Objects.requireNonNull(sheets, "sheets 不能为空");
        if (sheets.isEmpty()) {
            throw new ExcelException(
                    ExcelExceptionCategory.CONFIGURATION,
                    "至少需要一个导出 Sheet");
        }

        Set<String> sheetNames = new HashSet<>();
        for (ExcelExportSheet<?> sheet : sheets) {
            if (!sheetNames.add(sheet.getSheetName())) {
                throw new ExcelException(
                        ExcelExceptionCategory.CONFIGURATION,
                        "Sheet 名称重复: " + sheet.getSheetName());
            }
        }
    }

    /**
     * 按集合顺序写入所有 Sheet，并维护从 1 开始的 Sheet 序号。
     */
    protected void writeSheets(Workbook workbook,
                               List<? extends ExcelExportSheet<?>> sheets)
            throws ReflectiveOperationException {
        for (int sheetIndex = 0; sheetIndex < sheets.size(); sheetIndex++) {
            ExcelExportSheet<?> exportSheet = sheets.get(sheetIndex);
            writeSheet(workbook, exportSheet, sheetIndex + 1);
        }
    }

    /**
     * 写入单个 Sheet 的标题、表头和数据。
     *
     * <p>本方法只负责组织步骤，具体内容由更小的方法完成，方便子类按步骤覆盖。</p>
     */
    protected void writeSheet(Workbook workbook, ExcelExportSheet<?> exportSheet,
                              int sheetNumber) throws ReflectiveOperationException {
        List<ExportColumn> columns = resolveColumns(exportSheet);
        Sheet sheet = workbook.createSheet(exportSheet.getSheetName());

        int headerRowIndex = writeTitle(
                workbook,
                sheet,
                exportSheet.getTitle(),
                columns.size());
        int dataStartRowIndex = writeHeader(
                workbook,
                sheet,
                headerRowIndex,
                columns);
        writeData(
                workbook,
                sheet,
                exportSheet,
                sheetNumber,
                dataStartRowIndex,
                columns);
    }

    /**
     * 写入可选标题，并返回表头应写入的零基行索引。
     *
     * @return 没有标题时返回 0，写入标题后返回 1
     */
    protected int writeTitle(Workbook workbook, Sheet sheet, String title,
                             int columnCount) {
        if (title == null || title.isBlank()) {
            return 0;
        }

        Row titleRow = sheet.createRow(0);
        titleRow.setHeightInPoints(DEFAULT_TITLE_ROW_HEIGHT);
        Cell titleCell = titleRow.createCell(0);
        titleCell.setCellValue(title);
        titleCell.setCellStyle(createTitleStyle(workbook));

        if (columnCount > 1) {
            PoiSheetUtil.mergeCells(
                    sheet,
                    0,
                    0,
                    0,
                    columnCount - 1);
        }
        return 1;
    }

    /**
     * 写入表头、列宽和列格式，并返回数据起始行索引。
     */
    protected int writeHeader(Workbook workbook, Sheet sheet, int headerRowIndex,
                              List<ExportColumn> columns) {
        Row headerRow = sheet.createRow(headerRowIndex);
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle dataStyle = createDataStyle(workbook);

        for (int columnIndex = 0; columnIndex < columns.size(); columnIndex++) {
            ExportColumn column = columns.get(columnIndex);
            writeHeaderCell(headerRow, columnIndex, column, headerStyle);
            applyColumnWidth(sheet, columnIndex, column);
            column.setStyle(createColumnStyle(workbook, dataStyle, column));
        }
        return headerRowIndex + 1;
    }

    /**
     * 写入单个表头单元格。
     */
    protected void writeHeaderCell(Row headerRow, int columnIndex,
                                   ExportColumn column, CellStyle headerStyle) {
        Cell cell = headerRow.createCell(columnIndex);
        cell.setCellValue(column.getHeader());
        cell.setCellStyle(headerStyle);
    }

    /**
     * 应用显式列宽；未配置时保留 POI 默认列宽。
     */
    protected void applyColumnWidth(Sheet sheet, int columnIndex,
                                    ExportColumn column) {
        if (column.getWidth() <= 0) {
            return;
        }
        int width = Math.min(column.getWidth() * 256, 255 * 256);
        sheet.setColumnWidth(columnIndex, width);
    }

    /**
     * 逐行写入 DTO 数据。
     *
     * <p>每个字段先执行可选转换器，再按结果类型写入单元格并应用列样式。</p>
     */
    protected void writeData(Workbook workbook, Sheet sheet,
                             ExcelExportSheet<?> exportSheet, int sheetNumber,
                             int dataStartRowIndex, List<ExportColumn> columns)
            throws IllegalAccessException {
        int rowIndex = dataStartRowIndex;
        for (Object data : exportSheet.getData()) {
            Row row = sheet.createRow(rowIndex);
            writeDataRow(row, data, exportSheet, sheetNumber, columns);
            rowIndex++;
        }
    }

    /**
     * 写入一个 DTO 对应的数据行。
     */
    protected void writeDataRow(Row row, Object data,
                                ExcelExportSheet<?> exportSheet,
                                int sheetNumber, List<ExportColumn> columns)
            throws IllegalAccessException {
        for (int columnIndex = 0; columnIndex < columns.size(); columnIndex++) {
            ExportColumn column = columns.get(columnIndex);
            Object value = column.getField().get(data);
            ExcelCellContext context = createCellContext(
                    row,
                    exportSheet,
                    sheetNumber,
                    columnIndex,
                    column);
            value = convertWriteValue(column, value, context);

            Cell cell = row.createCell(columnIndex);
            writeCellValue(cell, value);
            cell.setCellStyle(column.getStyle());
        }
    }

    /**
     * 创建字段转换器使用的单元格上下文。
     */
    protected ExcelCellContext createCellContext(Row row,
                                                 ExcelExportSheet<?> exportSheet,
                                                 int sheetNumber, int columnIndex,
                                                 ExportColumn column) {
        return new ExcelCellContext(
                exportSheet.getSheetName(),
                sheetNumber,
                row.getRowNum() + 1,
                columnIndex + 1,
                column.getField(),
                column.getFormat());
    }

    /**
     * 执行可选字段转换器；未配置时返回原值。
     */
    protected Object convertWriteValue(ExportColumn column, Object value,
                                       ExcelCellContext context) {
        if (column.getConverter() == null) {
            return value;
        }
        return writeConverted(column.getConverter(), value, context);
    }

    /**
     * 创建默认标题样式。
     */
    protected CellStyle createTitleStyle(Workbook workbook) {
        return PoiExcelStyleUtil.createTitleStyle(workbook);
    }

    /**
     * 创建默认表头样式。
     */
    protected CellStyle createHeaderStyle(Workbook workbook) {
        return PoiExcelStyleUtil.createHeaderStyle(workbook);
    }

    /**
     * 创建默认正文样式。
     */
    protected CellStyle createDataStyle(Workbook workbook) {
        return PoiExcelStyleUtil.createDataStyle(workbook);
    }

    /**
     * 基于默认正文样式创建当前列的格式样式。
     */
    protected CellStyle createColumnStyle(Workbook workbook,
                                          CellStyle dataStyle,
                                          ExportColumn column) {
        return PoiExcelStyleUtil.createColumnStyle(
                workbook,
                dataStyle,
                outputFormat(column));
    }

    /**
     * 解析显式列定义或注解列，并按 order 排序。
     */
    protected List<ExportColumn> resolveColumns(ExcelExportSheet<?> exportSheet) {
        List<ExportColumn> columns = new ArrayList<>();
        ExcelModelMetadata metadata = ExcelModelMetadata.of(exportSheet.getModelClass());

        if (!exportSheet.getColumns().isEmpty()) {
            resolveExplicitColumns(exportSheet, metadata, columns);
        } else {
            resolveAnnotationColumns(metadata, columns);
        }

        columns.sort(Comparator.comparingInt(ExportColumn::getOrder));
        if (columns.isEmpty()) {
            throw new ExcelException(
                    ExcelExceptionCategory.CONFIGURATION,
                    "DTO 未配置任何 Excel 列: " + exportSheet.getModelClass().getName());
        }
        return columns;
    }

    /**
     * 将本次 Sheet 的显式列定义转换为导出列。
     */
    protected void resolveExplicitColumns(ExcelExportSheet<?> exportSheet,
                                          ExcelModelMetadata metadata,
                                          List<ExportColumn> columns) {
        for (ExcelColumnDefinition definition : exportSheet.getColumns()) {
            Field field = metadata.requiredField(definition.getFieldName()).getField();
            String header = definition.getHeader();
            if (header.isBlank()) {
                header = field.getName();
            }
            columns.add(new ExportColumn(
                    field,
                    header,
                    definition.getFormat(),
                    definition.getWidth(),
                    definition.getOrder(),
                    definition.getConverter()));
        }
    }

    /**
     * 将 DTO 字段注解转换为导出列。
     */
    protected void resolveAnnotationColumns(ExcelModelMetadata metadata,
                                            List<ExportColumn> columns) {
        for (ExcelModelMetadata.FieldMetadata fieldMetadata : metadata.fields()) {
            ExcelColumn annotation = fieldMetadata.getAnnotation();
            if (annotation == null) {
                continue;
            }

            Field field = fieldMetadata.getField();
            String header = annotation.header();
            if (header.isBlank()) {
                header = field.getName();
            }
            columns.add(new ExportColumn(
                    field,
                    header,
                    annotation.format(),
                    annotation.width(),
                    annotation.order(),
                    fieldMetadata.newConverter()));
        }
    }

    /**
     * 调用字段转换器，将 DTO 值格式化为单元格值。
     */
    @SuppressWarnings("unchecked")
    protected Object writeConverted(ExcelValueConverter<?> converter, Object value,
                                    ExcelCellContext context) {
        ExcelValueConverter<Object> typedConverter =
                (ExcelValueConverter<Object>) converter;
        return typedConverter.write(value, context);
    }

    /**
     * 按 Java 值类型选择 POI 单元格写入方式。
     */
    protected void writeCellValue(Cell cell, Object value) {
        PoiCellUtil.writeValue(cell, value);
    }

    /**
     * 校验文件输出扩展名与实际生成格式一致。
     */
    protected void validateXlsxPath(Path path) {
        Path fileNamePath = path.getFileName();
        if (fileNamePath == null) {
            throw new ExcelException(
                    ExcelExceptionCategory.CONFIGURATION,
                    "导出路径必须包含文件名: " + path);
        }
        String fileName = fileNamePath.toString().toLowerCase(Locale.ROOT);
        if (!fileName.endsWith(".xlsx")) {
            throw new ExcelException(
                    ExcelExceptionCategory.CONFIGURATION,
                    "文件导出仅支持 .xlsx 扩展名: " + path);
        }
    }

    /**
     * 返回当前字段的显式格式或默认日期时间格式。
     */
    protected String outputFormat(ExportColumn column) {
        if (!column.getFormat().isBlank()) {
            return column.getFormat();
        }

        Class<?> type = column.getField().getType();
        if (type == LocalDate.class) {
            return DEFAULT_DATE_FORMAT;
        }
        if (type == LocalDateTime.class || type == Date.class) {
            return DEFAULT_DATE_TIME_FORMAT;
        }
        if (type == LocalTime.class) {
            return DEFAULT_TIME_FORMAT;
        }
        return "";
    }

    /**
     * 保存单个导出列在本次操作中使用的字段、格式和样式。
     *
     * @author Vic.xu
     * @since 2026-12-09
     */
    protected static class ExportColumn {

        /**
         * 导出 DTO 字段。
         */
        private final Field field;

        /**
         * Excel 表头文本。
         */
        private final String header;

        /**
         * 调用方配置的单元格格式。
         */
        private final String format;

        /**
         * Excel 字符宽度。
         */
        private final int width;

        /**
         * 列排序值。
         */
        private final int order;

        /**
         * 可选字段转换器。
         */
        private final ExcelValueConverter<?> converter;

        /**
         * 当前工作簿中此列复用的正文样式。
         */
        private CellStyle style;

        /**
         * 创建一次导出操作使用的列配置。
         */
        protected ExportColumn(Field field, String header, String format,
                               int width, int order,
                               ExcelValueConverter<?> converter) {
            this.field = field;
            this.header = header;
            this.format = format == null ? "" : format;
            this.width = width;
            this.order = order;
            this.converter = converter;
        }

        /**
         * @return DTO 字段
         */
        protected Field getField() {
            return field;
        }

        /**
         * @return 表头文本
         */
        protected String getHeader() {
            return header;
        }

        /**
         * @return 显示格式
         */
        protected String getFormat() {
            return format;
        }

        /**
         * @return 字符列宽
         */
        protected int getWidth() {
            return width;
        }

        /**
         * @return 列排序值
         */
        protected int getOrder() {
            return order;
        }

        /**
         * @return 字段转换器
         */
        protected ExcelValueConverter<?> getConverter() {
            return converter;
        }

        /**
         * @return 正文单元格样式
         */
        protected CellStyle getStyle() {
            return style;
        }

        /**
         * 设置当前工作簿中复用的正文样式。
         */
        protected void setStyle(CellStyle style) {
            this.style = style;
        }
    }
}
