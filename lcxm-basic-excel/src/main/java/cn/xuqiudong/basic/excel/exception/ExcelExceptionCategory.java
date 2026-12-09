package cn.xuqiudong.basic.excel.exception;

/**
 * 标识 Excel 操作异常所属的类别。
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
public enum ExcelExceptionCategory {

    /**
     * 请求参数、DTO 映射或转换器配置不合法。
     */
    CONFIGURATION,

    /**
     * 文件不存在、不可读写或格式不受支持。
     */
    FILE,

    /**
     * Sheet、表头等工作簿结构不符合请求约束。
     */
    STRUCTURE,

    /**
     * 读取工作簿失败。
     */
    READ,

    /**
     * 写入工作簿失败。
     */
    WRITE
}
