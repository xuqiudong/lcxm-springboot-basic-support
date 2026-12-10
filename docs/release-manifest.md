# Maven Central 发布清单

本文按版本记录实际进入 Maven Central 的 artifact。发布流程及维护时机见 [release.md](release.md)。

## 4.0.1

- 发布日期：2026-12-10
- Central deployment ID：`6d499825-9a0c-4f23-bebf-dd4fdb5953cc`
- 状态：已发布
- 公共仓库校验：`lcxm-basic-core:4.0.1` POM 返回 HTTP 200

### 已发布 artifact

所有 artifact 的 groupId 均为 `cn.xuqiudong.basic`，版本均为 `4.0.1`。

| artifactId | 类型 | 用途 |
| --- | --- | --- |
| `lcxm-springboot-parent` | POM | 公共父 POM |
| `lcxm-basic-core` | JAR | 核心基础能力 |
| `lcxm-basic-excel` | JAR | Excel 导入导出 |
| `lcxm-basic-framework` | JAR | Spring/Web 基础框架 |
| `lcxm-basic-mybatis-plus` | JAR | MyBatis-Plus 扩展 |
| `lcxm-basic-srpc` | JAR | Simple RPC 基础能力 |
| `lcxm-basic-third` | JAR | 第三方系统对接能力 |
| `lcxm-basic-secure-id` | JAR | Secure ID 能力 |
| `lcxm-generator-spring-boot-starter` | JAR | 代码生成 starter |
| `lcxm-mq-data-bridge-spring-boot-starter` | JAR | MQ 数据桥接 starter |
| `lcxm-quartz-spring-boot-starter` | JAR | Quartz starter |

### 未发布模块

| artifactId | 原因 |
| --- | --- |
| `lcxm-trial` | 本地试验应用，不属于公共组件 |
| `lcxm-spring-boot-starters` | 仅用于 reactor 聚合，不提供公共依赖能力 |

这两个模块由根 POM 中 Central Publishing Maven Plugin 的 `excludeArtifacts` 排除。子模块中的
`maven.deploy.skip` 不能单独阻止 Central 插件收集制品。
