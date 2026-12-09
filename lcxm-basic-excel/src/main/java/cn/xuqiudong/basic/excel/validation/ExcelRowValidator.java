package cn.xuqiudong.basic.excel.validation;

import cn.xuqiudong.basic.excel.model.ExcelRowContext;

import java.util.List;

/**
 * 在 DTO 映射完成后执行可选的行级校验。
 *
 * <p>校验器只描述数据问题，不负责决定是否继续读取或是否写入数据库。
 * 无错误时应返回空列表，不应返回 {@code null}。</p>
 *
 * @param <T> 导入 DTO 类型
 * @author Vic.xu
 * @since 2026-11-19
 */
@FunctionalInterface
public interface ExcelRowValidator<T> {

    /**
     * 校验已完成字段转换的 DTO。
     *
     * @param data    当前行 DTO
     * @param context 当前行上下文
     * @return 字段校验错误列表，无错误时返回空列表
     */
    List<ExcelValidationError> validate(T data, ExcelRowContext context);
}
