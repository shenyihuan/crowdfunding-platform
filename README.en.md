<div align="center">

[简体中文](./README.md) · [English](./README.en.md)

# 🎓 Graduation Crowdfunding Platform

**A complete full-stack crowdfunding platform — students launch creative projects, departments review them, backers support them, and admins see it all in dashboards.**

![Java](https://img.shields.io/badge/Java-8-007396?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.15-6DB33F?logo=springboot)
![Vue](https://img.shields.io/badge/Vue-3.4-4FC08D?logo=vue.js)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)

[Features](#-features) · [Tech Stack](#-tech-stack) · [Quick Start](#-quick-start) · [Screenshots](#-screenshots) · [API](#-api)

</div>

---

> Built as an undergraduate capstone project, this app uses a **Spring Boot + Vue 3 front/back separation** architecture. It includes complete user, creator and admin sides, plus JWT authentication, simulated orders/payments, notifications, scheduled status checks and statistics. The clean code structure makes it a solid full-stack Java learning example.

---

## 📸 Screenshots

**Home** · **Login** · **Register**

| Home | Login | Register |
|:---:|:---:|:---:|
| ![Home](./docs/screenshots/首页.jpg) | ![Login](./docs/screenshots/登录页.jpg) | ![Register](./docs/screenshots/注册页.jpg) |

**Project list** · **Detail** · **Create project**

| Project list | Detail | Create project |
|:---:|:---:|:---:|
| ![Project list](./docs/screenshots/项目列表.png) | ![Detail](./docs/screenshots/项目详情.jpeg) | ![Create](./docs/screenshots/发起项目.png) |

**Admin** · **Audit** · **Notifications**

| Admin | Audit | Notifications |
|:---:|:---:|:---:|
| ![Admin](./docs/screenshots/后台管理.png) | ![Audit](./docs/screenshots/项目审核.png) | ![Notifications](./docs/screenshots/消息中心.png) |

**System flow chart**

![Flow chart](./docs/screenshots/流程图.png)

---

## ✨ Features

The platform has 3 roles: **student (creator/user)**, **department representative**, and **admin**.

| Module | Highlights |
|---|---|
| 👤 Auth & users | Register, login (JWT), profile / password update; admin user list, enable/disable, password reset |
| 📁 Projects | Create / edit / delete, submit for review, department audit, mark successful, list / detail / mine / pending |
| 💰 Backing | Back a project, simulated payment, my backing list, project backers |
| 📦 Orders | My orders, project orders, detail, logistics, refund, confirm receipt |
| 📈 Progress | Create / update / delete project updates, displayed as a timeline |
| 🔔 Notifications | Message list, unread count, mark as read (single / all), delete |
| 📊 Statistics | Platform stats, hot project ranking, personal stats (ECharts) |
| 🖼 File upload | Generic image upload, avatar upload |
| ⏰ Scheduled task | Auto-check crowdfunding status and mark expired projects |

---

## 🛠 Tech Stack

**Backend**

| Tech | Version | Use |
|---|---|---|
| Java | 8 | Language |
| Spring Boot | 2.7.15 | Application framework |
| MyBatis | 2.2.2 | Persistence |
| MySQL | 5.7 / 8.0 | Database |
| Druid | 1.2.8 | Connection pool |
| Lombok | 1.18.24 | Boilerplate reduction |
| Hutool | 5.8.11 | Utilities |
| jjwt | 0.9.1 | JWT auth |

**Frontend**

| Tech | Version | Use |
|---|---|---|
| Vue | 3.4 | Framework |
| Vite | 5.1 | Build tool |
| Element Plus | 2.6 | UI components |
| Vue Router | 4.3 | Routing |
| Pinia | 2.1 | State management |
| Axios | 1.6 | HTTP client |
| ECharts | 6.0 | Charts |

---

## 🚀 Quick Start

### Requirements

- JDK 8 · Maven 3.6+ · Node.js 16+ · MySQL 5.7 or 8.0

### 1. Initialize the database

```bash
mysql -u root -p < 数据库设计.sql
```

This creates the `crowdfunding_db` database, 8 tables and demo data (departments, admin, test accounts, sample projects).

### 2. Configure the backend

Config lives in `backend/src/main/resources/application.yml`. **The password and JWT secret are read from environment variables**, never hardcoded:

```bash
export DB_USERNAME=root
export DB_PASSWORD=your_mysql_password
export JWT_SECRET=a_long_random_secret
```

You can also edit `application.yml` directly (use `application.example.yml` as a reference).

### 3. Start the backend

```bash
cd backend
mvn spring-boot:run
```

Verify at `http://localhost:8080/api/test/hello` — a JSON test message should be returned.

### 4. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. In dev mode `/api` requests are proxied to the backend on `:8080`.

### Demo accounts

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Department | `dept001` | `123456` |
| Student | `202200000001` | `123456` |

> ⚠️ These are **demo accounts** with MD5-stored passwords (see `数据库设计.sql`). In production, switch to BCrypt and replace all default credentials.

---

## 📁 Project Structure

```
crowdfunding-platform/
├── backend/                         # Spring Boot backend
│   └── src/main/java/com/example/crowdfunding/
│       ├── controller/              # 9 controllers (user/project/order/support/progress/message/stats/file/test)
│       ├── service/ + impl/         # Business logic
│       ├── mapper/ + resources/mapper/*.xml   # MyBatis data access
│       ├── entity/ dto/ vo/         # Entities / request / response objects
│       ├── common/                  # Result / PageResult / ResultCode
│       ├── config/ exception/ utils/ task/    # CORS, error handling, JWT/MD5, scheduler
│       └── resources/
│           ├── application.yml      # Main config
│           └── application.example.yml # Config example
├── frontend/                        # Vue 3 frontend
│   └── src/
│       ├── views/                   # Pages (user/ creator/ admin/)
│       ├── components/              # Layouts, carousel, avatar upload
│       ├── api/                     # API wrappers for 9 modules
│       ├── router/ stores/ utils/   # Router / Pinia / helpers
│       └── config/                  # API address config
├── docs/screenshots/                # Screenshots and flow chart
├── 数据库设计.sql                   # Schema + demo data
└── docs-安装说明.md                 # Detailed setup guide
```

---

## 🔌 API Overview

All endpoints are prefixed with `/api`; all except login/register require a JWT in the `Authorization` header.

| Module | Main endpoints |
|---|---|
| User `/user` | `POST /register`, `POST /login`, `GET /info`, `PUT /update`, `PUT /password`; admin `/list`, `/status`, `/reset-password/{id}` |
| Project `/project` | `POST /create`, `PUT /update/{id}`, `DELETE /delete/{id}`, `POST /submit/{id}`, `POST /audit/{id}`, `GET /list` `/detail/{id}` `/my` `/pending` |
| Support `/support` | `POST /create`, `POST /pay/{id}`, `GET /my` `/project/{id}` |
| Order `/order` | `GET /my` `/project/{id}` `/detail/{id}`, `POST /logistics/{id}` `/refund/{id}` `/confirm-receipt/{id}` |
| Progress `/progress` | `POST /create`, `PUT /update/{id}`, `DELETE /delete/{id}`, `GET /project/{id}` |
| Message `/message` | `GET /my` `/unread-count`, `PUT /read/{id}` `/read-all`, `DELETE /delete/{id}` |
| Statistics `/statistics` | `GET /platform` `/hot-projects` `/my` |
| File `/file` | `POST /upload`, `POST /upload-avatar` |

> See the Controller sources for full parameters (`backend/src/main/java/.../controller/`).

---

## 📄 License

[MIT](./LICENSE) — free for learning and personal showcases.

<div align="center">

**If this project helped you, give it a ⭐ Star!**

</div>
