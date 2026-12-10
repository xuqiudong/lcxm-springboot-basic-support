## 部署


正式发布流程以 [release.md](release.md) 为准。本文件只保留当前版本的部署命令速查。

### 本地校验

```shell
mvn clean verify
```

### 版本修改

```shell
mvn versions:set -DnewVersion="4.0.1" -DprocessAllModules=true -DgenerateBackupPoms=false
```

### Maven Central 发布

parent POM 和所有正式子模块由同一次 reactor 构建组成一个 Central deployment：

```shell
mvn clean deploy -Pdeploy
```

发布前已完成校验，`deploy` profile 不重复执行单元测试、Checkstyle 和 SpotBugs。

`lcxm-trial` 是本地试验应用，`lcxm-spring-boot-starters` 是纯聚合模块，均不发布。
根 POM 通过 Central Publishing Maven Plugin 的 `excludeArtifacts` 显式排除它们；
子模块中的 `maven.deploy.skip` 不能阻止该插件收集 reactor 制品。
