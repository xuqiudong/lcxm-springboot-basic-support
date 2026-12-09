package cn.xuqiudong.basic.excel.manual.model;

import cn.xuqiudong.basic.excel.annotation.ExcelColumn;
import lombok.Getter;

/**
 * 普通导入导出手动测试模型。
 *
 * @author Vic.xu
 * @since 2026-12-08
 */
@Getter
public class BasicExcelRow {

    /**
     * 姓名。
     */
    @ExcelColumn(header = "姓名", required = true, order = 1, width = 16)
    private String name;

    /**
     * 年龄。
     */
    @ExcelColumn(header = "年龄", order = 2, width = 10)
    private Integer age;

    /**
     * 反射导入使用的无参构造器。
     */
    public BasicExcelRow() {
    }

    /**
     * 创建普通导出数据。
     *
     * @param name 姓名
     * @param age  年龄
     */
    public BasicExcelRow(String name, Integer age) {
        this.name = name;
        this.age = age;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "BasicExcelRow{name='" + name + "', age=" + age + '}';
    }
}
