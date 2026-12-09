package cn.xuqiudong.basic.excel.manual.model;

import cn.xuqiudong.basic.excel.annotation.ExcelColumn;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 基础数据类型转换手动测试模型。
 *
 * @author Vic.xu
 * @since 2026-12-08
 */
@Getter
public class TypeConversionExcelRow {

    /**
     * 名称字符串。
     */
    @ExcelColumn(header = "名称", required = true, order = 1)
    private String name;

    /**
     * 整数数量。
     */
    @ExcelColumn(header = "数量", order = 2)
    private Integer quantity;

    /**
     * 高精度金额。
     */
    @ExcelColumn(header = "金额", order = 3, format = "0.00")
    private BigDecimal amount;

    /**
     * 布尔启用标记。
     */
    @ExcelColumn(header = "启用", order = 4)
    private Boolean enabled;

    /**
     * 文本日期转换字段。
     */
    @ExcelColumn(header = "业务日期", order = 5, format = "yyyy-MM-dd")
    private LocalDate businessDate;

    /**
     * 枚举等级。
     */
    @ExcelColumn(header = "等级", order = 6)
    private Level level;

    /**
     * 反射导入使用的无参构造器。
     */
    public TypeConversionExcelRow() {
    }

    /**
     * 创建基础类型导出测试数据。
     *
     * @param name         名称
     * @param quantity     数量
     * @param amount       金额
     * @param enabled      是否启用
     * @param businessDate 业务日期
     * @param level        业务等级
     */
    public TypeConversionExcelRow(String name, Integer quantity, BigDecimal amount,
                                  Boolean enabled, LocalDate businessDate, Level level) {
        this.name = name;
        this.quantity = quantity;
        this.amount = amount;
        this.enabled = enabled;
        this.businessDate = businessDate;
        this.level = level;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "TypeConversionExcelRow{name='" + name + "', quantity=" + quantity
                + ", amount=" + amount + ", enabled=" + enabled
                + ", businessDate=" + businessDate + ", level=" + level + '}';
    }

    /**
     * 手动测试使用的业务等级。
     */
    public enum Level {
        /**
         * 普通等级。
         */
        NORMAL,
        /**
         * 重要等级。
         */
        IMPORTANT
    }
}
