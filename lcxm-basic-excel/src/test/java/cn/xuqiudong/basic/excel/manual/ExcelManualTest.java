package cn.xuqiudong.basic.excel.manual;

import cn.xuqiudong.basic.excel.ExcelUtil;
import cn.xuqiudong.basic.excel.manual.model.BasicExcelRow;
import cn.xuqiudong.basic.excel.manual.model.ConverterExcelRow;
import cn.xuqiudong.basic.excel.manual.model.TypeConversionExcelRow;
import cn.xuqiudong.basic.excel.manual.model.TypeConversionExcelRow.Level;
import cn.xuqiudong.basic.excel.model.ExcelImportResult;
import cn.xuqiudong.basic.excel.model.ExcelRowError;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Excel 人工验证入口，按三个场景分别提供独立的导入和导出测试。
 *
 * <p>测试入口及执行结果：</p>
 * <pre>{@code
 * 普通数据：testBasicImport / testBasicExport
 * 类型转换：testDataTypeImport / testDataTypeExport
 * 转换器：  testConverterImport / testConverterExport
 *
 * 导入文件：manual-test-files/input
 * 导出文件：manual-test-files/output
 * }</pre>
 *
 * <p>每个测试方法可以在 IDE 中单独运行。实际文件不在 {@code target} 下，
 * 执行 {@code mvn clean} 不会删除。</p>
 *
 * @author Vic.xu
 * @since 2026-12-08
 */
@Tag("manual")
@TestMethodOrder(OrderAnnotation.class)
class ExcelManualTest {

    /**
     * 手动测试实际导入文件目录。
     */
    private static final Path INPUT_DIRECTORY =
            Path.of("manual-test-files", "input").toAbsolutePath().normalize();

    /**
     * 手动测试实际导出结果目录。
     */
    private static final Path OUTPUT_DIRECTORY =
            Path.of("manual-test-files", "output").toAbsolutePath().normalize();

    /**
     * 输出文件内容、导入记录及错误明细。
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(ExcelManualTest.class);

    /**
     * 普通数据导入测试。
     *
     * <p>目的：验证中文表头下的字符串、整数能够从实际 xlsx 文件转换为 DTO。</p>
     * <p>前置文件由测试创建，内容如下：</p>
     * <pre>{@code
     * 文件：manual-test-files/input/01-basic-import.xlsx
     * Sheet：人员
     * 姓名 | 年龄
     * 张三 | 28
     * 李四 | 32
     * }</pre>
     * <p>运行后重点查看控制台中的 DTO 记录及错误明细。</p>
     *
     * @throws IOException 创建或读取实际文件失败时抛出
     */
    @Test
    @Order(1)
    void testBasicImport() throws IOException {
        Path input = inputPath("01-basic-import.xlsx");
        createBasicInput(input);

        ExcelImportResult<BasicExcelRow> result = ExcelUtil.read(input, BasicExcelRow.class);

        printImportResult("普通数据导入", input, result);
        assertFalse(result.hasErrors(), "普通数据导入不应出现错误");
    }

    /**
     * 普通数据导出测试。
     *
     * <p>目的：验证可选标题以及 DTO 中的字符串、整数能够写入实际 xlsx 文件。</p>
     * <p>前置 DTO 数据如下：</p>
     * <pre>{@code
     * new BasicExcelRow("王五", 26)
     * new BasicExcelRow("赵六", 35)
     * }</pre>
     * <p>运行后打开 {@code manual-test-files/output/01-basic-export.xlsx}，
     * 检查合并标题“人员信息”、Sheet、表头、数据和列宽；控制台同时打印
     * 文件实际内容。</p>
     *
     * @throws IOException 写入或回读实际文件失败时抛出
     */
    @Test
    @Order(2)
    void testBasicExport() throws IOException {
        Path output = outputPath("01-basic-export.xlsx");
        List<BasicExcelRow> data = List.of(
                new BasicExcelRow("王五", 26),
                new BasicExcelRow("赵六", 35));

        ExcelUtil.write(
                output,
                "人员信息",
                "人员",
                BasicExcelRow.class,
                data);

        printExportFile("普通数据导出", output);
    }

