package cn.xuqiudong.basic.excel.model;

import cn.xuqiudong.basic.excel.enums.ExcelImportStopReason;
import lombok.Getter;

import java.util.List;
import java.util.Objects;

/**
 * 描述一次单 Sheet 导入的解析结果。
 *
 * <p>结果只表达 Excel 解析情况，不决定数据是否可以入库。业务应在确认
 * {@link #hasErrors()} 为 {@code false} 后再执行整批写入。</p>
 *
 * @param <T> 导入 DTO 类型
 * @author Vic.xu
 * @since 2026-11-19
 */
@Getter
public final class ExcelImportResult<T> {

    /**
     * 成功完成字段转换的记录。
     */
    private final List<T> records;

    /**
     * 导入过程中产生的行级错误。
     */
    private final List<ExcelRowError> errors;

    /**
     * 当前 Sheet 的停止原因。
     */
    private final ExcelImportStopReason stopReason;

    /**
     * 创建不可变导入结果。
     *
     * @param records    成功转换的记录
     * @param errors     行级错误
     * @param stopReason 停止原因
     */
    public ExcelImportResult(List<T> records, List<ExcelRowError> errors,
                             ExcelImportStopReason stopReason) {
        this.records = List.copyOf(Objects.requireNonNull(records, "records 不能为空"));
        this.errors = List.copyOf(Objects.requireNonNull(errors, "errors 不能为空"));
        this.stopReason = Objects.requireNonNull(stopReason, "stopReason 不能为空");
    }

    /**
     * 判断导入过程中是否产生行级错误。
     *
     * @return {@code true} 表示存在错误
     */
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
