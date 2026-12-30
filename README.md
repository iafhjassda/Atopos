# 大学成绩管理系统

《Java Web应用》课程设计项目。采用 **Spring Boot 4 + Vue 3** 前后端分离架构，面向高校教务场景实现成绩管理全流程。

## 一、功能概览

| 角色 | 主要功能 |
|---|---|
| 管理员 ADMIN | 专业/班级/学生/教师/课程/学期/教学班/账号维护，批量生成选课名单，成绩发布与退回，统计分析，公告与操作日志 |
| 教师 TEACHER | 我的授课班、成绩批量录入（自动换算总评/绩点/等级）、成绩提交、成绩分析 |
| 学生 STUDENT | 已发布成绩查询、成绩单与 GPA、班级/专业绩点排名、个人课表 |

核心业务流程：基础数据维护 → 创建教学班（课程+学期+教师） → 按行政班生成选课名单 → 教师录入成绩 → 提交锁定 → 管理员发布 → 学生查询与统计。

成绩状态机：`未录入 → 已录入 → 已提交 → 已发布`（管理员可退回为"成绩录入中"）。
总评 = 平时成绩 × 30% + 期末成绩 × 70%；绩点采用分段制；GPA 按学分加权计算。

## 二、技术栈

- 后端：Java 17、Spring Boot 4.0.0、Spring MVC、MyBatis Spring Boot Starter 4.0.0、Maven
- 前端：Vue 3.5、Vite 6、Element Plus 2.9、Vue Router 4、Pinia 2、Axios、ECharts 5
- 数据库：MySQL 8.0（utf8mb4）
- 认证：随机令牌 + 拦截器 + `@RequireRole` 角色注解；口令为固定盐值 + MD5 摘要

## 三、目录结构

```
大学成绩管理系统/
├── README.md
├── grade-backend/          Spring Boot 后端（不含 target）
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/univ/grade/
│       │   ├── common/     统一响应、分页、异常
│       │   ├── config/     Web 配置（CORS、拦截器）
│       │   ├── security/   令牌、上下文、鉴权注解与拦截器
│       │   ├── entity/     实体类
│       │   ├── vo/ dto/    展示对象与请求对象
│       │   ├── mapper/     MyBatis Mapper 接口（注解式动态 SQL）
│       │   ├── service/    业务逻辑
│       │   └── controller/ REST 接口
│       └── resources/application.yml
├── grade-frontend/         Vue 3 前端（不含 node_modules、dist）
│   ├── package.json、vite.config.js、index.html
│   └── src/
│       ├── api/ stores/ router/ layout/
│       ├── components/     EChart、CrudTable 等复用组件
│       └── views/          登录、看板、管理员、教师、学生页面
└── sql/
    ├── schema.sql          11 张表建表语句
    └── data.sql            全量测试数据
```

## 四、快速启动

1. 初始化数据库（Windows 命令行建议加字符集参数，避免中文乱码）：

```bash
mysql -uroot -p --default-character-set=utf8mb4 < sql/schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < sql/data.sql
```

2. 修改 `grade-backend/src/main/resources/application.yml` 中数据库连接为本机账号口令（默认 root/root、端口 3306）。

3. 启动后端（端口 8080，上下文 `/api`）：

```bash
cd grade-backend
mvn spring-boot:run
```

4. 启动前端（端口 5173，Vite 已将 `/api` 代理到后端）：

```bash
cd grade-frontend
npm install
npm run dev
```

5. 浏览器访问 `http://localhost:5173`。

## 五、演示账号

统一初始口令：`grade`

| 角色 | 账号 | 说明 |
|---|---|---|
| 管理员 | `admin` | 可体验全部管理端功能 |
| 教师 | `T2020004` | 曾雨桐，承担多个教学班 |
| 学生 | `2023010101` | 黄致远，计科2301 班 |

其他教师账号为工号 `T2020001` ~ `T2020012`，学生账号为学号，口令同上。

## 六、测试数据规模

4 个专业、8 个行政班、14 门课程、2 个学期、12 名教师、120 名学生、133 个账号、24 个教学班、**600 条成绩记录**；成绩覆盖未录入 / 已录入 / 已提交 / 已发布四种状态，并包含重修、缓考补录、不及格等业务情形，可支撑各功能场景的演示与验证。

## 七、主要接口

统一响应 `{code, message, data}`，列表返回 `{list, total, pageNum, pageSize}`。

- 认证：`POST /auth/login`、`GET /auth/info`、`POST /auth/logout`、`PUT /auth/password`
- 基础数据：`/majors`、`/classes`、`/students`、`/teachers`、`/courses`、`/semesters`、`/users`
- 开课：`/teaching-classes`（含 `/generate`、`/publish`、`/return`）
- 教师：`/teacher/classes`、`/teacher/scores`、`/teacher/analysis/{id}`
- 学生：`/student/scores`、`/transcript`、`/ranking`、`/timetable`
- 统计：`/stats/overview`、`/distribution`、`/major-average`、`/semester-trend`、`/score-status`、`/ranking`
- 公共：`/common/options`；公告与日志：`/notices`

