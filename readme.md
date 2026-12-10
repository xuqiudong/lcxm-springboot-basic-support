# lcxm-springboot-basic-support

[![Maven Central](https://img.shields.io/maven-central/v/cn.xuqiudong.basic/lcxm-springboot-parent.svg)](https://central.sonatype.com/artifact/cn.xuqiudong.basic/lcxm-springboot-parent)
[![License](https://img.shields.io/badge/license-Apache--2.0-blue.svg)](LICENSE)

`lcxm-springboot-basic-support` 是一组面向 Spring Boot 项目的可复用基础能力模块，提供核心工具、Web 基础框架、MyBatis-Plus 扩展、Excel 工具、第三方对接、RPC 和常用 Spring Boot Starter。

当前主线：

- JDK 21
- Spring Boot 3.5.x
- Spring Framework 6.x
- Jakarta EE / `jakarta.servlet`

## Features

- 基础模型、异常、统一响应、常用工具。
- Spring / Spring Boot / Web 通用增强。
- MyBatis-Plus 通用实体、Mapper、Service 和数据权限扩展。
- Excel 读取、写入基础能力。
- 第三方入站/出站对接基础模块。
- Secure ID 基础组件，用于接口 ID 的可逆隐藏和请求侧解密。
- Quartz 定时任务、代码生成器、MQ 数据桥接等 starter。
- Maven 父 POM 统一管理版本、插件和发布配置。

## Modules

| Module | Description |
| --- | --- |
| `lcxm-basic-core` | 基础核心模块，提供通用模型、异常、工具、JSON、校验等能力。 |
| `lcxm-basic-framework` | Spring / Spring Boot / Web 通用能力，包含 AOP、全局异常、Web 支撑、缓存等。 |
| `lcxm-basic-mybatis-plus` | MyBatis-Plus 增强，包含实体基类、通用 Mapper/Service、字段级数据权限等。 |
| `lcxm-basic-excel` | Excel 导入导出工具，基于 Apache POI。 |
| `lcxm-basic-third` | 第三方对接基础模块，覆盖第三方请求我方和我方请求第三方。 |
| `lcxm-basic-secure-id` | Secure ID 基础组件，隐藏接口中的真实 ID 并在请求侧解密。 |
| `lcxm-basic-srpc` | 自定义 Simple RPC 基础能力，包含注解、代理、序列化和协议通信。 |
| `lcxm-spring-boot-starters` | Spring Boot starter 聚合模块。 |
| `lcxm-trial` | 试验、验证和样例模块，不建议业务项目直接依赖。 |

Starter 子模块：

| Starter | Description |
| --- | --- |
| `lcxm-quartz-spring-boot-starter` | 基于 Quartz 的定时任务 starter。 |
| `lcxm-generator-spring-boot-starter` | 基于 MyBatis-Plus / 数据库结构的代码生成器 starter。 |
| `lcxm-mq-data-bridge-spring-boot-starter` | 基于 RabbitMQ 的系统间数据顺序交互 starter。 |

## Quick Start

按需依赖具体模块，不建议业务项目直接依赖所有模块。

```xml
<dependency>
    <groupId>cn.xuqiudong.basic</groupId>
    <artifactId>lcxm-basic-core</artifactId>
    <version>4.0.1</version>
</dependency>
```

例如使用第三方对接模块：

```xml
<dependency>
    <groupId>cn.xuqiudong.basic</groupId>
    <artifactId>lcxm-basic-third</artifactId>
    <version>4.0.1</version>
</dependency>
```

本地构建：

```bash
mvn clean install
```

本地完整构建和代码质量检查使用两个 Maven 构建线程：

```bash
mvn -T 2 clean verify
```

只检查编译结果和代码质量、不执行测试时：

```bash
mvn -T 2 clean verify -Dmaven.test.skip=true
```

只构建某个模块及其依赖：

```bash
mvn -pl lcxm-basic-third -am clean install
```

## 子项目代码质量约束

所有继承 `lcxm-springboot-parent` 的子项目都默认执行父 POM 中内嵌的 Checkstyle 公共规则：

- Maven 在 `validate` 阶段检查 `main` 和 `test` 源码。
- Checkstyle 发现违规时会输出明细并使构建失败。
- 子项目不应重新定义整套规则。
- 确有必要的局部例外，应在子项目根目录创建 `checkstyle-suppressions.xml`，并限定文件、规则和原因。
- 根目录 `.editorconfig` 负责跨编辑器基础格式；IDEA 用户可导入 `config/idea/lcxm-idea-style.xml`，在多个独立项目中复用同一套 Java 格式和 import 规则。
- JUnit 5 测试使用 `manual` 和 `slow` 标签声明默认不参与 Maven 构建的测试；IDEA 直接运行不受影响。

完整使用方式和规则说明见：[代码质量检测规范](docs/code-quality.md)。

## Documentation

| 你要做什么 | 文档 |
| --- | --- |
| 了解项目整体架构和模块边界 | [docs/architecture.md](docs/architecture.md) |
| 查看依赖与版本策略 | [docs/dependency.md](docs/dependency.md) |
| 查看发版流程 | [docs/release.md](docs/release.md) |
| 查看中央仓库发布清单 | [docs/release-manifest.md](docs/release-manifest.md) |
| 查看文档编写规范 | [docs/documentation-guideline.md](docs/documentation-guideline.md) |
| 查看项目级文档目录 | [docs/README.md](docs/README.md) |
| 查看版本变化 | [CHANGELOG.md](CHANGELOG.md) |
| 查看部署说明 | [docs/deploy.md](docs/deploy.md) |
| 查看基础规范 | [docs/specification.md](docs/specification.md) |
| 查看代码质量检测与静态分析说明 | [docs/code-quality.md](docs/code-quality.md) |
| 查看 Excel 导入导出方案 | [lcxm-basic-excel/docs/import-export-plan.md](lcxm-basic-excel/docs/import-export-plan.md) |
| 查看 Excel 导入导出开发清单 | [lcxm-basic-excel/docs/implementation-plan.md](lcxm-basic-excel/docs/implementation-plan.md) |
| 使用 Spring/Web 基础框架模块 | [lcxm-basic-framework/readme.md](lcxm-basic-framework/readme.md) |
| 使用第三方对接模块 | [lcxm-basic-third/readme.md](lcxm-basic-third/readme.md) |
| 使用 MyBatis-Plus 扩展 | [lcxm-basic-mybatis-plus/readme.md](lcxm-basic-mybatis-plus/readme.md) |
| 使用 Excel 工具模块 | [lcxm-basic-excel/readme.md](lcxm-basic-excel/readme.md) |
| 使用 Simple RPC 模块 | [lcxm-basic-srpc/readme.md](lcxm-basic-srpc/readme.md) |
| 使用 Quartz starter | [lcxm-spring-boot-starters/lcxm-quartz-spring-boot-starter/readme.md](lcxm-spring-boot-starters/lcxm-quartz-spring-boot-starter/readme.md) |
| 使用代码生成器 starter | [lcxm-spring-boot-starters/lcxm-generator-spring-boot-starter/readme.md](lcxm-spring-boot-starters/lcxm-generator-spring-boot-starter/readme.md) |
| 使用 MQ 数据桥接 starter | [lcxm-spring-boot-starters/lcxm-mq-data-bridge-spring-boot-starter/readme.md](lcxm-spring-boot-starters/lcxm-mq-data-bridge-spring-boot-starter/readme.md) |

## Version And Release

当前版本：`4.0.1`（已发布至 Maven Central）

从 `4.0.0` 开始，版本号遵循 Semantic Versioning 2.0.0：

```text
MAJOR.MINOR.PATCH
```

Spring Boot、JDK 和 Jakarta EE 兼容信息单独维护，不再编码到 Maven artifact version 中。
实际发布状态以 Maven Central 徽章、[CHANGELOG.md](CHANGELOG.md) 和中央仓库查询结果为准。

发布前建议检查：

- 更新根 `CHANGELOG.md` 的当前版本。
- 确认受影响模块的 `readme.md` 和 `docs/` 已同步。
- 执行 Maven 构建和必要测试。
- 创建 Git tag。
- 发布 Maven Central。
- 使用本版本 CHANGELOG 生成 Release Notes。

## Changelog

所有对使用者有影响的变更记录在 [CHANGELOG.md](CHANGELOG.md)。

CHANGELOG 只记录公开能力、依赖、行为、兼容性和 bug 修复，不记录无行为影响的内部细节调整。

## License

本项目使用 [Apache License 2.0](LICENSE)。
