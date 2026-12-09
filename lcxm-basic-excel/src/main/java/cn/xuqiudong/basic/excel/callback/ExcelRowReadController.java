package cn.xuqiudong.basic.excel.callback;

import cn.xuqiudong.basic.excel.enums.ExcelReadAction;
import cn.xuqiudong.basic.excel.model.ExcelRowContext;

/**
 * 在 DTO 转换前判断是否继续读取当前 Sheet。
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@FunctionalInterface
public interface ExcelRowReadController {

    /**
     * 根据原始行内容决定后续读取动作。
     *
     * @param context 原始行上下文
     * @return 继续读取或停止当前 Sheet，不得返回 {@code null}
     */
    ExcelReadAction onRow(ExcelRowContext context);
}
