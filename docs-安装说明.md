# 毕业季文创众筹平台 - 软件安装与使用说明

## 一、项目概述

本项目是一个基于 Spring Boot + Vue 3 前后端分离架构的毕业季文创众筹平台，旨在通过"群体聚合需求+预收款众筹"模式，解决校园毕业季文创定制中"小批量成本高、个性化难满足"的痛点。

### 核心功能
- 项目发起与审核
- 众筹支持与模拟支付
- 进度跟踪与通知
- 用户管理与权限控制
- 数据统计与分析

### 角色说明
| 角色 | 说明 |
|------|------|
| 学生（student） | 浏览项目、支持众筹、查看订单 |
| 发起人（department） | 发起项目、管理项目、更新进度 |
| 管理员（admin） | 审核项目、用户管理、数据统计 |

---

## 二、环境要求

| 软件 | 版本要求 | 用途 |
|------|----------|------|
| JDK | 8 或 11 | 后端运行环境 |
| Maven | 3.6+ | 后端依赖管理 |
| Node.js | 16+ | 前端运行环境 |
| npm | 8+（随 Node.js 安装） | 前端依赖管理 |
| MySQL | 5.7 或 8.0 | 数据库 |

---

## 三、软件安装

### 3.1 安装 JDK 8

1. 访问 Oracle 官网或 Adoptium 下载 JDK 8
2. 运行安装程序，按提示完成安装
3. 配置环境变量：
   - 新建系统变量 `JAVA_HOME`，值为 JDK 安装路径（如 `C:\Program Files\Java\jdk1.8.0_xxx`）
   - 编辑 `Path` 变量，添加 `%JAVA_HOME%\bin`
4. 验证安装：
   ```bash
   java -version
   ```
   输出应包含 `java version "1.8.x"` 字样

### 3.2 安装 Maven

