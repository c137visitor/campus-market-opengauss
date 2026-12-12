# 校园二手集市 — WEB 应用项目

基于国产数据库 **openGauss** 的校园二手交易平台。学生可发布闲置物品、浏览搜索、收藏、下单购买，
卖家确认后完成交易；管理员负责用户封禁、商品管理、举报处理与平台统计。

> 源码仓库：https://github.com/c137visitor/campus-market-opengauss

## 技术栈

| 层 | 技术 |
|---|---|
| 前端 | Vue 3 + Vite + Element Plus + Axios |
| 后端 | Spring Boot 3 + MyBatis-Plus + JWT + BCrypt |
| 数据库 | openGauss 7.0.0（quay.io 官方镜像，PostgreSQL 兼容） |
| 部署 | Docker Compose（nginx + 后端 + openGauss 三容器） |

## 目录结构

```
web/
├── db/init.sql            数据库初始化脚本（表/约束/索引/视图/触发器/存储过程/分类数据）
├── backend/               Spring Boot 后端
├── frontend/              Vue 3 前端
├── docker-compose.yml     一键部署编排
└── 实验报告.md            课程实验报告
```

## 数据库设计亮点

- **6 张表**：users / category / goods / favorite / orders / report
- **约束**：主外键（含级联删除）、唯一约束（用户名/订单号/防重复收藏/防重复举报）、CHECK 约束（价格、状态、角色）
- **索引**：商品（卖家/分类/状态/价格/时间）、订单（买家/卖家）、举报（商品）
- **视图**：商品详情视图、订单详情视图、举报详情视图、分类销售统计视图、卖家统计视图、热门商品视图
- **触发器**：
  - `trg_report_auto_off` — 同一商品待处理举报 ≥ 3 条自动下架
  - `trg_check_self_buy` — 数据库层禁止购买自己发布的商品
- **存储过程**：
  - `proc_create_order` — 事务 + `SELECT ... FOR UPDATE` 行锁下单，防止并发一物多卖
  - `proc_cancel_order` — 取消订单并自动重新上架商品

## 快速开始

### 方式一：Docker Compose 一键部署（推荐）

> 说明：后端镜像采用"预编译 jar"封装（国内网络无法稳定拉取 Maven 基础镜像），
> 构建前需在宿主机用 Maven 打包一次；若网络可达 Docker Hub，可将
> `backend/Dockerfile.multistage` 覆盖为 `Dockerfile`（多阶段构建，无需预编译）。

```bash
# 1. 宿主机打包后端 (需已安装 JDK 17 + Maven)
cd backend && mvn package -DskipTests && cd ..

# 2. 一键构建并启动三容器
docker compose up -d --build
```

启动后访问 http://localhost （前端），后端 API 在 http://localhost:8080/api 。

### 方式二：本地开发

1. 启动数据库：

```bash
docker run -d --name opengauss -p 5432:5432 \
  -e GS_PASSWORD='Market@2024' -e GS_USERNAME=market -e GS_DBNAME=campus_market \
  quay.io/opengauss/opengauss-server:7.0.0-RC3.B025
```

2. 初始化数据库（容器就绪后执行；注意 gsql 需全路径且位于 opengauss 用户环境）：

```bash
# 先创建业务库（如不存在）
docker exec opengauss sh -c 'LD_LIBRARY_PATH=/usr/local/opengauss/lib /usr/local/opengauss/bin/gsql -U market -W "Market@2024" -d postgres -c "CREATE DATABASE campus_market OWNER market;"'
# 再执行建表脚本
docker exec -i opengauss sh -c 'LD_LIBRARY_PATH=/usr/local/opengauss/lib /usr/local/opengauss/bin/gsql -U market -W "Market@2024" -d campus_market' < db/init.sql
```

3. 启动后端（默认连 localhost:5432）：

```bash
cd backend && mvn spring-boot:run
```

4. 启动前端（代理 /api 到 8080）：

```bash
cd frontend && npm install && npm run dev
```

访问 http://localhost:5173 。

## 演示账号

| 账号 | 密码 | 角色 |
|---|---|---|
| admin | admin123 | 管理员 |
| zhangsan ~ zhaoliu | 123456 | 学生 |

首次启动后端时自动初始化演示账号与 15 件演示商品。

## 演示建议（并发锁效果）

打开两个浏览器分别登录不同学生账号，同时对同一件在售商品点击"立即购买"，
由于存储过程 `proc_create_order` 中的行锁，只会有一人下单成功 —— 这就是
`SELECT ... FOR UPDATE` 防止"一物多卖"的效果。
