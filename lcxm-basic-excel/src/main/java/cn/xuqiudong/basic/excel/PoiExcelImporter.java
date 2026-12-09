package cn.xuqiudong.basic.excel;

import cn.xuqiudong.basic.excel.annotation.ExcelColumn;
import cn.xuqiudong.basic.excel.convert.ExcelTypeConversion;
import cn.xuqiudong.basic.excel.convert.ExcelValueConverter;
import cn.xuqiudong.basic.excel.enums.ExcelErrorStrategy;
import cn.xuqiudong.basic.excel.enums.ExcelImportStopReason;
import cn.xuqiudong.basic.excel.enums.ExcelReadAction;
import cn.xuqiudong.basic.excel.exception.ExcelException;
import cn.xuqiudong.basic.excel.exception.ExcelExceptionCategory;
import cn.xuqiudong.basic.excel.metadata.ExcelModelMetadata;
import cn.xuqiudong.basic.excel.model.ExcelCellContext;
import cn.xuqiudong.basic.excel.model.ExcelColumnDefinition;
import cn.xuqiudong.basic.excel.model.ExcelImportRequest;
import cn.xuqiudong.basic.excel.model.ExcelImportResult;
import cn.xuqiudong.basic.excel.model.ExcelRowContext;
import cn.xuqiudong.basic.excel.model.ExcelRowError;
import cn.xuqiudong.basic.excel.util.ExcelColumnUtil;
import cn.xuqiudong.basic.excel.util.PoiCellUtil;
import cn.xuqiudong.basic.excel.validation.ExcelValidationError;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import java.io.File;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 基于 Apache POI 的单 Sheet 导入实现。
 *
 * @author Vic.xu
 * @since 2026-11-20
 */
public class PoiExcelImporter {

    /**
     * 从调用方提供的输入流读取一个 Sheet，且不关闭该输入流。
     */
    public <T> ExcelImportResult<T> read(InputStream inputStream, ExcelImportRequest<T> request) {
        Objects.requireNonNull(inputStream, "inputStream 不能为空");
        Objects.requireNonNull(request, "request 不能为空");
        try (Workbook workbook = WorkbookFactory.create(new NonClosingInputStream(inputStream))) {
            return readSheet(workbook, request);
        } catch (ExcelException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ExcelException(ExcelExceptionCategory.READ, "读取 Excel 失败", exception);
        }
    }

    /**
     * 从文件读取一个 Sheet，方法结束时关闭内部打开的输入流。
     */
    public <T> ExcelImportResult<T> read(File file, ExcelImportRequest<T> request) {
        Objects.requireNonNull(file, "file 不能为空");
        try (InputStream inputStream = Files.newInputStream(file.toPath())) {
            return read(inputStream, request);
        } catch (IOException exception) {
            throw new ExcelException(ExcelExceptionCategory.FILE,
                    "无法读取 Excel 文件: " + file, exception);
        }
    }

    /**
     * 从路径读取一个 Sheet，方法结束时关闭内部打开的输入流。
     */
    public <T> ExcelImportResult<T> read(Path path, ExcelImportRequest<T> request) {
        Objects.requireNonNull(path, "path 不能为空");
        try (InputStream inputStream = Files.newInputStream(path)) {
            return read(inputStream, request);
        } catch (IOException exception) {
            throw new ExcelException(ExcelExceptionCategory.FILE,
                    "无法读取 Excel 文件: " + path, exception);
        }
    }