    /**
     * 基础数据类型导入测试。
     *
     * <p>目的：验证文本或数值单元格能够转换为 Integer、BigDecimal、Boolean、
     * LocalDate 和枚举。</p>
     * <p>前置文件由测试创建，核心数据如下：</p>
     * <pre>{@code
     * 名称     | 数量 | 金额    | 启用 | 业务日期   | 等级
     * 测试数据 | 12   | 1234.56 | true | 2026-12-08 | IMPORTANT
     * }</pre>
     * <p>运行后查看控制台 DTO 中各字段的 Java 值和类型转换错误。</p>
     *
     * @throws IOException 创建或读取实际文件失败时抛出
     */
    @Test
    @Order(3)
    void testDataTypeImport() throws IOException {
        Path input = inputPath("02-type-conversion-import.xlsx");
        createTypeConversionInput(input);

        ExcelImportResult<TypeConversionExcelRow> result =
                ExcelUtil.read(input, TypeConversionExcelRow.class);

        printImportResult("基础数据类型导入", input, result);
        assertFalse(result.hasErrors(), "基础数据类型导入不应出现错误");
    }

    /**
     * 基础数据类型导出测试。
     *
     * <p>目的：验证 BigDecimal、Boolean、LocalDate 和枚举写入后的实际显示结果，
     * 同时检查金额和日期的格式。</p>
     * <p>前置 DTO 数据如下：</p>
     * <pre>{@code
     * name = "导出数据"
     * quantity = 20
     * amount = 9876.50
     * enabled = true
     * businessDate = 2026-12-08
     * level = IMPORTANT
     * }</pre>
     * <p>运行后打开 {@code manual-test-files/output/02-type-conversion-export.xlsx}，
     * 并结合控制台打印检查实际单元格内容。</p>
     *
     * @throws IOException 写入或回读实际文件失败时抛出
     */
    @Test
    @Order(4)
    void testDataTypeExport() throws IOException {
        Path output = outputPath("02-type-conversion-export.xlsx");
        TypeConversionExcelRow row = new TypeConversionExcelRow(
                "导出数据", 20, new BigDecimal("9876.50"), true,
                LocalDate.of(2026, 12, 8), Level.IMPORTANT);

        ExcelUtil.write(output, "类型转换", TypeConversionExcelRow.class, List.of(row));

        printExportFile("基础数据类型导出", output);
    }

    /**
     * 自定义 converter 导入测试。
     *
     * <p>目的：验证 {@code EnabledStatusConverter} 将 Excel 中文状态转换为
     * DTO 数字状态。</p>
     * <p>前置文件由测试创建，转换规则如下：</p>
     * <pre>{@code
     * Excel "启用" -> DTO 1
     * Excel "停用" -> DTO 0
     * }</pre>
     * <p>运行后查看控制台记录中的 status 是否分别为 1 和 0。</p>
     *
     * @throws IOException 创建或读取实际文件失败时抛出
     */
    @Test
    @Order(5)
    void testConverterImport() throws IOException {
        Path input = inputPath("03-converter-import.xlsx");
        createConverterInput(input);

        ExcelImportResult<ConverterExcelRow> result =
                ExcelUtil.read(input, ConverterExcelRow.class);

        printImportResult("自定义 converter 导入", input, result);
        assertFalse(result.hasErrors(), "自定义 converter 导入不应出现错误");
    }

    /**
     * 自定义 converter 导出测试。
     *
     * <p>目的：验证 {@code EnabledStatusConverter} 将 DTO 数字状态转换为
     * Excel 中文状态。</p>
     * <p>前置 DTO 数据及转换规则如下：</p>
     * <pre>{@code
     * DTO 1 -> Excel "启用"
     * DTO 0 -> Excel "停用"
     * }</pre>
     * <p>运行后打开 {@code manual-test-files/output/03-converter-export.xlsx}，
     * 检查状态列是否显示“启用”和“停用”。</p>
     *
     * @throws IOException 写入或回读实际文件失败时抛出
     */
    @Test
    @Order(6)
    void testConverterExport() throws IOException {
        Path output = outputPath("03-converter-export.xlsx");
        List<ConverterExcelRow> data = List.of(
                new ConverterExcelRow("数据一", 1),
                new ConverterExcelRow("数据二", 0));

        ExcelUtil.write(output, "转换器", ConverterExcelRow.class, data);

        printExportFile("自定义 converter 导出", output);
    }

