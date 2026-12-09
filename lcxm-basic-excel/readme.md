# lcxm-basic-excel

基于 Apache POI 的 Excel 导入导出基础模块，统一使用 `ExcelUtil`。

## 快速了解

- 入口：`cn.xuqiudong.basic.excel.ExcelUtil`。
- 映射：DTO 上的 `@ExcelColumn`，或请求中的 `ExcelColumnDefinition`。
- 导入：默认读取第一个 Sheet，默认快速失败，只返回数据和错误，不负责入库。
- 导出：生成 `.xlsx`，支持单 Sheet、多 Sheet 和可选标题。
- 资源：调用方传入的流由调用方关闭；模块自行打开的资源由模块关闭。

```java
ExcelImportResult<UserExcelRow> result = ExcelUtil.read(inputStream, UserExcelRow.class);
ExcelUtil.write(outputStream, "Users", UserExcelRow.class, rows);
```

需要指定 Sheet、表头行、显式列、错误策略、停止回调或行校验时，使用 `ExcelImportRequest`。

## 阅读顺序

- [当前实现与关键约定](docs/import-export-plan.md)
- [完成情况与待办](docs/implementation-plan.md)
- 人工验证入口：`src/test/java/cn/xuqiudong/basic/excel/manual/ExcelManualTest.java`。
- 人工验证文件：`manual-test-files/input` 和 `manual-test-files/output`。
- 自动边界测试：`ExcelRegressionTest`。

人工测试标记为 `manual`，常规 Maven 测试不会执行；建议在 IDE 中按方法运行。文件位于模块目录，`mvn clean` 不会删除。
