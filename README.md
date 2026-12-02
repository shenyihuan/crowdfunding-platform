<div align="center">

[简体中文](./README.md) · [English](./README.en.md)

# 🎓 毕业季文创众筹平台

**一个完整的全栈众筹平台 —— 学生发起文创项目，院系审核，用户支持，后台统计一条龙。**

![Java](https://img.shields.io/badge/Java-8-007396?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.15-6DB33F?logo=springboot)
![Vue](https://img.shields.io/badge/Vue-3.4-4FC08D?logo=vue.js)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

[功能特性](#-功能特性) · [技术栈](#-技术栈) · [快速开始](#-快速开始) · [系统截图](#-系统截图) · [API 一览](#-api-一览)

</div>

---

> 本项目是本科毕业设计，采用 **Spring Boot + Vue 3 前后端分离** 架构，包含完整的用户端、创作者端、管理员端，以及 JWT 认证、订单/支付模拟、消息通知、定时状态检查、数据统计等模块。代码结构清晰，适合作为 Java 全栈入门的完整示例。

---

## 📸 系统截图

**首页** · **登录** · **注册**

| 首页 | 登录 | 注册 |
|:---:|:---:|:---:|
| ![首页](./docs/screenshots/首页.jpg) | ![登录](./docs/screenshots/登录页.jpg) | ![注册](./docs/screenshots/注册页.jpg) |

**项目列表** · **项目详情** · **发起项目**

| 项目列表 | 项目详情 | 发起项目 |
|:---:|:---:|:---:|
| ![项目列表](./docs/screenshots/项目列表.png) | ![项目详情](./docs/screenshots/项目详情.jpeg) | ![发起项目](./docs/screenshots/发起项目.png) |

**后台管理** · **项目审核** · **消息中心**

| 后台管理 | 项目审核 | 消息中心 |
|:---:|:---:|:---:|
| ![后台管理](./docs/screenshots/后台管理.png) | ![项目审核](./docs/screenshots/项目审核.png) | ![消息中心](./docs/screenshots/消息中心.png) |

**系统流程图**

![流程图](./docs/screenshots/流程图.png)

---

## ✨ 功能特性

平台有 3 种角色：**学生（creator/user）**、**院系代表（department）**、**管理员（admin）**。

| 模块 | 主要功能 |
|---|---|
| 👤 用户认证与管理 | 注册、登录（JWT）、资料/密码修改；管理员用户列表、启停、重置密码 |
| 📁 项目管理 | 创建/编辑/删除、提交审核、院系审核、标记成功、列表/详情/我的项目/待审核 |
| 💰 众筹支持 | 支持项目、模拟支付、我的支持、项目支持者列表 |
| 📦 订单管理 | 我的订单、项目订单、详情、物流、退款、确认收货 |
| 📈 进度跟踪 | 创建/更新/删除项目进展，时间线展示 |
| 🔔 消息通知 | 消息列表、未读计数、标记已读、全部已读、删除 |
| 📊 数据统计 | 平台统计、热门项目排行、个人统计（ECharts 图表） |
| 🖼 文件上传 | 通用图片上传、头像上传 |
| ⏰ 定时任务 | 自动检查众筹状态，到期自动标记 |

---

## 🛠 技术栈

**后端**

| 技术 | 版本 | 用途 |
|---|---|---|
| Java | 8 | 语言 |
| Spring Boot | 2.7.15 | 应用框架 |
| MyBatis | 2.2.2 | 持久层 |
| MySQL | 5.7 / 8.0 | 数据库 |
| Druid | 1.2.8 | 连接池 |
| Lombok | 1.18.24 | 简化代码 |
| Hutool | 5.8.11 | 工具类库 |
| jjwt | 0.9.1 | JWT 认证 |

**前端**

| 技术 | 版本 | 用途 |
|---|---|---|
| Vue | 3.4 | 框架 |
| Vite | 5.1 | 构建工具 |
| Element Plus | 2.6 | UI 组件库 |
| Vue Router | 4.3 | 路由 |
| Pinia | 2.1 | 状态管理 |
| Axios | 1.6 | HTTP 请求 |
| ECharts | 6.0 | 数据图表 |

---

## 🚀 快速开始

### 环境要求

- JDK 8 · Maven 3.6+ · Node.js 16+ · MySQL 5.7 或 8.0

### 1. 初始化数据库

```bash
mysql -u root -p < 数据库设计.sql
```

脚本会创建 `crowdfunding_db` 数据库、8 张表，并插入演示数据（院系、管理员、测试账号、示例项目）。

### 2. 配置后端

后端配置在 `backend/src/main/resources/application.yml`。**密码和 JWT 密钥均通过环境变量读取**，不写死在代码里：

```bash
export DB_USERNAME=root
export DB_PASSWORD=你的MySQL密码
export JWT_SECRET=一个足够长的随机密钥
```

也可以直接编辑 `application.yml`（用 `application.example.yml` 作参考）。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

启动后访问 `http://localhost:8080/api/test/hello` 验证，应返回 JSON 测试信息。

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

打开 `http://localhost:5173`。开发模式下 `/api` 请求自动代理到后端 `:8080`。

### 演示账号

| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | `admin` | `admin123` |
| 院系代表 | `dept001` | `123456` |
| 学生 | `202200000001` | `123456` |

> ⚠️ 这些是**演示账号**，密码用 MD5 存储（见 `数据库设计.sql`）。生产环境请改用 BCrypt 并更换所有默认口令。

---

## 📁 项目结构

```
crowdfunding-platform/
├── backend/                         # Spring Boot 后端
│   └── src/main/java/com/example/crowdfunding/
│       ├── controller/              # 9 个控制器（用户/项目/订单/支持/进度/消息/统计/文件/测试）
│       ├── service/ + impl/         # 业务逻辑
│       ├── mapper/ + resources/mapper/*.xml   # MyBatis 数据访问
│       ├── entity/ dto/ vo/         # 实体 / 入参 / 出参
│       ├── common/                  # 统一返回 Result / PageResult / ResultCode
│       ├── config/ exception/ utils/ task/    # 跨域、异常处理、JWT/MD5、定时任务
│       └── resources/
│           ├── application.yml      # 主配置
│           └── application.example.yml # 配置示例
├── frontend/                        # Vue 3 前端
│   └── src/
│       ├── views/                   # 页面（user/ creator/ admin/）
│       ├── components/              # 布局、轮播、头像上传
│       ├── api/                     # 9 个模块的 API 封装
│       ├── router/ stores/ utils/   # 路由 / Pinia / 工具
│       └── config/                  # API 地址配置
├── docs/screenshots/                # 系统截图与流程图
├── 数据库设计.sql                   # 建库建表 + 演示数据
└── docs-安装说明.md                 # 详细安装与环境说明
```

---

## 🔌 API 一览

均带 `/api` 前缀，除登录注册外需携带 JWT（`Authorization` 头）。

| 模块 | 主要接口 |
|---|---|
| 用户 `/user` | `POST /register`、`POST /login`、`GET /info`、`PUT /update`、`PUT /password`、管理员 `/list` `/status` `/reset-password/{id}` |
| 项目 `/project` | `POST /create`、`PUT /update/{id}`、`DELETE /delete/{id}`、`POST /submit/{id}`、`POST /audit/{id}`、`GET /list` `/detail/{id}` `/my` `/pending` |
| 支持 `/support` | `POST /create`、`POST /pay/{id}`、`GET /my` `/project/{id}` |
| 订单 `/order` | `GET /my` `/project/{id}` `/detail/{id}`、`POST /logistics/{id}` `/refund/{id}` `/confirm-receipt/{id}` |
| 进度 `/progress` | `POST /create`、`PUT /update/{id}`、`DELETE /delete/{id}`、`GET /project/{id}` |
| 消息 `/message` | `GET /my` `/unread-count`、`PUT /read/{id}` `/read-all`、`DELETE /delete/{id}` |
| 统计 `/statistics` | `GET /platform` `/hot-projects` `/my` |
| 文件 `/file` | `POST /upload`、`POST /upload-avatar` |

> 完整参数以 Controller 源码为准（`backend/src/main/java/.../controller/`）。

---

## 📄 License

[MIT](./LICENSE) — 可自由用于学习与个人展示。

<div align="center">

**如果这个项目帮到了你，给个 ⭐ Star 吧～**

</div>