1. 访问 [Maven 官网](https://maven.apache.org/download.cgi) 下载 Binary zip 包
2. 解压到指定目录（如 `C:\apache-maven-3.9.x`）
3. 配置环境变量：
   - 新建系统变量 `MAVEN_HOME`，值为 Maven 安装路径
   - 编辑 `Path` 变量，添加 `%MAVEN_HOME%\bin`
4. 验证安装：
   ```bash
   mvn -version
   ```

### 3.3 安装 Node.js

1. 访问 [Node.js 官网](https://nodejs.org/) 下载 LTS 版本（推荐 18.x 或 20.x）
2. 运行安装程序，按提示完成安装
3. 验证安装：
   ```bash
   node -v
   npm -v
   ```

### 3.4 安装 MySQL

1. 访问 [MySQL 官网](https://dev.mysql.com/downloads/mysql/) 下载 MySQL 5.7 或 8.0
2. 运行安装程序，选择 **Server only** 或 **Developer Default** 模式
3. 设置 root 用户密码（默认配置中密码为 `123456`，可根据需要修改）
4. 验证安装：
   ```bash
   mysql -u root -p
   ```

---

## 四、数据库初始化

### 4.1 创建数据库

方式一：使用命令行

```bash
mysql -u root -p
```

进入 MySQL 后执行 SQL 脚本：

```sql
source E:\IdeaProjects\CICP\数据库设计.sql
```

方式二：使用 Navicat / MySQL Workbench 等图形化工具

1. 打开工具，连接到本地 MySQL
2. 运行 `数据库设计.sql` 脚本
3. 确认创建成功

### 4.2 验证数据库

```sql
USE crowdfunding_db;
SHOW TABLES;
```

应看到以下数据表：

| 表名 | 说明 |
|------|------|
| user | 用户表 |
| project | 项目表 |
| supporter | 支持者表 |
| progress | 进度表 |
| orders | 订单表 |
| message | 消息表 |
| department | 院系表 |
| system_config | 系统配置表 |

### 4.3 修改数据库密码（如与默认不同）

如果 MySQL root 密码不是 `123456`，需要修改后端配置文件：

编辑 `backend/src/main/resources/application.yml`，找到以下部分并修改密码：

```yaml
datasource:
  druid:
    username: root
    password: 你的密码
```

---

## 五、后端启动

### 5.1 方式一：使用 IDEA 运行（推荐）

1. 打开 IntelliJ IDEA
2. 选择 **File → Open**，打开 `backend` 文件夹
3. 等待 Maven 自动下载依赖（首次可能需要几分钟）
4. 找到 `src/main/java/com/example/crowdfunding/CrowdfundingApplication.java`
5. 右键点击该文件，选择 **Run 'CrowdfundingApplication'**
6. 控制台出现 `Started CrowdfundingApplication` 即表示启动成功

### 5.2 方式二：使用命令行运行

```bash
cd E:\IdeaProjects\CICP\backend
mvn clean package -DskipTests
java -jar target/crowdfunding-0.0.1-SNAPSHOT.jar
```

### 5.3 验证后端

浏览器访问：http://localhost:8080/api/test

返回 JSON 数据即表示后端运行正常。

### 5.4 后端配置说明

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| 服务端口 | 8080 | 可在 application.yml 中修改 |
| 上下文路径 | /api | 所有接口前缀 |
| 数据库地址 | localhost:3306 | MySQL 连接地址 |
| 数据库名 | crowdfunding_db | 数据库名称 |
| JWT 密钥 | <通过 JWT_SECRET 环境变量设置> | Token 签名密钥 |
| Token 过期时间 | 604800 秒（7天） | 登录有效期 |
| 文件上传路径 | uploads/ | 项目根目录下的 uploads 文件夹 |
| 最大文件大小 | 5MB | 单个文件上传限制 |

---

## 六、前端启动

### 6.1 安装依赖

```bash
cd E:\IdeaProjects\CICP\frontend
npm install
```

> 如果下载速度慢，可以使用淘宝镜像：
> ```bash
> npm config set registry https://registry.npmmirror.com
> npm install
> ```

### 6.2 启动开发服务器

```bash
npm run dev
```

启动成功后，终端会显示访问地址，通常为：
- 本地访问：http://localhost:5173
- 局域网访问：http://<你的IP>:5173

### 6.3 前端配置说明

| 配置项 | 默认值 | 说明 |
|--------|--------|------|
| 开发服务器端口 | 5173 | 可在 vite.config.js 中修改 |
| API 代理 | /api → http://localhost:8080 | 开发环境自动代理到后端 |
| 请求超时 | 10000ms | Axios 请求超时时间 |

---

## 七、系统访问

### 7.1 访问地址

| 端 | 地址 | 说明 |
|----|------|------|
| 前端 | http://localhost:5173 | Vue 前端页面 |
| 后端 API | http://localhost:8080/api | Spring Boot 接口 |
| 文件访问 | http://localhost:8080/api/file/xxx | 上传的文件 |

### 7.2 默认账号

| 角色 | 用户名 | 密码 | 说明 |
|------|--------|------|------|
| 管理员 | admin | admin123 | 系统管理员，拥有全部权限 |
| 学生 | 202200000001 | 123456 | 测试学生账号 |
| 学生 | 202206110135 | 123456 | 测试学生账号 |
| 发起人 | dept001 | 123456 | 院系代表，可发起项目 |

> 密码采用 MD5 加密存储，可在数据库中直接查看。

---

## 八、功能使用说明

### 8.1 普通用户（学生）

#### 注册与登录
1. 访问首页，点击 **注册** 按钮
2. 填写用户名（学号）、密码、真实姓名、院系、年级、手机号等信息
3. 注册成功后使用账号登录

#### 浏览项目
1. 首页展示轮播图和热门项目
2. 点击 **项目列表** 查看所有众筹项目
3. 支持按状态、院系等条件筛选

#### 支持项目
1. 点击项目卡片进入详情页
2. 查看项目描述、目标金额、当前进度等信息
3. 选择支持数量，点击 **立即支持**
4. 系统生成订单并完成模拟支付

#### 个人中心
- **我的支持**：查看已支持的项目及支付状态
- **我的订单**：查看订单详情和物流信息
- **消息中心**：接收系统通知（审核结果、众筹结果、进度更新等）
- **账户设置**：修改个人信息、密码、收货地址、头像

### 8.2 发起人（院系代表）

#### 发起项目
1. 登录后点击 **发起项目**
2. 填写项目名称、描述、单价、目标金额、最低成团人数、众筹周期等
3. 上传设计图
4. 提交后等待管理员审核

#### 管理项目
1. **我的项目**：查看已发起的项目列表及状态
2. 审核通过的项目进入众筹中状态
3. 众筹成功后可更新进度

#### 更新进度
1. 进入项目详情页或我的项目
2. 点击 **更新进度**
3. 选择进度阶段（设计稿确认 / 生产中 / 发货）
4. 填写进度描述，发货阶段需填写物流单号

### 8.3 管理员

#### 数据统计
- 查看平台总览数据（用户数、项目数、众筹金额等）
- 查看项目状态分布图表
- 查看热门项目排名

#### 项目审核
1. 查看待审核项目列表
2. 查看项目详情（设计图、描述、定价等）
3. 选择 **通过** 或 **驳回**
4. 驳回时需填写审核意见

#### 用户管理
- 查看所有用户列表
- 搜索/筛选用户
- 禁用/启用用户账号

---

## 九、常见问题

### 9.1 后端启动失败

**问题：端口 8080 被占用**

解决：修改 `application.yml` 中的 `server.port` 为其他端口（如 8081），同时修改前端 `vite.config.js` 中的代理目标。

**问题：数据库连接失败**

解决：
1. 确认 MySQL 服务已启动
2. 确认数据库 `crowdfunding_db` 已创建
3. 检查 `application.yml` 中的数据库用户名和密码是否正确

**问题：Maven 依赖下载失败**

解决：配置国内 Maven 镜像，编辑 `~/.m2/settings.xml`，添加阿里云镜像：

```xml
<mirrors>
  <mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <name>Aliyun Maven</name>
    <url>https://maven.aliyun.com/repository/public</url>
  </mirror>
</mirrors>
```

### 9.2 前端启动失败

**问题：npm install 报错**

解决：
1. 删除 `node_modules` 文件夹和 `package-lock.json`
2. 清除 npm 缓存：`npm cache clean --force`
3. 重新执行 `npm install`

**问题：前端无法连接后端**

解决：
1. 确认后端已启动且运行在 8080 端口
2. 检查 `vite.config.js` 中的代理配置是否正确
3. 浏览器 F12 打开开发者工具，查看 Network 面板中的请求状态

### 9.3 文件上传失败

**问题：上传图片后无法显示**

解决：
1. 确认 `uploads` 目录存在且有写入权限
2. 检查 `application.yml` 中的文件上传路径配置
3. 确认文件大小不超过 5MB 限制

### 9.4 登录相关问题

**问题：注册后无法登录**

解决：
1. 确认密码输入正确（区分大小写）
2. 检查数据库中用户记录是否创建成功
3. 确认后端服务正常运行

**问题：Token 过期**

解决：Token 默认有效期为 7 天，过期后需重新登录。可在 `application.yml` 中修改 `jwt.expiration` 调整有效期。

---

## 十、项目打包部署（可选）

### 10.1 后端打包

```bash
cd backend
mvn clean package -DskipTests
```

生成的 JAR 文件位于 `target/crowdfunding-0.0.1-SNAPSHOT.jar`

运行：
```bash
java -jar target/crowdfunding-0.0.1-SNAPSHOT.jar
```

### 10.2 前端打包

```bash
cd frontend
npm run build
```

生成的静态文件位于 `dist` 目录，可部署到 Nginx 或其他静态服务器。

### 10.3 Nginx 配置示例

```nginx
server {
    listen 80;
    server_name your-domain.com;

    # 前端静态文件
    location / {
        root /path/to/frontend/dist;
        try_files $uri $uri/ /index.html;
    }

    # 后端 API 代理
    location /api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

---

## 十一、技术栈清单

### 后端
| 技术 | 版本 | 用途 |
|------|------|------|
| Spring Boot | 2.7.15 | 核心框架 |
| MyBatis | 2.2.2 | 持久层框架 |
| MySQL Connector | 8.0.33 | 数据库驱动 |
| Druid | 1.2.8 | 数据库连接池 |
| Lombok | 1.18.24 | 代码简化 |
| Hutool | 5.8.11 | 工具类库 |
| JWT (jjwt) | 0.9.1 | Token 认证 |

### 前端
| 技术 | 版本 | 用途 |
|------|------|------|
| Vue | 3.4.21 | 核心框架 |
| Vite | 5.1.6 | 构建工具 |
| Element Plus | 2.6.3 | UI 组件库 |
| Vue Router | 4.3.0 | 路由管理 |
| Pinia | 2.1.7 | 状态管理 |
| Axios | 1.6.7 | HTTP 请求 |
| ECharts | 6.0.0 | 数据可视化 |

---

## 十二、项目结构说明

```
CICP/
├── backend/                          # 后端项目
│   ├── src/main/java/com/example/crowdfunding/
│   │   ├── controller/               # 控制器层（接口入口）
│   │   ├── service/                  # 业务逻辑层
│   │   │   └── impl/                 # 业务实现类
│   │   ├── mapper/                   # 数据访问层（MyBatis 接口）
│   │   ├── entity/                   # 数据库实体类
│   │   ├── dto/                      # 数据传输对象
│   │   ├── vo/                       # 视图返回对象
│   │   ├── common/                   # 公共类（统一返回结果等）
│   │   ├── config/                   # 配置类（CORS、Web 配置等）
│   │   ├── exception/                # 异常处理
│   │   ├── utils/                    # 工具类（JWT、MD5）
│   │   ├── task/                     # 定时任务
│   │   └── CrowdfundingApplication.java  # 启动类
│   ├── src/main/resources/
│   │   ├── mapper/                   # MyBatis XML 映射文件
│   │   ├── sql/                      # 数据库变更脚本
│   │   └── application.yml           # 应用配置文件
│   ├── uploads/                      # 文件上传目录
│   └── pom.xml                       # Maven 依赖配置
│
├── frontend/                         # 前端项目
│   ├── src/
│   │   ├── api/                      # API 接口封装
│   │   ├── assets/                   # 静态资源（CSS、图片）
│   │   ├── components/               # 公共组件
│   │   ├── config/                   # 配置文件
│   │   ├── router/                   # 路由配置
│   │   ├── stores/                   # Pinia 状态管理
│   │   ├── utils/                    # 工具函数
│   │   ├── views/                    # 页面组件
│   │   │   ├── admin/                # 管理员页面
│   │   │   ├── creator/              # 发起人页面
│   │   │   └── user/                 # 普通用户页面
│   │   ├── App.vue                   # 根组件
│   │   └── main.js                   # 入口文件
│   ├── index.html                    # HTML 模板
│   ├── package.json                  # 依赖配置
│   └── vite.config.js                # Vite 配置
│
├── 数据库设计.sql                     # 数据库建表脚本
├── 技术架构说明.md                    # 技术架构文档
└── README.md                         # 项目说明文档
```

---

## 十三、API 接口说明

### 用户模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/user/register | POST | 用户注册 |
| /api/user/login | POST | 用户登录 |
| /api/user/info | GET | 获取用户信息 |
| /api/user/update | PUT | 更新用户信息 |
| /api/user/change-password | PUT | 修改密码 |
| /api/user/list | GET | 用户列表（管理员） |
| /api/user/disable/{id} | PUT | 禁用用户（管理员） |

### 项目模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/project/list | GET | 项目列表 |
| /api/project/detail/{id} | GET | 项目详情 |
| /api/project/create | POST | 创建项目 |
| /api/project/update | PUT | 更新项目 |
| /api/project/audit | PUT | 审核项目（管理员） |
| /api/project/my | GET | 我的项目 |

### 众筹支持模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/support/create | POST | 创建支持 |
| /api/support/my | GET | 我的支持记录 |

### 订单模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/order/list | GET | 订单列表 |
| /api/order/my | GET | 我的订单 |

### 进度模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/progress/create | POST | 创建进度 |
| /api/progress/list/{projectId} | GET | 项目进度列表 |

### 消息模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/message/list | GET | 消息列表 |
| /api/message/read/{id} | PUT | 标记已读 |
| /api/message/unread-count | GET | 未读消息数 |

### 统计模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/statistics/overview | GET | 数据概览 |
| /api/statistics/project-status | GET | 项目状态分布 |
| /api/statistics/ranking | GET | 项目排名 |

### 文件模块
| 接口 | 方法 | 说明 |
|------|------|------|
| /api/file/upload | POST | 文件上传 |

---

## 十四、安全说明

- 密码采用 MD5 加密存储
- 接口采用 JWT Token 认证
- 前端路由守卫控制页面访问权限
- 后端拦截器验证 Token 有效性
- SQL 参数化查询防止注入
- 文件上传进行类型和大小校验

> **注意**：本项目仅用于毕业设计学习交流，MD5 加密在生产环境中应替换为 BCrypt 等更安全的加密方式。