    /**
     * 创建普通导入测试的前置文件。
     */
    private void createBasicInput(Path path) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("人员");
            createHeader(sheet, "姓名", "年龄");
            Row first = sheet.createRow(1);
            first.createCell(0).setCellValue("张三");
            first.createCell(1).setCellValue(28);
            Row second = sheet.createRow(2);
            second.createCell(0).setCellValue("李四");
            second.createCell(1).setCellValue(32);
            write(workbook, path);
        }
    }

    /**
     * 创建基础数据类型导入测试的前置文件。
     */
    private void createTypeConversionInput(Path path) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("类型转换");
            createHeader(sheet, "名称", "数量", "金额", "启用", "业务日期", "等级");
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue("测试数据");
            row.createCell(1).setCellValue(12);
            row.createCell(2).setCellValue("1234.56");
            row.createCell(3).setCellValue("true");
            row.createCell(4).setCellValue("2026-12-08");
            row.createCell(5).setCellValue("IMPORTANT");
            write(workbook, path);
        }
    }

    /**
     * 创建自定义 converter 导入测试的前置文件。
     */
    private void createConverterInput(Path path) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("转换器");
            createHeader(sheet, "名称", "状态");
            Row first = sheet.createRow(1);
            first.createCell(0).setCellValue("数据一");
            first.createCell(1).setCellValue("启用");
            Row second = sheet.createRow(2);
            second.createCell(0).setCellValue("数据二");
            second.createCell(1).setCellValue("停用");
            write(workbook, path);
        }
    }

    /**
     * 创建实际导入文件的首行表头。
     */
    private void createHeader(Sheet sheet, String... headers) {
        Row header = sheet.createRow(0);
        // 按参数顺序创建列，确保测试文件与 DTO 注解中的表头一一对应。
        for (int columnIndex = 0; columnIndex < headers.length; columnIndex++) {
            header.createCell(columnIndex).setCellValue(headers[columnIndex]);
        }
    }

    /**
     * 将测试准备的 POI 工作簿写入实际文件。
     */
    private void write(Workbook workbook, Path path) throws IOException {
        try (OutputStream outputStream = Files.newOutputStream(path)) {
            workbook.write(outputStream);
        }
    }

    /**
     * 准备实际导入文件路径。
     */
    private Path inputPath(String fileName) throws IOException {
        Files.createDirectories(INPUT_DIRECTORY);
        return INPUT_DIRECTORY.resolve(fileName);
    }

    /**
     * 准备实际导出结果路径。
     */
    private Path outputPath(String fileName) throws IOException {
        Files.createDirectories(OUTPUT_DIRECTORY);
        return OUTPUT_DIRECTORY.resolve(fileName);
    }

    /**
     * 打印实际导入文件、成功 DTO 和错误定位信息。
     */
    private void printImportResult(String scene, Path input, ExcelImportResult<?> result) {
        LOGGER.info("========== {} =========", scene);
        LOGGER.info("导入文件：{}", input);
        LOGGER.info("停止原因：{}，成功记录数：{}，错误数：{}",
                result.getStopReason(), result.getRecords().size(), result.getErrors().size());
        for (int index = 0; index < result.getRecords().size(); index++) {
            LOGGER.info("成功记录[{}]：{}", index + 1, result.getRecords().get(index));
        }
        for (ExcelRowError error : result.getErrors()) {
            LOGGER.info("导入错误：sheet={}，row={}，column={}，message={}",
                    error.getSheetName(), error.getRowNumber(),
                    error.getColumnNumber(), error.getMessage());
        }
    }

    /**
     * 使用 POI 回读并打印实际导出文件中的 Sheet、表头和每行数据。
     */
    private void printExportFile(String scene, Path output) throws IOException {
        DataFormatter formatter = new DataFormatter();
        LOGGER.info("========== {} =========", scene);
        LOGGER.info("导出文件：{}，文件大小：{} bytes", output, Files.size(output));
        try (Workbook workbook = WorkbookFactory.create(output.toFile())) {
            LOGGER.info("Sheet 数量：{}", workbook.getNumberOfSheets());
            // 逐个打印实际工作簿内容，人工检查时无需再根据对象反推单元格值。
            for (int sheetIndex = 0; sheetIndex < workbook.getNumberOfSheets(); sheetIndex++) {
                Sheet sheet = workbook.getSheetAt(sheetIndex);
                LOGGER.info("Sheet[{}]：name={}，lastRow={}",
                        sheetIndex + 1, sheet.getSheetName(), sheet.getLastRowNum() + 1);
                for (Row row : sheet) {
                    List<String> values = new ArrayList<>();
                    for (int columnIndex = 0; columnIndex < row.getLastCellNum(); columnIndex++) {
                        values.add(formatter.formatCellValue(row.getCell(columnIndex)));
                    }
                    LOGGER.info("Excel row[{}]：{}", row.getRowNum() + 1, values);
                }
            }
        }
    }
}
