package cn.xuqiudong.basic.excel.manual.model;

import cn.xuqiudong.basic.excel.annotation.ExcelColumn;
import cn.xuqiudong.basic.excel.manual.converter.EnabledStatusConverter;
import lombok.Getter;

/**
 * 自定义字段转换器手动测试模型。
 *
 * @author Vic.xu
 * @since 2026-12-08
 */
@Getter
public class ConverterExcelRow {

    /**
     * 业务名称。
     */
    @ExcelColumn(header = "名称", required = true, order = 1)
    private String name;

    /**
     * DTO 使用数字状态，Excel 使用中文状态。
     */
    @ExcelColumn(header = "状态", order = 2, converter = EnabledStatusConverter.class)
    private Integer status;

    /**
     * 反射导入使用的无参构造器。
     */
    public ConverterExcelRow() {
    }

    /**
     * 创建 converter 导出测试数据。
     *
     * @param name   业务名称
     * @param status 数字状态，1 表示启用，0 表示停用
     */
    public ConverterExcelRow(String name, Integer status) {
        this.name = name;
        this.status = status;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "ConverterExcelRow{name='" + name + "', status=" + status + '}';
    }
}
