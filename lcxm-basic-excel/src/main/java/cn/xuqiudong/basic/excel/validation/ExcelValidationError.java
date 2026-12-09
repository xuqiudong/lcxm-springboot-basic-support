package cn.xuqiudong.basic.excel.validation;

import lombok.Getter;

import java.util.Objects;

/**
 * 描述行校验器产生的字段错误。
 *
 * <p>导入器根据字段名称解析实际列号，并生成统一的行级错误。</p>
 *
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelValidationError {

    /**
     * DTO 字段名称。
     */
    private final String fieldName;

    /**
     * 错误消息。
     */
    private final String message;

    /**
     * 创建字段校验错误。
     *
     * @param fieldName DTO 字段名称
     * @param message   错误消息
     */
    public ExcelValidationError(String fieldName, String message) {
        this.fieldName = Objects.requireNonNull(fieldName, "fieldName 不能为空");
        this.message = Objects.requireNonNull(message, "message 不能为空");
    }
}
