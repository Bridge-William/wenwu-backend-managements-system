# 会话记录：阶段1 基础设施设计与编码
## 日期：2026-06-22 上午

---

## 一、会话目标

完成"海外藏中国文物知识管理与服务平台 — 后台管理子系统"的：
1. 需求分析与用户故事生成
2. 需求文档编写与审查
3. 软件体系结构设计
4. 数据库设计（MySQL + Neo4j）
5. 界面原型设计（HTML + Vue 3）
6. 详细设计（类图 + 时序图 + 代码模板）
7. **阶段1编码实现（基础设施）**

---

## 二、关键决策记录

| 决策项 | 选择 | 理由 |
|:-------|:-----|:------|
| 子系统选择 | **后台管理子系统（6.3.5）** | 不依赖其他子系统，可独立演示 |
| 后端框架 | **Spring Boot 3.2 + Maven** | RBAC/AOP/事务生态成熟，课程 Java 环境 |
| 前端框架 | **Vue 3 + Element Plus + Vite** | 后台管理首选，中文文档完善 |
| ORM 策略 | **JPA（阶段1）+ MyBatis-Plus（阶段2）** | 简单 CRUD 用 JPA，复杂统计用 MyBatis-Plus |
| 双库一致性 | **MySQL 主库 → 消息队列 → Neo4j** | 最终一致性方案，不支持分布式事务 |
| 权限模型 | **RBAC（用户-N-角色-N-权限）** | 需求明确要求，Spring Security 原生支持 |

---

## 三、交付物清单

### 3.1 需求阶段

| 文件 | 说明 |
|:-----|:------|
| `用户故事-后台管理子系统.md` | 17 个用户故事，3 个角色，含前置/后置条件 |
| `需求文档-后台管理子系统.md` | 37 项功能需求，36 项非功能需求，12 个用例 |

### 3.2 设计阶段

| 文件 | 说明 |
|:-----|:------|
| `体系结构设计-后台管理子系统.md` | 四层架构，9 种设计模式，双技术栈对比 |
| `数据库设计-后台管理子系统.md` | 19 张 MySQL 表，Neo4j 图模型，Redis 缓存设计 |
| `数据库验证-需求覆盖矩阵.md` | 37/37 功能需求全部覆盖验证 |
| `界面原型设计-后台管理子系统.md` | 11 个页面的完整线框图 |

### 3.3 详细设计

| 文件 | 说明 |
|:-----|:------|
| `详细设计-后台管理子系统.md` | 3 张类图，5 张时序图（ASCII+PlantUML），代码模板，附录 A.1-A.8 |
| `详细设计审查报告.md` | 初次审查发现 9 项问题，二次审查通过 |

### 3.4 原型与脚本

| 文件 | 说明 |
|:-----|:------|
| `原型-HTML/login.html` | 登录页（可双击打开） |
| `原型-HTML/dashboard.html` | 仪表盘（统计卡片+饼图+柱状图） |
| `原型-HTML/artifacts.html` | 文物列表（筛选+表格+批量操作） |
| `原型-HTML/db_init.sql` | MySQL 建表脚本（19 张表 + 初始化数据） |
| `原型-HTML/neo4j_init.cypher` | Neo4j 初始化脚本（5 种节点 + 7 种关系） |

### 3.5 阶段1 代码（63 个文件）

**后端项目：`wenwu-admin/`**

