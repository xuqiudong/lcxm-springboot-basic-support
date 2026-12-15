# Code2Text 缓存设计

## 缓存模式

- `CAFFEINE`
  - 默认模式。
  - 只使用当前应用节点的 Caffeine 缓存。
  - 不创建 Code2Text Redis 发布器、订阅监听器和消息容器。
- `REDIS`
  - 使用 Caffeine 一级缓存和 Redis 二级缓存。
  - 可通过 Redis Pub/Sub 广播缓存失效消息。
  - Redis 配置或连接异常时直接报错，不自动降级为 Caffeine。
- Resolver 是否进入缓存仍由 `needCache()` 决定；`needCache=false` 是不缓存的唯一方式。

## 配置

默认配置无需显式声明：

```yaml
lcxm:
  framework:
    code2text:
      enabled: true
      cache:
        mode: caffeine
        local-ttl: 10m
        maximum-size: 2000
        text-to-code-cacheable: true
```

启用 Redis 二级缓存：

```yaml
lcxm:
  framework:
    code2text:
      cache:
        mode: redis
        local-ttl: 10m
        redis-ttl: 2h
        maximum-size: 2000
        text-to-code-cacheable: true
        redis-broadcast-enabled: true

spring:
  data:
    redis:
      host: 127.0.0.1
      port: 6379
```

补充约定：

- `META-INF/lcxm-common.properties` 已列出完整默认项，业务项目可复制后按需覆盖。
- `redis-broadcast-enabled=false` 只关闭跨节点广播，不关闭 Redis 二级缓存。
- `spring.cache.type` 控制 Spring `@Cacheable`，与 Code2Text 缓存模式相互独立。
- framework 的 `spring.cache.type` 默认值已经改为 `CAFFEINE`；业务需要 Spring Cache 使用 Redis 时，应显式配置 `spring.cache.type=REDIS`。

## 运行流程

查询流程：

```text
Code2TextResolver
  -> CachedResolverProxy
    -> Code2TextCacheManager
      -> CAFFEINE: CaffeineCacheRegion
      -> REDIS: CompositeCacheRegion
           -> CaffeineCacheRegion
           -> RedisCacheRegion
```

失效流程：

```text
Code2TextCacheHelper
  -> Spring 缓存失效事件
    -> 清理当前节点管理的缓存
    -> 可选的 Code2TextCacheInvalidationPublisher
       -> RedisCacheEvictPublisher
          -> 其他节点的 Code2TextRedisEvictListener
```

- Caffeine 模式不注册失效消息发布器，监听器使用空发布器集合。
- Redis 监听器收到消息后直接清理缓存，不再发布 Spring 事件，避免循环广播。

## 自动配置

- `Code2TextAutoConfiguration`
  - 绑定 `Code2TextProperties`。
  - 装配 Resolver 注册表、缓存管理器、缓存区域工厂、预加载器和本节点失效监听器。
- `Code2TextRedisAutoConfiguration`
  - 仅在 `cache.mode=REDIS` 且 `redis-broadcast-enabled=true` 时生效。
  - 装配 Redis 失效消息发布器、监听器和消息容器。
- `DefaultCacheRegionFactory`
  - Caffeine 模式不要求 `StringRedisTemplate`。
  - Redis 模式缺少 `StringRedisTemplate` 时抛出明确异常。
- `DefaultCacheRegionConfigProvider`
  - 将全局缓存属性转换为各 Resolver 使用的 `CacheRegionConfig`。

## 兼容与验证

- 保留现有 Redis starter、`spring.cache.redis.*` 和 `spring.data.redis.*`，避免现有项目立即调整依赖和配置。
- 已使用真实 Redis 和两个独立的连接、监听容器及本地缓存验证跨节点失效广播；消息只消费一次，不会循环广播。

## 待办

- 梳理现有项目后，再决定是否删除 framework 中的 Redis 连接默认值。
- 评估将 Redis starter 改为 optional 或拆分独立 starter。
- 有明确业务需求时，再增加 Resolver/Region 级配置覆盖。
