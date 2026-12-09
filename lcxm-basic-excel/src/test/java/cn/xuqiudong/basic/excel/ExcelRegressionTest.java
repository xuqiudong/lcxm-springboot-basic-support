package cn.xuqiudong.basic.excel;

import cn.xuqiudong.basic.excel.convert.ExcelTypeConversion;
import cn.xuqiudong.basic.excel.convert.ExcelValueConverter;
import cn.xuqiudong.basic.excel.exception.ExcelException;
import cn.xuqiudong.basic.excel.manual.model.BasicExcelRow;
import cn.xuqiudong.basic.excel.model.ExcelCellContext;
import cn.xuqiudong.basic.excel.model.ExcelColumnDefinition;
import cn.xuqiudong.basic.excel.model.ExcelExportSheet;
import cn.xuqiudong.basic.excel.model.ExcelImportRequest;
import cn.xuqiudong.basic.excel.util.ExcelColumnUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 集中保存框架内部边界回归测试，不作为人工查看 Excel 结果的入口。
 *
 * @author Vic.xu
 * @since 2026-12-08
 */
class ExcelRegressionTest {

    /**
     * 验证默认导入配置和基础类型严格转换。
     */
    @Test
    void shouldKeepCoreDefaultsAndStrictConversion() {
        ExcelImportRequest<BasicExcelRow> request =
                ExcelImportRequest.builder(BasicExcelRow.class).build();

        assertEquals(1, request.getHeaderRowNumber());
        assertEquals(LocalDate.of(2026, 12, 8),
                ExcelTypeConversion.convert("2026-12-08", LocalDate.class, "yyyy-MM-dd"));
        assertThrows(ArithmeticException.class,
                () -> ExcelTypeConversion.convert("1.5", Integer.class, ""));
        assertThrows(IllegalArgumentException.class,
                () -> ExcelImportRequest.builder(BasicExcelRow.class)
                        .headerRowNumber(3)
                        .dataStartRowNumber(3)
                        .build());
        assertEquals(16, ExcelColumnUtil.toColumnIndex("Q"));
        assertEquals("XFD", ExcelColumnUtil.toColumnName(16_383));
        assertThrows(ExcelException.class,
                () -> ExcelColumnUtil.toColumnIndex("ZZZZZZZZZZZZZZZZ"));
    }

    /**
     * 验证损坏文件和重复表头不会被静默接受。
     */
    @Test
    void shouldRejectInvalidWorkbookAndDuplicateHeader() throws IOException {
        assertThrows(ExcelException.class, () -> ExcelUtil.read(
                new ByteArrayInputStream(new byte[]{1, 2, 3}), BasicExcelRow.class));

        byte[] duplicateHeader = duplicateHeaderWorkbook();
        assertThrows(ExcelException.class, () -> ExcelUtil.read(
                new ByteArrayInputStream(duplicateHeader), BasicExcelRow.class));
    }

    /**
     * 验证调用方输出流不被关闭，并保留多 Sheet 的真实序号。
     */
    @Test
    void shouldKeepStreamOwnershipAndActualSheetNumber() {
        TrackingOutputStream output = new TrackingOutputStream();
        List<Integer> sheetNumbers = new ArrayList<>();
        ExcelValueConverter<String> converter = recordingConverter(sheetNumbers);
        ExcelColumnDefinition nameColumn = ExcelColumnDefinition.builder("name")
                .header("姓名")
                .converter(converter)
                .build();
        List<ExcelExportSheet<?>> sheets = List.of(
                new ExcelExportSheet<>("一", BasicExcelRow.class,
                        List.of(new BasicExcelRow("张三", 28)), List.of(nameColumn)),
                new ExcelExportSheet<>("二", BasicExcelRow.class,
                        List.of(new BasicExcelRow("李四", 32)), List.of(nameColumn)));

        ExcelUtil.write(output, sheets);

        assertFalse(output.closed);
        assertEquals(List.of(1, 2), sheetNumbers);
    }

    /**
     * 创建记录 Sheet 序号的本次测试转换器。
     */
    private ExcelValueConverter<String> recordingConverter(List<Integer> sheetNumbers) {
        return new ExcelValueConverter<>() {
            @Override
            public String read(Object value, ExcelCellContext context) {
                return value == null ? null : value.toString();
            }

            @Override
            public Object write(String value, ExcelCellContext context) {
                assertEquals("name", context.getField().getName());
                sheetNumbers.add(context.getSheetNumber());
                return value;
            }
        };
    }

    /**
     * 创建重复表头工作簿。
     */
    private byte[] duplicateHeaderWorkbook() throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("人员");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("姓名");
            header.createCell(1).setCellValue("姓名");
            workbook.write(output);
            return output.toByteArray();
        }
    }

    /**
     * 记录 ExcelUtil 是否错误关闭调用方输出流。
     */
    private static final class TrackingOutputStream extends ByteArrayOutputStream {
        /**
         * 输出流关闭标记。
         */
        private boolean closed;

        /**
         * {@inheritDoc}
         */
        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }
}
