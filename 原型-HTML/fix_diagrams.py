# -*- coding: utf-8 -*-
"""Replace ASCII sequence diagrams with PlantUML in the detailed design doc."""
import os

fpath = os.path.join(os.path.dirname(__file__), '..', '详细设计-后台管理子系统.md')
with open(fpath, 'r', encoding='utf-8') as f:
    c = f.read()

# 3.3 RBAC
new_33 = """### 3.3 RBAC 权限校验时序图

```plantuml
@startuml
actor "前端页面" as frontend
participant "JwtAuthFilter" as jwtFilter
participant "PermissionAspect" as aspect
participant "Service" as svc
database "DB" as db
collections "Redis" as redis

frontend -> jwtFilter: 1. HTTP请求(Bearer xxx)
jwtFilter -> jwtFilter: 2. 校验JWT
note right: 过期->401 / 成功->注入CurrentUserHolder
jwtFilter -> aspect: 3. 转发
aspect -> aspect: 4. 拦截@RequirePermission
aspect -> redis: 5. 查缓存
alt 缓存未命中
  aspect -> db: 6. 查询权限
  db --> aspect: 7. 返回
  aspect -> redis: 8. 缓存
end
aspect -> aspect: 9. 权限匹配
note right #ffcccc: 不匹配->403
aspect -> svc: 10. 放行
svc -> db: 11. SQL
db --> svc: 12. 结果
svc --> aspect: 13. 返回
aspect --> jwtFilter: 14. 响应
jwtFilter --> frontend: 15. 渲染
@enduml
```
"""

# 3.4 Content review
new_34 = """### 3.4 内容审核时序图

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
reviewer -> ctrl: 7. 点击通过
ctrl -> svc: 8. approve(id)
svc -> svc: 9. 校验状态+权限
svc -> mysql: 10. UPDATE status=published
svc -> notify: 11. 发站内通知
svc --> ctrl: 12. 成功
ctrl --> reviewer: 13. 刷新列表
@enduml
```
"""

# 3.5 Backup
new_35 = """### 3.5 备份执行时序图

```plantuml
@startuml
actor "超级管理员" as admin
participant "BackupController" as ctrl
participant "BackupService" as svc
collections "Redis" as redis

admin -> ctrl: 1. 选择备份范围开始
ctrl -> svc: 2. manualBackup(scope)
svc -> svc: 3. 检查磁盘空间
svc -> redis: 4. SET progress=10
svc -> svc: 5. mysqldump
svc -> redis: 6. SET progress=50
svc -> svc: 7. AES加密压缩
svc -> redis: 8. SET progress=80
svc -> svc: 9. SHA-256摘要
svc -> redis: 10. SET progress=100
ctrl --> admin: 11. 返回备份ID
@enduml
```

> **进度轮询：** 前端每2秒 GET /api/admin/backup/{id}/progress
> 后端进度存入Redis(key="backup:progress:{id}")，值0-100
"""

# Find and replace 3.3
idx33 = c.find("### 3.3 RBAC 权限校验时序图")
if idx33 >= 0:
    idx34 = c.find("### 3.4 内容审核时序图", idx33)
    if idx34 > idx33:
        old33 = c[idx33:idx34]
        c = c.replace(old33, new_33, 1)
        print("3.3 replaced OK")
    else:
        print("ERROR: 3.4 heading not found")
else:
    print("ERROR: 3.3 heading not found")

# Find and replace 3.4
idx34 = c.find("### 3.4 内容审核时序图")
if idx34 >= 0:
    idx35 = c.find("### 3.5 备份执行时序图", idx34)
    if idx35 > idx34:
        old34 = c[idx34:idx35]
        c = c.replace(old34, new_34, 1)
        print("3.4 replaced OK")
    else:
        print("ERROR: 3.5 heading not found")
else:
    print("ERROR: 3.4 heading not found")

# Find and replace 3.5
idx35 = c.find("### 3.5 备份执行时序图")
if idx35 >= 0:
    idx4 = c.find("## 4 代码实现模式", idx35)
    if idx4 > idx35:
        old35 = c[idx35:idx4]
        c = c.replace(old35, new_35, 1)
        print("3.5 replaced OK")
    else:
        print("ERROR: section 4 heading not found")
else:
    print("ERROR: 3.5 heading not found")

with open(fpath, 'w', encoding='utf-8') as f:
    f.write(c)
print("All done!")