```
wenwu-admin/
├── pom.xml                      # Maven 父 POM（4 模块）
├── docker-compose.yml           # MySQL + Redis + RabbitMQ + Neo4j
│
├── admin-common/                # 公共模块（10 个 Java 文件）
│   ├── Result<T>, PageResult    # 统一响应体
│   ├── AppException + 5 个子类  # 异常体系
│   ├── GlobalExceptionHandler   # 全局异常处理器
│   ├── ArtifactStatus, OperationType  # 枚举
│   ├── CurrentUserHolder        # ThreadLocal 用户上下文
│   └── LoginUser VO             # 登录用户信息
│
├── admin-auth/                  # 认证授权模块（15+ 个 Java 文件）
│   ├── SecurityConfig           # Spring Security 配置
│   ├── JwtAuthenticationFilter  # JWT 过滤器
│   ├── TokenServiceImpl         # JWT 生成/解析/黑名单
│   ├── LoginServiceImpl         # 登录（验证码+密码+锁定）
│   ├── PermissionCheckAspect    # RBAC AOP（双匹配）
│   ├── AuthController           # 登录/登出/验证码 API
│   ├── UserEntity, RoleEntity   # JPA 实体
│   ├── PermissionEntity...      # 权限实体
│   └── 各 Repository            # 数据访问
│
├── admin-module-system/         # 系统模块（7+ 个 Java 文件）
│   ├── DashboardController      # 仪表盘 API
│   ├── DashboardServiceImpl     # 统计查询+月度趋势
│   ├── ArtifactEntity           # 文物实体（基础版）
│   └── OperationLogEntity       # 日志实体
│
└── admin-web/                   # Web 入口
    ├── WenwuAdminApplication.java  # 启动类（含 @EntityScan）
    └── application.yml          # 应用配置
```

**前端项目：`wenwu-admin-frontend/`**

```
wenwu-admin-frontend/
├── package.json, vite.config.ts, tsconfig.json, index.html
└── src/
    ├── main.ts                  # Vue 3 入口
    ├── App.vue                  # 根组件
    ├── utils/
    │   ├── token.ts             # Token 本地存储
    │   └── request.ts           # Axios（Token注入+401/403拦截）
    ├── store/user.ts            # Pinia 用户状态
    ├── router/index.ts          # 路由+导航守卫
    ├── layout/
    │   ├── MainLayout.vue       # 主布局
    │   ├── Sidebar.vue          # 侧边栏
    │   └── Topbar.vue           # 顶部栏
    └── views/
        ├── login/index.vue      # 登录页
        └── dashboard/index.vue  # 仪表盘（ECharts）
```

---

## 四、审查与修复记录

| 轮次 | 发现问题 | 已修复 |
|:----|:---------|:------:|
| 需求文档审查 | 文物状态机缺失、双库一致性方案缺失、数据来源未定义 等 12 项 | ✅ |
| 详细设计审查（初轮） | common/包重复、类级权限注解不生效、CurrentUserHolder缺失 等 9 项 | ✅ |
| 详细设计审查（二轮） | @OperationLog 注解缺失、OperationType 枚举缺失、ImportReport 缺失 等 3 项 | ✅ |
| 代码审查 | 验证码流程断裂（前端本地生成但 Redis 查不到）| ✅ |
| | 多模块 JPA 未显式扫描 | ✅ |
| | AOP 自动代理未启用 | ✅ |
| | 前端 login.vue 未导入 request 工具 | ✅ |

---

## 五、后续阶段规划

| 阶段 | 任务 | 优先级 | 预估工时 |
|:----|:-----|:------:|:--------:|
| **阶段2** | 文物 CRUD（列表/新增/编辑/删除/批量导入导出） | P0 | 15h |
| **阶段3** | 内容审核 + 用户管理 + 角色权限 + 日志管理 | P0 | 18h |
| **阶段4** | 知识图谱三元组 + Neo4j 同步 + 备份恢复 | P1 | 16h |

---

## 六、启动命令备忘

```bash
# 基础设施
cd wenwu-admin && docker compose up -d

# 数据库初始化
mysql -h 127.0.0.1 -u root -proot123 wenwu_admin < 原型-HTML/db_init.sql

# 后端启动
cd wenwu-admin/admin-web && mvn spring-boot:run

# 前端启动（新终端）
cd wenwu-admin-frontend && npm install && npm run dev

# 访问地址
# http://localhost:5173  — 管理后台
# http://localhost:8080/swagger-ui.html  — API 文档
# http://localhost:7474  — Neo4j Browser

# 演示账号
# admin / Admin123  — 超级管理员
# data / Data123    — 数据管理员
# review / Review123 — 内容审核员
```