    /**
     * 选择并逐行解析请求指定的 Sheet，记录行错误并按策略决定是否继续。
     */
    protected <T> ExcelImportResult<T> readSheet(Workbook workbook,
                                                 ExcelImportRequest<T> request)
            throws ReflectiveOperationException {
        int sheetIndex = selectSheetIndex(workbook, request);
        Sheet sheet = workbook.getSheetAt(sheetIndex);
        Map<Integer, Binding> bindings = createBindings(sheet, request);
        ExcelModelMetadata modelMetadata = ExcelModelMetadata.of(request.getModelClass());
        FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
        List<T> records = new ArrayList<>();
        List<ExcelRowError> errors = new ArrayList<>();
        ExcelImportStopReason stopReason = ExcelImportStopReason.COMPLETED;
        int dataStartRowIndex = request.getDataStartRowNumber() - 1;

        // 使用工作表物理行号遍历，跳过空行时不重排行号。
        for (int rowIndex = dataStartRowIndex;
             rowIndex <= sheet.getLastRowNum(); rowIndex++) {
            Row row = sheet.getRow(rowIndex);
            int rowNumber = rowIndex + 1;
            Map<Integer, Object> rawValues;
            try {
                rawValues = readRawValues(row, evaluator, request.isTrimText());
            } catch (RuntimeException exception) {
                errors.add(toCellReadError(sheet, row, rowNumber, exception));
                if (request.getErrorStrategy() == ExcelErrorStrategy.FAST_FAIL) {
                    stopReason = ExcelImportStopReason.ERROR;
                    break;
                }
                continue;
            }
            if (rawValues.isEmpty()) {
                continue;
            }
            ExcelRowContext rowContext = new ExcelRowContext(sheet.getSheetName(),
                    sheetIndex + 1, rowNumber, rawValues);
            if (request.getRowReadController() != null
                    && Objects.requireNonNull(request.getRowReadController().onRow(rowContext),
                    "行读取控制器不能返回 null") == ExcelReadAction.STOP_SHEET) {
                stopReason = ExcelImportStopReason.CALLBACK;
                break;
            }

            T record = modelMetadata.newInstance();
            List<ExcelRowError> rowErrors = convertRow(record, row, bindings, evaluator,
                    request, sheetIndex + 1, rowNumber);
            if (rowErrors.isEmpty() && request.getRowValidator() != null) {
                List<ExcelValidationError> validationErrors = Objects.requireNonNull(
                        request.getRowValidator().validate(record, rowContext),
                        "行校验器不能返回 null");
                // 将业务校验字段定位回 Excel 列，便于界面准确提示。
                for (ExcelValidationError validationError : validationErrors) {
                    Binding binding = findBinding(bindings, validationError.getFieldName());
                    int columnNumber = binding == null ? 1 : binding.columnIndex + 1;
                    rowErrors.add(new ExcelRowError(sheet.getSheetName(), rowNumber,
                            columnNumber, validationError.getMessage()));
                }
            }
            if (rowErrors.isEmpty()) {
                records.add(record);
            } else {
                errors.addAll(rowErrors);
                if (request.getErrorStrategy() == ExcelErrorStrategy.FAST_FAIL) {
                    stopReason = ExcelImportStopReason.ERROR;
                    break;
                }
            }
        }
        return new ExcelImportResult<>(records, errors, stopReason);
    }

