# 🏛️ 海外藏中国文物知识管理与服务平台 — 后台管理子系统

> 课程项目 · 软件工程 · 2026

---

## 📋 项目简介

本项目是"海外藏中国文物知识管理与服务平台"的**后台管理子系统**，为平台运营人员提供统一的管理界面。系统采用独立的管理员账号体系（与前台用户账号分离），通过基于角色的访问控制（RBAC）确保操作安全。

该系统**不依赖其他子系统**，可独立运行和演示。

---

## ✨ 实现功能

### 仪表盘
- 系统概览统计（文物总量、管理员数、待审核数）
- 数据可视化（文物类型占比饼图、月度新增趋势折线图）
- 最新动态（近24小时操作日志摘要）
- 系统运行状态监控

### 文物数据管理
- **多维度筛选**：按类型、年代、博物馆、状态组合查询
- **全文搜索**：基于 MySQL FULLTEXT 索引的关键词搜索
- **新增文物**：支持图片上传、富文本描述、尺寸重量录入
- **文物详情**：完整信息展示、图片预览、变更历史
- **编辑文物**：乐观锁防并发、状态自动流转（已发布→待审核）
- **逻辑删除**：关联检查、标记清理

### 内容审核
- 待审核列表（Tab 切换）
- 审核详情（左右分栏：图片+信息）
- 审核通过/驳回（含原因填写）
- 安全校验（不能审核自己提交的数据）

### 知识图谱管理
- 三元组在线查看与编辑
- 谓词字典（收藏于、属于朝代、材质为、类型为等）
- 批量导入功能
- Neo4j 异步同步（通过 RabbitMQ）

### 用户与权限管理
- 管理员 CRUD（含密码重置）
- 基于 RBAC 的角色权限配置
- 权限缓存（Redis + 自动失效）
- 删除保护（不能删除最后一个超级管理员）

### 系统管理
- **操作日志**：AOP 切面自动记录，敏感字段脱敏
- **安全日志**：登录失败、越权尝试记录
- **数据备份**：mysqldump + AES 加密 + SHA-256 校验
- **数据恢复**：从备份文件恢复数据库

### 系统安全
- JWT 双 Token 认证（Access + Refresh）
- 图形验证码（Redis 存储，5 分钟过期）
- 登录失败锁定（5 次失败锁定 15 分钟）
- RBAC API 级权限校验（前端+后端双重鉴权）

---

## 🛠️ 技术选型

### 后端

| 技术 | 用途 | 版本 |
|:-----|:-----|:----:|
| Java | 开发语言 | 17 |
| Spring Boot | 后端框架 | 3.2.5 |
| Maven | 项目构建 | 3.9+ |
| Spring Security | 认证授权 | 6.x |
| Spring Data JPA | ORM | 3.x |
| Spring AOP | 切面编程 | 6.x |
| jjwt | JWT 令牌 | 0.12.x |
| SpringDoc | API 文档 | 2.x |
| Lombok | 代码简化 | 1.18.x |

### 前端

| 技术 | 用途 | 版本 |
|:-----|:-----|:----:|
| Vue 3 | 前端框架 | 3.4+ |
| TypeScript | 类型安全 | 5.x |
| Vite | 构建工具 | 5.x |
| Element Plus | UI 组件库 | 2.x |
| Pinia | 状态管理 | 2.x |
| Vue Router | 前端路由 | 4.x |
| Axios | HTTP 客户端 | 1.x |
| ECharts | 数据可视化 | 5.x |

### 基础设施

| 技术 | 用途 | 版本 |
|:-----|:-----|:----:|
| MySQL | 关系型数据库 | 8.0 |
| Redis | 缓存/验证码 | 7.x |
| Neo4j | 图数据库 | 5.x |
| RabbitMQ | 消息队列 | 3.x |
| Docker | 容器化 | 最新 |

---

## 🏗️ 项目结构

```
wenwu-admin/                  # 后端（Maven 多模块）
├── admin-common/             # 公共模块
│   ├── aop/                  # AOP 切面（操作日志）
│   ├── context/              # ThreadLocal 用户上下文
│   ├── exception/            # 统一异常体系
│   ├── handler/              # 全局异常处理器
│   ├── model/                # 通用 DTO
│   └── enums/                # 枚举
├── admin-auth/               # 认证授权模块
│   ├── config/               # Spring Security 配置
│   ├── filter/               # JWT 过滤器
│   ├── annotation/           # @RequirePermission 注解
│   ├── aspect/               # 权限校验 AOP
│   ├── service/              # 登录 + Token 服务
│   └── repository/           # JPA 数据访问
├── admin-module-system/      # 业务模块
│   ├── controller/           # 9 个 REST 控制器
│   ├── service/              # 业务逻辑层
│   ├── repository/           # 数据访问层
│   ├── model/                # 实体 + DTO + VO
│   └── converter/            # 对象转换器
└── admin-web/                # Web 入口
    └── src/main/resources/   # 配置文件

wenwu-admin-frontend/         # 前端（Vue 3 + Vite）
├── src/
│   ├── router/               # 路由配置 + 导航守卫
│   ├── store/                # Pinia 状态管理
│   ├── layout/               # 布局组件
│   ├── views/                # 页面组件
│   │   ├── login/            # 登录页
│   │   ├── dashboard/        # 仪表盘
│   │   ├── artifact/         # 文物管理
│   │   ├── review/           # 内容审核
│   │   ├── kg/               # 知识图谱
│   │   ├── user/             # 用户管理
│   │   ├── role/             # 角色权限
│   │   └── log/              # 日志管理
│   └── utils/                # 工具类
└── package.json
```

---

## 🚀 快速启动

### 环境要求

- **Java** 17+
- **Node.js** 18+
- **Maven** 3.9+
- **MySQL** 8.0+
- **Redis** 7.x（可选，用于验证码和缓存）

### 第一步：启动基础设施（使用 Docker）

```bash
cd wenwu-admin
docker compose up -d
```

如果不用 Docker，请确保 MySQL 和 Redis 已启动。

### 第二步：初始化数据库

```bash
mysql -h 127.0.0.1 -u root -proot123 < 原型-HTML/db_init.sql
```

### 第三步：启动后端

```bash
cd wenwu-admin/admin-web
mvn spring-boot:run
```

后端默认运行在 `http://localhost:8080`
API 文档：`http://localhost:8080/swagger-ui.html`

### 第四步：启动前端

```bash
cd wenwu-admin-frontend
npm install
npm run dev
```

前端默认运行在 `http://localhost:5173`

### 第五步：登录系统

访问 `http://localhost:5173`，使用以下账号登录：

| 角色 | 用户名 | 密码 |
|:-----|:-------|:-----|
| 👑 超级管理员 | `admin` | `Admin123` |
| 🗄️ 数据管理员 | `data` | `Data123` |
| ✅ 内容审核员 | `review` | `Review123` |

---

## 📊 演示说明

即使不连接 Neo4j 和 RabbitMQ，系统的核心功能（文物管理、审核、用户管理、日志）仍可正常使用。Neo4j 同步失败不影响 MySQL 中的数据，失败记录可在后台查看和重试。

---

## 📦 交付物统计

| 分类 | 数量 |
|:-----|:----:|
| 后端 Java 文件 | 77 个 |
| 前端 Vue/TS 文件 | 20 个 |
| 设计文档 | 10 份 |
| 数据库表 | 19 张 |
| REST API 端点 | 30+ 个 |
| 总代码行数 | ~22,000 行 |

---

## 📝 许可

本项目为课程项目，仅供学习参考。
