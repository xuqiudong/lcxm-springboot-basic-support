package cn.xuqiudong.basic.excel.enums;

/**
 * 描述一次 Sheet 导入停止的原因。
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
public enum ExcelImportStopReason {

    /**
     * 已读取到 Sheet 数据末尾。
     */
    COMPLETED,

    /**
     * 快速失败策略在发现错误后停止读取。
     */
    ERROR,

    /**
     * 业务提供的行读取控制器主动停止读取。
     */
    CALLBACK
}
