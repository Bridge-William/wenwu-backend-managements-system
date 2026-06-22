# -*- coding: utf-8 -*-
"""Replace section 3 of the detailed design doc with ASCII + PlantUML."""
import os

fpath = r"D:\Learning\JuniorCourse\SoftwareEngineering\CourseExperiments\WorkSpace\详细设计-后台管理子系统.md"
with open(fpath, 'r', encoding='utf-8') as f:
    c = f.read()

marker = "## 3 关键时序图"
end_marker = "## 4 代码实现模式"
idx_start = c.find(marker)
idx_end = c.find(end_marker)

if idx_start < 0 or idx_end < 0:
    print("ERROR: markers not found")
    exit(1)

new_section = r"""## 3 关键时序图

### 3.1 用户登录时序图

```
+---------+     +----------+     +-----------+     +--------+     +------+
| 前端页面  |     |Controller |     |登录服务     |     | Token  |     | Redis |
|          |     |          |     |LoginService|     | Service|     |      |
+----+-----+     +----+-----+     +-----+-----+     +---+----+     +--+---+
     |                 |                 |               |            |
     | 1.输入用户名密码 |                 |               |            |
     |   验证码        |                 |               |            |
     +---------------->+                 |               |            |
     |                 | 2.调用login()   |               |            |
     |                 +---------------->+               |            |
     |                 |                 | 3.校验验证码   |            |
     |                 |                 +---------------+----------->+
     |                 |                 |               |            |
     |                 |                 | 4.验证码正确   |            |
     |                 |                 <---------------+------------+
     |                 |                 |               |            |
     |                 |                 | 5.用户名密码认证           |
     |                 |                 +----->AuthenticationManager|
     |                 |                 <-----(已认证/异常)          |
     |                 |                 |               |            |
     |                 |                 | 6.生成Token   |            |
     |                 |                 +-------------->+            |
     |                 |                 |               | 7.存入Redis|
     |                 |                 |               +---------->+
     |                 |                 | 8.返回Token   |            |
     |                 |                 <---------------+            |
     |                 |                 |               |            |
     |                 | 9.返回LoginRes  |               |            |
     |                 <----------------+               |            |
     |                 |                 |               |            |
     |10.302跳转/      |                 |               |            |
     |   存储Token     |                 |               |            |
     <----------------+                 |               |            |
     |                 |                 |               |            |
     |    (异步)        |                |               |            |
     |                 |                 |11.记录操作日志 |            |
     |                 |                 +-------> log_operation      |
```

```plantuml
@startuml
actor "前端页面" as frontend
participant "AuthController" as controller
participant "LoginService" as loginSvc
participant "TokenService" as tokenSvc
collections "Redis" as redis
database "log_operation" as logDb

frontend -> controller: 1. 提交用户名+密码+验证码
controller -> loginSvc: 2. login(request)
loginSvc -> redis: 3. 校验验证码
redis --> loginSvc: 4. 验证码正确
loginSvc -> loginSvc: 5. AuthenticationManager认证
loginSvc -> tokenSvc: 6. generateToken
tokenSvc -> redis: 7. 存入Token
tokenSvc --> loginSvc: 8. 返回Token
loginSvc --> controller: 9. LoginResponse
controller --> frontend: 10. 返回Token

== 异步: 记录登录日志 ==
loginSvc -> logDb: 11. 写入操作日志
@enduml
```

> **实现说明：**
> - 验证码校验在 LoginService 中先于 Spring Security 认证进行
> - 密码校验由 AuthenticationManager(Spring Security) 执行
> - JWT Token: access token 有效期 2 小时, refresh token 7 天
> - 连续 5 次登录失败 -> 账号锁定 15 分钟(Redis 记录)

### 3.2 新增文物时序图

```
+----------+  +------------+  +------------+  +-------+  +----------+  +-----------+  +------------+
| 前端页面   |  | Controller |  | Service    |  | JPA  |  | 文件存储  |  | TripleSync|  | RabbitMQ  |
|          |  |            |  |            |  |      |  |          |  | Producer   |  |           |
+----+-----+  +----+------+  +----+------+  +--+----+  +----+-----+  +-----+-----+  +-----+-----+
     |               |               |            |           |              |              |
     | 1.提交表单+图片 |               |            |           |              |              |
     +-------------->+               |            |           |              |              |
     |               | 2.参数校验     |            |           |              |              |
     |               | (JSR303)      |            |           |              |              |
     |               |               |            |           |              |              |
     |               | 3.create()    |            |           |              |              |
     |               +-------------->+            |           |              |              |
     |               |               |            |           |              |              |
     |               |               | 4.保存文物+三元组       |              |              |
     |               |               |---[事务]-->+           |              |              |
     |               |               |            |           |              |              |
     |               |               | 5.提交事务  |           |              |              |
     |               |               <------------+           |              |              |
     |               |               |            |           |              |              |
     |               |               | 6.发送同步消息          |              |              |
     |               |               +-----------+-----------+------------->+              |
     |               |               |            |           |              | 7.发送到MQ   |
     |               |               |            |           |              +------------->+
     |               |               |            |           |              |              |
     |               | 8.返回文物ID  |            |           |              |              |
     |               <---------------+            |           |              |              |
     |               |               |            |           |              |              |
     | 9.响应成功    |               |            |           |              |              |
     <---------------+               |            |           |              |              |
     |               |               |(异步)      |           |              |              |
     |               |               |            |           |              |  +----------+|
     |               |               |            |           |              |  | Consumer ||
     |               |               |            |           |              |  | 消费MQ   ||
     |               |               | 10.写入Neo4j           |              |  +----+-----+|
     |               |               |            |           |              |       |       |
     |               |               | 11.更新同步状态         |              |       |       |
```

```plantuml
@startuml
actor "前端页面" as frontend
participant "ArtifactController" as ctrl
participant "ArtifactService" as svc
database "MySQL" as mysql
participant "FileStorage" as fileSvc
participant "TripleSyncProducer" as mqProd
queue "RabbitMQ" as mq
participant "TripleSyncConsumer" as mqCons
database "Neo4j" as neo4j

frontend -> ctrl: 1. 提交表单+图片
ctrl -> ctrl: 2. 参数校验
ctrl -> svc: 3. create(request)
== 事务 @Transactional ==
svc -> mysql: 4. INSERT art_artifact
svc -> mysql: 5. INSERT kg_triple
== 事务提交 ==
svc --> ctrl: 6. 返回artifactId
ctrl --> frontend: 7. 响应成功
== 异步: 保存图片 ==
ctrl -> fileSvc: 8. saveImagesAsync
fileSvc -> mysql: 9. INSERT art_artifact_image
== 异步: Neo4j 同步 ==
ctrl -> mqProd: 10. sendSyncMessage
mqProd -> mq: 11. 发送到MQ
mq -> mqCons: 12. 消费消息
mqCons -> neo4j: 13. 创建节点+关系
neo4j --> mqCons: 14. 成功
mqCons -> mysql: 15. UPDATE sync_status
@enduml
```

> **设计要点：**
> - 文物主记录和三元组在一个事务内写入 MySQL, 保证本地数据一致性
> - 图片保存在事务外异步执行(文件 I/O 慢, 不占用数据库连接)
> - Neo4j 同步通过 RabbitMQ 异步完成, 失败后记录到 kg_sync_failure 表由定时任务重试

### 3.3 RBAC 权限校验时序图

```
+----------+  +--------------+  +----------+  +--------  +  +----------+
| 前端页面   |  | Spring Security|  | AOP切面   |  | Service  |  | 数据库    |
| (SPA)    |  | Filter (JWT)  |  |          |  |          |  |          |
+----+-----+  +------+-------+  +----+-----+  +----+-----+  +----+-----+
     |                 |               |              |              |
     | 1.请求(Bearer)   |               |              |              |
     +---------------->+               |              |              |
     |                 | 2.JWT校验      |              |              |
     |                 | JwtAuthFilter  |              |              |
     |                 | 过期->401       |              |              |
     |                 | 成功->注入用户  |              |              |
     |                 |               |              |              |
     |                 | 3.转发请求     |              |              |
     |                 +-------------->+              |              |
     |                 |               | 4.拦截权限注解               |
     |                 |               | artifact:delete            |
     |                 |               |              |              |
     |                 |               | 5.查权限缓存  |              |
     |                 |               +--------> Redis              |
     |                 |               |<------- (命中/未命中) ------|
     |                 |               |              |              |
     |                 |               | 6.权限匹配    |              |
     |                 |               | 不匹配->403   |              |
     |                 |               |              |              |
     |                 |               | 7.放行执行业务              |
     |                 |               +------------->+              |
     |                 |               |              | 8.执行SQL    |
     |                 |               |              +------------->+
     |                 |               |              <--------------+
     |                 | 9.返回结果     |              |              |
     |                 <---------------+<-------------+              |
     | 10.渲染页面     |               |              |              |
     <----------------+               |              |              |
```

```plantuml
@startuml
actor "前端页面" as frontend
participant "JwtAuthFilter" as jwtFilter
participant "PermissionAspect" as aspect
participant "Service" as svc
database "DB" as db
collections "Redis" as redis

frontend -> jwtFilter: 1. HTTP请求(Bearer xxx)
jwtFilter -> jwtFilter: 2. 校验JWT解析用户
note right: 过期->401\n成功->注入CurrentUserHolder
jwtFilter -> aspect: 3. 转发请求
aspect -> aspect: 4. 拦截@RequirePermission
aspect -> redis: 5. 查缓存 permissions:user:{id}
alt 缓存未命中
  aspect -> db: 6. 查询用户权限
  db --> aspect: 7. 返回权限集
  aspect -> redis: 8. 写入缓存(TTL 10分钟)
end
aspect -> aspect: 9. 权限匹配检查
note right #ffcccc: 不匹配->403 Forbidden
aspect -> svc: 10. 放行执行业务
svc -> db: 11. SQL查询
db --> svc: 12. 结果
svc --> aspect: 13. 返回
aspect --> jwtFilter: 14. 响应
jwtFilter --> frontend: 15. 渲染页面
@enduml
```

> **设计要点：**
> - JWT 校验由 Spring Security 的 JwtAuthenticationFilter 完成, 非 Nginx 网关
> - 权限缓存 TTL 10 分钟, 角色变更时通过 @CacheEvict 立即清除
> - 超级管理员直接放行, 不走权限检查
> - 前端根据 401/403 分别处理: 401 重定向登录, 403 显示无权限

### 3.4 内容审核时序图

```
+----------+  +------------+  +------------+  +-----------+  +----------+
| 审核员前端 |  | Controller |  | ReviewSvc  |  | Artifact |  | 站内通知  |
|          |  |            |  |            |  | Repository|  |          |
+----+-----+  +----+------+  +----+------+  +-----+-----+  +----+-----+
     |               |               |              |              |
     | 1.点击待审核   |               |              |              |
     +-------------->+               |              |              |
     |               | 2.查询详情    |              |              |
     |               +-------------->+------------->+              |
     |               |               |              |              |
     | 3.返回详情     |               |              |              |
     | (图片+三元组)   |               |              |              |
     <---------------+<--------------+<-------------+              |
     |               |               |              |              |
     | 4.点击[通过]   |               |              |              |
     +-------------->+               |              |              |
     |               | 5.approve()   |              |              |
     |               +-------------->+              |              |
     |               |               | 6.校验:      |              |
     |               |               | - 待审核?     |              |
     |               |               | - 非本人提交?  |              |
     |               |               | - 有权限?     |              |
     |               |               |              |              |
     |               |               | 7.更新状态    |              |
     |               |               | status->     |              |
     |               |               | 'published'  |              |
     |               |               +------------->+              |
     |               |               |              |              |
     |               |               | 8.发送通知    |              |
     |               |               +-------------+-------------->+
     |               |               |              |              |
     | 9.返回成功    |               |              |              |
     <---------------+<--------------+              |              |
     |               |               |              |              |
     | 10.刷新列表   |               |              |              |
```

```plantuml
@startuml
actor "审核员" as reviewer
participant "ReviewController" as ctrl
participant "ReviewService" as svc
database "MySQL" as mysql
participant "通知服务" as notify

reviewer -> ctrl: 1. 点击待审核文物
ctrl -> svc: 2. 查询文物详情
svc -> mysql: 3. SELECT
mysql --> svc: 4. 文物完整信息
svc --> ctrl: 5. 返回详情
ctrl --> reviewer: 6. 展示审核页
reviewer -> ctrl: 7. 点击[审核通过]
ctrl -> svc: 8. approve(id)
svc -> svc: 9. 校验: 状态+非本人+有权限
svc -> mysql: 10. UPDATE status='published'
svc -> notify: 11. 发送站内通知
svc --> ctrl: 12. 返回成功
ctrl --> reviewer: 13. 刷新列表
@enduml
```

> **设计要点：**
> - 审核员不能审核自己提交的数据(第6步校验)
> - 审核通过后文物状态变为"已发布", 前台可见
> - 审核操作结果通过站内通知告知提交人

### 3.5 备份执行时序图

```
+----------+  +------------+  +------------+  +----------+  +------+  +--------+
| 超级管理员  |  | Controller |  | BackupSvc  |  | OS/Shell |  | File |  | 数据库   |
| 前端      |  |            |  |            |  |          |  |System|  |        |
+----+-----+  +----+------+  +-----+------+  +----+-----+  +--+---+  +----+---+
     |               |               |              |         |          |
     | 1.选择范围开始  |               |              |         |          |
     +-------------->+               |              |         |          |
     |               | 2.manualBackup|              |         |          |
     |               +-------------->+              |         |          |
     |               |               | 3.磁盘空间检查|         |          |
     |               |               +------------->+         |          |
     |               |               |<---- 空间充足 --+         |          |
     |               |               |              |         |          |
     | 4.进度10%     |               |              |         |          |
     <---------------+<--------------+              |         |          |
     |               |               | 5.mysqldump  |         |          |
     |               |               | (异步)        |         |          |
     |               |               +------------->+         |          |
     |               |               |              | 6.读SQL  |          |
     |               |               +-------------+--------->+          |
     |               |               |              |         |          |
     | 7.进度50%     |               |              |         |          |
     <---------------+<--------------+              |         |          |
     |               |               | 8.AES加密压缩|         |          |
     |               |               +-------------+--------->+          |
     |               |               |              |         |          |
     | 9.进度80%     |               |              |         |          |
     <---------------+<--------------+              |         |          |
     |               |               |10.SHA-256摘要 |         |          |
     |               |               |11.入库备份记录|         |          |
     |               |               +-------------+---------+--------->+
     | 12.完成       |               |              |         |          |
     <---------------+<--------------+              |         |          |
```

```plantuml
@startuml
actor "超级管理员" as admin
participant "BackupController" as ctrl
participant "BackupService" as svc
collections "Redis" as redis
database "MySQL" as mysql

admin -> ctrl: 1. 选择备份范围点击开始
ctrl -> svc: 2. manualBackup(scope)
svc -> svc: 3. 检查磁盘空间
svc -> redis: 4. SET progress=10
svc -> svc: 5. Async: mysqldump
svc -> redis: 6. SET progress=50
svc -> svc: 7. AES加密压缩
svc -> redis: 8. SET progress=80
svc -> svc: 9. SHA-256摘要
svc -> mysql: 10. INSERT bak_record
svc -> redis: 11. SET progress=100
ctrl --> admin: 12. 返回备份记录
@enduml
```

> **进度轮询：** 前端每2秒 GET /api/admin/backup/{id}/progress
> 后端将进度写入Redis(key="backup:progress:{id}"), 值0-100
> 备份耗时较长(数分钟), 异步执行不阻塞响应"""

c = c[:idx_start] + new_section + c[idx_end:]

with open(fpath, 'w', encoding='utf-8') as f:
    f.write(c)
print("Section 3 replaced successfully!")
print(f"Replaced from line {c[:idx_start].count(chr(10))+1} to {c[:idx_start].count(chr(10))+1 + new_section.count(chr(10))}")
