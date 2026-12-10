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

`lcxm-trial` 和 `lcxm-spring-boot-starters` 聚合模块配置了跳过部署，不会上传到 Maven Central。
