package cn.xuqiudong.basic.excel.manual.converter;

import cn.xuqiudong.basic.excel.convert.ExcelValueConverter;
import cn.xuqiudong.basic.excel.model.ExcelCellContext;

/**
 * 在 Excel 中文状态与 DTO 数字状态之间转换。
 *
 * @author Vic.xu
 * @since 2026-12-08
 */
public class EnabledStatusConverter implements ExcelValueConverter<Integer> {

    /**
     * {@inheritDoc}
     */
    @Override
    public Integer read(Object value, ExcelCellContext context) {
        if (value == null) {
            return null;
        }
        String text = value.toString().trim();
        if ("启用".equals(text)) {
            return 1;
        }
        if ("停用".equals(text)) {
            return 0;
        }
        throw new IllegalArgumentException("状态只支持启用或停用: " + text);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Object write(Integer value, ExcelCellContext context) {
        if (value == null) {
            return null;
        }
        return value == 1 ? "启用" : "停用";
    }
}