    /**
     * 将原始行读取失败定位为该行最先发生异常的单元格。
     *
     * @param sheet     当前工作表
     * @param row       出错行
     * @param rowNumber 从 1 开始的原始行号
     * @param exception 单元格读取异常
     * @return 可定位的行级错误
     */
    private ExcelRowError toCellReadError(Sheet sheet, Row row, int rowNumber,
                                          RuntimeException exception) {
        int columnNumber = 1;
        if (row != null && row.getFirstCellNum() >= 0) {
            columnNumber = row.getFirstCellNum() + 1;
        }
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            message = "单元格读取失败";
        }
        return new ExcelRowError(sheet.getSheetName(), rowNumber, columnNumber, message);
    }

    /**
     * 按名称或从 1 开始的序号选择 Sheet，未指定时使用第一个。
     */
    protected int selectSheetIndex(Workbook workbook, ExcelImportRequest<?> request) {
        if (!request.getSheetName().isEmpty()) {
            int index = workbook.getSheetIndex(request.getSheetName());
            if (index < 0) {
                throw new ExcelException(ExcelExceptionCategory.STRUCTURE,
                        "未找到 Sheet: " + request.getSheetName());
            }
            return index;
        }
        int index = request.getSheetNumber() == null ? 0 : request.getSheetNumber() - 1;
        if (index >= workbook.getNumberOfSheets()) {
            throw new ExcelException(ExcelExceptionCategory.STRUCTURE,
                    "Sheet 序号超出范围: " + (index + 1));
        }
        return index;
    }

    /**
     * 根据表头、请求列配置和 DTO 元数据，建立 Excel 列到 DTO 字段的映射。
     *
     * <p>处理流程：</p>
     * <ol>
     *     <li>读取请求指定的表头行，得到零基列索引与表头名称的对应关系。</li>
     *     <li>从缓存取得 DTO 字段和注解元数据。</li>
     *     <li>请求存在显式列定义时，只使用显式定义；否则使用 DTO 字段注解。</li>
     *     <li>通过固定列标或表头名称确定实际列索引，并检查重复映射。</li>
     *     <li>在读取数据前检查必需列，区分模板结构错误和数据行错误。</li>
     * </ol>
     *
     * <p>返回 Map 的键是 POI 使用的零基列索引，值是该列本次导入使用的字段、
     * 格式、必需标记和转换器快照。</p>
     *
     * @param sheet   当前待导入的工作表
     * @param request 本次导入请求，包含 DTO 类型、表头行和可选显式列定义
     * @return 按实际 Excel 列索引组织的字段绑定，迭代顺序与配置解析顺序一致
     * @throws ExcelException 表头不存在、字段不存在、列映射冲突、缺少必需列或
     *                        DTO 未配置任何可导入列时抛出
     */
    private Map<Integer, Binding> createBindings(Sheet sheet, ExcelImportRequest<?> request) {
        // 第一步：读取实际表头。请求行号从 1 开始，POI 行索引从 0 开始。
        Map<Integer, String> headers = readHeaders(sheet.getRow(request.getHeaderRowNumber() - 1));

        // 第二步：复用 DTO 类级元数据，避免每次导入重新扫描字段和注解。
        ExcelModelMetadata modelMetadata = ExcelModelMetadata.of(request.getModelClass());

        // LinkedHashMap 保留绑定解析顺序，后续逐字段转换和错误输出顺序更容易理解。
        Map<Integer, Binding> bindings = new LinkedHashMap<>();
        if (!request.getColumns().isEmpty()) {
            /*
             * 第三步（显式配置）：显式列定义代表本次导入的完整字段集合，优先级
             * 高于 DTO 注解，两者不合并，避免同一字段出现两套相互冲突的配置。
             */
            for (ExcelColumnDefinition definition : request.getColumns()) {
                // 显式配置通过字段名引用 DTO；不存在的字段属于调用方配置错误。
                Field field = modelMetadata.requiredField(definition.getFieldName()).getField();

                // col 优先于 header；两者均未配置时使用 DTO 字段名匹配表头。
                int columnIndex = locateColumn(definition.getCol(), definition.getHeader(),
                        headers, field.getName());

                // 注册本次请求的绑定，同时检查是否已有其他字段占用同一 Excel 列。
                addBinding(bindings, columnIndex, new Binding(field, definition.getHeader(),
                        definition.getFormat(), definition.isRequired(), definition.getConverter()));
            }
        } else {
            /*
             * 第三步（注解配置）：没有显式列定义时，才读取 DTO 上的 ExcelColumn。
             * 元数据也缓存了无注解字段，以支持其他请求通过显式定义引用它们。
             */
            for (ExcelModelMetadata.FieldMetadata fieldMetadata : modelMetadata.fields()) {
                Field field = fieldMetadata.getField();
                ExcelColumn annotation = fieldMetadata.getAnnotation();
                if (annotation == null) {
                    // 无注解字段不参与当前注解映射，但仍保留在全局 DTO 元数据中。
                    continue;
                }

                // 注解同样遵循 col、header、字段名的定位优先级。
                int columnIndex = locateColumn(annotation.col(), annotation.header(),
                        headers, field.getName());

                // 转换器按本次操作创建，不把可能有状态的实例放入全局缓存。
                addBinding(bindings, columnIndex, new Binding(field, annotation.header(),
                        annotation.format(), annotation.required(), fieldMetadata.newConverter()));
            }
        }

        // 没有任何绑定时无法将数据行转换为 DTO，应在遍历数据前报告配置错误。
        if (bindings.isEmpty()) {
            throw new ExcelException(ExcelExceptionCategory.CONFIGURATION,
                    "DTO 未配置任何 Excel 列");
        }

        /*
         * 第四步：在读取数据行前完成必需列检查。缺列属于 Excel 模板结构错误，
         * 不应等到逐行转换时再表现为普通的单元格数据错误。
         */
        for (Binding binding : bindings.values()) {
            if (binding.required && !headers.containsKey(binding.columnIndex)) {
                throw new ExcelException(ExcelExceptionCategory.STRUCTURE,
                        "缺少必需列: " + binding.header);
            }
        }

        // 返回的绑定只服务于当前请求，其中的实际列索引不会进入全局元数据缓存。
        return bindings;
    }

    /**
     * 读取表头并去除单元格首尾空白。
     */
    protected Map<Integer, String> readHeaders(Row row) {
        Map<Integer, String> headers = new HashMap<>();
        if (row == null) {
            throw new ExcelException(ExcelExceptionCategory.STRUCTURE, "表头行不存在");
        }
        // 空表头不参与匹配，但保留原始列索引。
        for (Cell cell : row) {
            /*
             * 表头只用于名称匹配，这里沿用 POI 的文本表示以兼容非 STRING 类型表头，
             * 不调用 getStringCellValue 强制限制单元格类型。该文本是 POI 对单元格值
             * 的通用转换结果，不承诺与 Excel 界面应用格式后的显示内容完全一致。
             */
            String value = cell.toString().trim();
            if (!value.isEmpty()) {
                headers.put(cell.getColumnIndex(), value);
            }
        }
        return headers;
    }

    /**
     * 以固定列标优先，否则按表头精确匹配并拒绝重名表头。
     */
    private int locateColumn(String col, String header, Map<Integer, String> headers,
                             String fallbackHeader) {
        if (col != null && !col.isBlank()) {
            return ExcelColumnUtil.toColumnIndex(col);
        }
        String expected = header == null || header.isBlank() ? fallbackHeader : header.trim();
        int matchedColumn = -1;
        // 必须唯一匹配，防止重复标题让字段绑定结果依赖遍历顺序。
        for (Map.Entry<Integer, String> entry : headers.entrySet()) {
            if (expected.equals(entry.getValue())) {
                if (matchedColumn >= 0) {
                    throw new ExcelException(ExcelExceptionCategory.STRUCTURE,
                            "表头名称不唯一: " + expected);
                }
                matchedColumn = entry.getKey();
            }
        }
        return matchedColumn;
    }

    /**
     * 注册列映射并检测多个字段指向同一列的配置错误。
     */
    private void addBinding(Map<Integer, Binding> bindings, int columnIndex, Binding binding) {
        if (columnIndex < 0 && binding.required) {
            throw new ExcelException(ExcelExceptionCategory.STRUCTURE,
                    "缺少必需列: " + binding.header);
        }
        if (columnIndex >= 0 && bindings.putIfAbsent(columnIndex, binding) != null) {
            throw new ExcelException(ExcelExceptionCategory.CONFIGURATION,
                    "多个 DTO 字段映射到同一 Excel 列: " + (columnIndex + 1));
        }
        binding.columnIndex = columnIndex;
    }

    /**
     * 读取一行原始值，用于空行判定和 DTO 转换前的业务回调。
     */
    protected Map<Integer, Object> readRawValues(Row row,
                                                 FormulaEvaluator evaluator,
                                                 boolean trimText) {
        Map<Integer, Object> values = new LinkedHashMap<>();
        if (row == null) {
            return values;
        }
        // 只收集有值单元格，映射键使用从 1 开始的列号。
        for (Cell cell : row) {
            Object value = rawValue(cell, evaluator);
            if (value instanceof String text && trimText) {
                value = text.trim();
            }
            if (value != null && !(value instanceof String text && text.isEmpty())) {
                values.put(cell.getColumnIndex() + 1, value);
            }
        }
        return values;
    }

    /**
     * 提取单元格结果值；公式单元格先计算，再按结果类型读取。
     */
    protected Object rawValue(Cell cell, FormulaEvaluator evaluator) {
        return PoiCellUtil.readValue(cell, evaluator);
    }

    /**
     * 转换当前行的全部已映射字段，并收集每个失败字段的定位信息。
     */
    private <T> List<ExcelRowError> convertRow(T record, Row row, Map<Integer, Binding> bindings,
                                               FormulaEvaluator evaluator,
                                               ExcelImportRequest<T> request, int sheetNumber,
                                               int rowNumber) {
        List<ExcelRowError> errors = new ArrayList<>();
        // 当前行逐字段转换；捕获单字段异常后继续检查本行其余字段。
        for (Binding binding : bindings.values()) {
            if (binding.columnIndex < 0) {
                continue;
            }
            int columnNumber = binding.columnIndex + 1;
            Cell cell = row.getCell(binding.columnIndex);
            try {
                Object raw = cell == null ? null : rawValue(cell, evaluator);
                if (raw instanceof String text && request.isTrimText()) {
                    raw = text.trim();
                }
                Object value = convertReadValue(binding, raw, row, sheetNumber,
                        rowNumber, columnNumber);
                value = ExcelTypeConversion.convert(value, binding.field.getType(), binding.format);
                binding.field.set(record, value);
            } catch (Exception exception) {
                String message = exception.getMessage() == null ? "字段值转换失败" : exception.getMessage();
                errors.add(new ExcelRowError(row.getSheet().getSheetName(), rowNumber,
                        columnNumber, binding.field.getName() + ": " + message));
            }
        }
        return errors;
    }

    /**
     * 执行字段转换器；未配置转换器时保留 Excel 原始值。
     *
     * @param binding      当前字段映射
     * @param raw          Excel 原始值
     * @param row          当前数据行
     * @param sheetNumber  从 1 开始的 Sheet 序号
     * @param rowNumber    从 1 开始的行号
     * @param columnNumber 从 1 开始的列号
     * @return 转换器输出值或原始值
     */
    private Object convertReadValue(Binding binding, Object raw, Row row,
                                    int sheetNumber, int rowNumber, int columnNumber) {
        if (binding.converter == null) {
            return raw;
        }
        ExcelCellContext context = createCellContext(
                row,
                sheetNumber,
                rowNumber,
                columnNumber,
                binding.field,
                binding.format);
        return readConverted(binding.converter, raw, context);
    }

    /**
     * 创建字段转换器使用的单元格上下文。
     */
    protected ExcelCellContext createCellContext(Row row, int sheetNumber,
                                                 int rowNumber, int columnNumber,
                                                 Field field, String format) {
        return new ExcelCellContext(
                row.getSheet().getSheetName(),
                sheetNumber,
                rowNumber,
                columnNumber,
                field,
                format);
    }

    /**
     * 调用字段转换器，将 Excel 原始值转换为字段值。
     */
    @SuppressWarnings("unchecked")
    protected Object readConverted(ExcelValueConverter<?> converter, Object raw,
                                   ExcelCellContext context) {
        ExcelValueConverter<Object> typedConverter =
                (ExcelValueConverter<Object>) converter;
        return typedConverter.read(raw, context);
    }

    /**
     * 根据校验错误中的字段名查找对应列映射。
     */
    private Binding findBinding(Map<Integer, Binding> bindings, String fieldName) {
        return bindings.values().stream()
                .filter(binding -> binding.field.getName().equals(fieldName)).findFirst().orElse(null);
    }

    /**
     * 保存单个字段本次导入所需的映射与转换配置。
     */
    private static final class Binding {
        /**
         * 被赋值的 DTO 字段。
         */
        private final Field field;
        /**
         * 用于错误提示的表头名称。
         */
        private final String header;
        /**
         * 日期文本转换格式。
         */
        private final String format;
        /**
         * 表头结构是否必须包含此列。
         */
        private final boolean required;
        /**
         * 可选的字段级转换器。
         */
        private final ExcelValueConverter<?> converter;
        /**
         * 本字段对应的零基 Excel 列索引。
         */
        private int columnIndex;

        /**
         * 创建字段映射快照。
         */
        private Binding(Field field, String header, String format, boolean required,
                        ExcelValueConverter<?> converter) {
            this.field = field;
            this.header = header;
            this.format = format;
            this.required = required;
            this.converter = converter;
        }
    }

    /**
     * 包装外部输入流，避免关闭 Workbook 时连带关闭调用方的流。
     */
    private static final class NonClosingInputStream extends FilterInputStream {
        /**
         * 创建不接管资源所有权的输入流包装器。
         */
        private NonClosingInputStream(InputStream inputStream) {
            super(inputStream);
        }

        @Override
        /** 保留原始输入流的关闭责任给调用方。 */
        public void close() {
            // The caller owns the original stream.
        }
    }
}
