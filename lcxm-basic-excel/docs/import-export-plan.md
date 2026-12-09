# Excel 当前实现

## 职责边界

- Excel 模块负责文件读写、DTO 映射、类型转换、格式和错误定位。
- 业务负责业务校验、事务和入库；建议仅在导入结果无错误时整批入库，不做部分成功。
- `ExcelUtil`、请求模型和结果模型不依赖 POI、Spring Web 或数据库类型。
- `util` 包提供面向高级定制场景的 POI 公共工具；使用这些工具时由调用方直接依赖 POI 类型。

## 核心代码

- `ExcelUtil`：对外静态入口和常用重载。
- `PoiExcelImporter`：单 Sheet 导入主流程。
- `PoiExcelExporter`：单 Sheet、多 Sheet 导出主流程，保护方法可供继承定制。
- `ExcelModelMetadata`：公共元数据组件，按 DTO 类型缓存字段、构造器和注解，可供定制导入导出复用。
- `ExcelTypeConversion`：内置基础类型严格转换。
- `ExcelValueConverter`：单字段双向转换扩展点。
- `PoiCellUtil`：公共 POI 单元格读写和 Java 时间转换工具。
- `PoiExcelStyleUtil`：公共默认标题、表头、正文和数据格式样式工具。
- `PoiSheetUtil`：公共 Sheet 操作工具，当前提供合并单元格，不吞掉 POI 结构异常。
- `ExcelColumnUtil`：Excel 列标与零基列索引互相转换。

## 列映射

- 映射结果的本质是：`Excel 实际列下标 -> DTO Field + required/format/converter`。
- 默认从 DTO 的 `@ExcelColumn` 生成映射。
- 存在显式 `ExcelColumnDefinition` 时，它是当次操作的完整映射，不与注解合并。
- 显式列通过 `fieldName` 引用 DTO 字段；因此无注解字段也会进入元数据缓存。
- 导入列定位优先级：`col` 固定列标、`header` 表头、DTO 字段名。
- `required` 只检查对应列是否存在，不检查每行单元格是否为空。

## 导入流程

- 支持 `InputStream`、`File` 和 `Path`；支持 POI 可识别的 `.xlsx` 和 `.xls`。
- 单次读取一个 Sheet；默认第一个，也可按名称或从 1 开始的序号选择。
- 按请求生成列映射，检查重复表头和缺失的必需列。表头宽松读取为文本并清理首尾空白。
- 逐行读取：跳过全空行，先执行停止回调，再转换 DTO，最后执行行校验。
- 文本默认只去除首尾空白；错误和回调使用 Excel 原始行号。
- 默认快速失败：收集当前错误行的字段错误后停止。收集模式会继续后续行。
- 转换和行校验错误写入 `ExcelImportResult`；文件、结构和配置错误抛出 `ExcelException`。

## 导出流程

- 支持 `OutputStream`、`File` 和 `Path`，生成 `.xlsx`。
- 支持单 Sheet、多 Sheet、可选合并标题、列顺序、列宽、格式和转换器。
- 顺序先使用 `order`；相同或未配置时保留 DTO 字段发现顺序。跨版本顺序必须显式配置。
- 先创建 Workbook 及默认标题、表头、正文样式，再逐 Sheet 写入标题、表头和数据。
- POI 样式属于当前 Workbook，不在工作簿之间共享。
- Excel 数字按 POI 的双精度数值写入；超长整数标识等需要精确保留文本的值，应通过字段转换器输出字符串。

## 转换与扩展

- 显式 `ExcelValueConverter` 优先，未配置时使用 `ExcelTypeConversion`。
- 内置转换支持字符串、布尔、字符、常用数字、枚举和日期时间；整数转换要求精确。
- 文本日期和时间转换必须配置 `format`；导出时 `format` 作为 Excel 单元格显示格式。
- 业务必填项等校验通过 `ExcelRowValidator` 扩展。
- Excel 核心不依赖 Code2Text。业务可实现一个通用 `ExcelValueConverter`，从 `ExcelCellContext` 的 `Field` 读取 `@Code2Text`，按注解中的 `type` 调用 `Code2TextHelper`，不必为每种 type 编写转换器。
- Code2Text Excel 转换约定：导出执行 code → text；导入执行 text → code。未匹配时按 `@Code2Text.fallbackToRaw` 决定保留原值或报字段转换错误。
- 使用方式：字段同时标记 `@ExcelColumn(converter = Code2TextExcelConverter.class)` 和 `@Code2Text(type = StatusCode2Text.class)`。`Code2TextExcelConverter` 是业务或集成侧提供的通用适配器；当前模块不内置该实现。
- 如需将通用适配器集中放入 `lcxm-basic-framework`，需为 framework 增加对 `lcxm-basic-excel` 的依赖；当前两模块尚无此依赖关系，实施前应确认该模块依赖方向符合项目约定。

## 资源约定

- 调用方传入的输入流和输出流由调用方关闭。
- Excel 模块自行打开的文件流及内部 Workbook 由模块关闭。
