# 部署命令速查

完整步骤、检查项和异常处理以 [release.md](release.md) 为准。

```shell
# 修改所有模块版本
mvn versions:set -DnewVersion="<version>" -DprocessAllModules=true -DgenerateBackupPoms=false

# 有代码改动时执行完整校验
mvn clean verify

# 正式发布；不会重复执行测试、Checkstyle 和 SpotBugs
mvn clean deploy -Pdeploy
```

不要单独发布 parent。`lcxm-trial` 和聚合模块 `lcxm-spring-boot-starters` 由根 POM 的
`excludeArtifacts` 排除，不进入 Central bundle。
