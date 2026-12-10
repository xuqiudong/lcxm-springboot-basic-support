# 发版流程

本文是 Maven Central 正式发版的唯一流程。每次发布按顺序执行，并将 `<version>` 替换为目标版本。

## 1. 确定版本并更新记录

- 按 Semantic Versioning 2.0.0 确定版本：不兼容变更升级 `MAJOR`，兼容新增升级 `MINOR`，兼容修复升级 `PATCH`。
- 将根 `CHANGELOG.md` 的 `Unreleased` 整理为目标版本，发布完成前标记为“待发布”。
- 更新受影响模块的 README、文档及兼容性说明。
- 对照 [release-manifest.md](release-manifest.md) 检查公开模块和排除模块是否仍正确。

统一修改所有 Maven 模块版本：

```shell
mvn versions:set -DnewVersion="<version>" -DprocessAllModules=true -DgenerateBackupPoms=false
mvn help:evaluate -Dexpression=project.version -q -DforceStdout
```

## 2. 发布前校验

有代码改动时执行适用的构建和测试，例如：

```shell
mvn clean verify
```

只有版本、发布配置或文档改动时，可按改动范围进行 POM 校验，不重复执行代码测试和静态检查：

```shell
mvn -N validate -Pdeploy
```

确认以下事项后提交发布准备改动：

- 工作区仅包含本次发布内容。
- 根 POM、所有子模块和 CHANGELOG 版本一致。
- sources、Javadoc、GPG、Central 凭据配置可用。
- `lcxm-trial` 和 `lcxm-spring-boot-starters` 仍在 Central 插件的 `excludeArtifacts` 中。

## 3. 发布 Maven Central

parent POM 和所有正式模块必须由同一次 reactor 构建组成一个 deployment，不单独发布 parent：

```shell
mvn clean deploy -Pdeploy
```

`deploy` profile 不重复执行单元测试、Checkstyle 和 SpotBugs，但仍会编译代码并生成 Central 要求的 sources、Javadoc 和签名制品。

Central Publishing Maven Plugin 不遵循子模块的 `maven.deploy.skip`。非公开模块必须在根 POM 的
`excludeArtifacts` 中显式排除；日志应对这些模块显示 `No files to stage for artifact`。

记录命令输出的 deployment ID，并在 Central Portal 确认状态为 `Published`。校验失败的 deployment
应丢弃，修复后重新执行发布；不要重复上传已正式发布的版本。

## 4. 发布后收尾

确认公共仓库中的 POM 返回成功，例如：

```text
https://repo1.maven.org/maven2/cn/xuqiudong/basic/lcxm-basic-core/<version>/lcxm-basic-core-<version>.pom
```

完成以下事项：

1. 在 `CHANGELOG.md` 中将状态改为“已发布至 Maven Central”并添加查询链接。
2. 在 [release-manifest.md](release-manifest.md) 记录版本、deployment ID、实际 artifact 和排除项。
3. 提交发布结果。
4. 在该提交上创建并推送 annotated tag：

```shell
git tag -a v<version> -m "Release <version>"
git push origin v<version>
```

5. 使用 CHANGELOG 当前版本内容生成 GitHub/Gitee Release Notes。
6. 确认工作区干净，并抽查关键模块可以从 Maven Central 解析。

## 固定发布边界

- `lcxm-trial`：本地试验应用，不发布。
- `lcxm-spring-boot-starters`：仅用于 reactor 聚合，不发布；三个实际 starter 正常发布。
- 实际发布清单以 [release-manifest.md](release-manifest.md) 为准。