## 八、说明

- 源代码压缩包不含 `target`、`node_modules`、`dist` 等构建产物。
- 源代码已上传 GitHub；AI 使用说明与对话记录按要求后续补充。

## 九、Docker 部署（推荐演示方式）

### 9.1 环境要求

Docker Engine / Docker Desktop 24+，且自带 Compose V2（命令为 `docker compose`，非旧版 `docker-compose`）。首次构建需要联网拉取基础镜像并下载 Maven/npm 依赖。

### 9.2 一键启动

在项目根目录（`docker-compose.yml` 所在目录）执行：

```bash
docker compose up -d --build
```

Compose 会依次完成：拉取 `mysql:8.0` 并**自动执行** `sql/schema.sql` 与 `sql/data.sql` 初始化全量测试数据 → 多阶段构建后端 jar → 多阶段构建前端产物并由 Nginx 托管 → 健康检查通过后启动前端。

首次构建约需数分钟（取决于网速），可用 `docker compose logs -f backend` 观察启动日志。

### 9.3 访问方式

| 地址 | 用途 |
|---|---|
| **http://localhost:8081** | 系统入口（前端页面，演示用这个） |
| http://localhost:8082/api | 后端接口（调试用，可选） |

前端 `/api` 请求由 Nginx **同源反向代理**到后端容器，因此不存在跨域问题，浏览器无需额外配置。演示账号与本地运行方式完全一致：管理员 `admin` / 教师 `T2020004` / 学生 `2023010101`，口令统一 `grade`。

> 端口选择说明：本机常见的 80、8080、3306 常被占用，故前端映射到 **8081**、后端映射到 **8082**，MySQL **不对外暴露端口**（仅容器网络内 `mysql:3306` 可访问）。如端口冲突，修改 `docker-compose.yml` 中 `ports` 左侧宿主机端口即可。

### 9.4 服务组成

| 服务 | 镜像 / 构建 | 职责 |
|---|---|---|
| `mysql` | `mysql:8.0` | 数据持久化（命名卷 `mysql-data`），utf8mb4 字符集，首次启动导入 600 条成绩记录 |
| `backend` | `grade-backend/Dockerfile` | Maven 3.9 + JDK 17 多阶段构建，运行 `eclipse-temurin:17-jre` |
| `frontend` | `grade-frontend/Dockerfile` | Node 22 构建 Vue 3，产物交 `nginx:1.27-alpine`，`nginx.conf` 处理 history 路由与 `/api` 反代 |

`application.yml` 中数据库连接使用 `${MYSQL_HOST:localhost}` 等**带默认值的环境变量**：本地开发不设任何变量仍连 `localhost:3306`，容器环境由 Compose 注入 `MYSQL_HOST=mysql`，同一份配置两处通用。`depends_on` 配合 `healthcheck` 保证「数据库就绪 → 后端就绪 → 前端启动」的顺序。

### 9.5 常用运维命令

```bash
docker compose ps                    # 查看服务状态与健康检查
docker compose logs -f backend       # 跟踪后端日志
docker compose restart backend       # 重启后端
docker compose down                  # 停止并移除容器（保留数据卷）
docker compose down -v               # 连数据卷一起删除，下次启动重新导入测试数据
docker compose up -d --build         # 修改源码后重新构建并启动
```

> 数据卷 `mysql-data` 已存在时，初始化脚本不会重复执行；若演示过程中改动了数据，用 `docker compose down -v` 可恢复到原始测试数据。

### 9.6 国内网络加速（构建慢/拉取超时时看这里）

首次构建有两处跨境网络开销，均已做优化：

**① Maven 依赖**：`grade-backend/docker-settings.xml` 配置了阿里云公共仓库镜像，构建阶段拷贝到容器内 `/root/.m2/settings.xml`，只作用于镜像构建，不污染宿主机全局 Maven 配置。实测直连 Maven 中央仓库会长时间卡住，换用该镜像后依赖下载稳定在百 kB/s 量级。

**② Docker Hub 基础镜像**：若 `docker pull` 报 `i/o timeout` 或 `TLS handshake timeout`，在 Docker Desktop → Settings → Docker Engine 的 `daemon.json` 中加入镜像加速器后重启：

```json
{
  "registry-mirrors": ["https://docker.1panel.live", "https://docker.m.daocloud.io"]
}
```

**③ 中文路径**：Compose 默认用当前目录名作项目名，若项目放在中文目录下会报 `project name must not be empty`。本项目已在 `docker-compose.yml` 顶部显式声明 `name: grade-management`，规避该问题。
