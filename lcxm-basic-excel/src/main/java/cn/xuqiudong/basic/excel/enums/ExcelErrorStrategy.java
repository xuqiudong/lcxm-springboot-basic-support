package cn.xuqiudong.basic.excel.enums;

/**
 * 定义导入遇到行级错误后的读取策略。
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
public enum ExcelErrorStrategy {

    /**
     * 收集当前错误行的全部字段错误后停止读取后续行。
     */
    FAST_FAIL,

    /**
     * 收集错误并继续读取后续行。
     */
    COLLECT_ALL
}
