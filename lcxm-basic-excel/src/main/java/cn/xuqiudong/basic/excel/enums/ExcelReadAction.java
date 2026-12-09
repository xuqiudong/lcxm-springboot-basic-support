package cn.xuqiudong.basic.excel.enums;

/**
 * 定义行读取控制器对当前 Sheet 的处理动作。
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
public enum ExcelReadAction {

    /**
     * 继续转换当前行并读取后续行。
     */
    CONTINUE,

    /**
     * 不转换当前行，并停止读取当前 Sheet。
     */
    STOP_SHEET
}
