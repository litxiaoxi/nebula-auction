<p align="center">
  <img src="./logo-wide.jpg" alt="星云拍场" width="480" />
</p>

<h1 align="center">星云拍场 — 在线拍卖系统</h1>

<p align="center">
  基于 Spring Cloud 微服务架构的在线竞拍平台，支持商品拍卖、实时出价、保证金管理、订单发货等完整业务闭环。
</p>

<p align="center">
  <img src="https://img.shields.io/badge/JDK-17-orange" alt="JDK 17" />
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen" alt="Spring Boot" />
  <img src="https://img.shields.io/badge/Spring%20Cloud-2023.0.1-blue" alt="Spring Cloud" />
  <img src="https://img.shields.io/badge/Spring%20Cloud%20Alibaba-2023.0.1.0-blue" alt="Spring Cloud Alibaba" />
  <img src="https://img.shields.io/badge/MyBatis%20Plus-3.5.5-red" alt="MyBatis Plus" />
  <img src="https://img.shields.io/badge/Vue-3.2-4fc08d" alt="Vue 3" />
  <img src="https://img.shields.io/badge/license-MIT-blue.svg" alt="License" />
</p>

---

## 📖 项目简介

**星云拍场**是一个功能完整的在线拍卖系统，采用前后端分离 + 微服务架构设计。用户可以浏览拍卖商品、参与实时竞拍出价、支付订单并追踪物流；管理员可管理商品、分类、用户及订单发货。系统通过 JWT 鉴权、保证金冻结/退还机制、定时任务自动关单/确认收货等保障业务流程严谨可靠。

---

## 🛠️ 技术栈

### 后端

| 技术 | 版本 | 说明 |
|------|------|------|
| JDK | 17 | Java 运行环境 |
| Spring Boot | 3.2.5 | 微服务基础框架 |
| Spring Cloud | 2023.0.1 | 微服务治理（Gateway / OpenFeign） |
| Spring Cloud Alibaba | 2023.0.1.0 | Nacos 注册与配置中心 |
| MyBatis Plus | 3.5.5 | ORM 持久层框架 |
| MySQL | 8.0 | 关系型数据库 |
| Redis | — | 验证码缓存 / Token 管理 |
| RabbitMQ | 3.x | 异步消息队列（操作日志 / 统计更新 / 登录记录 / 站内信与邮件通知） |
| JJWT | 0.12.3 | JWT Token 签发与校验 |
| SpringDoc / Knife4j | 4.4.0 | API 文档生成 |
| 阿里云 OSS | 3.17.4 | 图片上传存储 |

### 前端

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.2 | 渐进式前端框架 |
| Vite | 4.2 | 构建工具 |
| Vue Router | 4.1 | 路由管理 |
| Pinia | 2.0 | 状态管理 |
| Element Plus | 2.3 | UI 组件库 |
| Axios | 1.3 | HTTP 请求库 |
| TypeScript | 4.9 | 类型安全 |
| Cropper.js | 1.6.2 | 头像在线裁切 |
| element-china-area-data | 6.0 | 省市区级联选择数据 |

---

## 🏗️ 微服务架构

```
                     ┌──────────────┐
                     │    Nacos      │  (注册 & 配置中心)
                     └──────┬───────┘
                            │
  ┌──────────┐    ┌─────────┴─────────┐
  │  Vue 前端  │───▶│  API Gateway (8080) │  (统一入口 · 鉴权 · 路由)
  └──────────┘    └───┬───┬───┬───┬───┘
                      │   │   │   │
     ┌────────────────┘   │   │   └──────────────┐
     ▼                    ▼   ▼                  ▼
┌──────────┐      ┌──────────────┐      ┌──────────────┐
│ auth     │      │   product    │      │    order     │
│ (认证)   │      │   (商品)     │      │   (订单)     │
└──────────┘      └──────────────┘      └──────────────┘
     │                    │                    │
     ▼                    ▼                    ▼
┌──────────┐      ┌──────────────┐      ┌──────────────┐
│  user    │      │    bid       │      │   notice     │
│ (用户)   │      │  (竞拍)      │      │   (通知)     │
└──────────┘      └──────────────┘      └──────────────┘
     │                    │                    │
     └────────────────────┴────────────────────┘
                          │
              ┌───────────┴───────────┐
              │        MySQL × 5      │
              │          Redis         │
              │        RabbitMQ        │
              └───────────────────────┘
```

8 个微服务模块 + 1 个前端项目，服务间通过 **OpenFeign** 远程调用，**Nacos** 注册发现，**Spring Cloud Gateway** 统一鉴权路由，**RabbitMQ** 异步解耦非关键链路。

---

## ✨ 功能概览

### 普通用户

| 功能 | 描述 |
|------|------|
| 🔐 注册 / 登录 | 邮箱验证码注册，JWT 登录鉴权，记录登录 IP 和时间 |
| 🔑 忘记密码 | 通过邮箱验证码重置密码 |
| 🏠 商品浏览 | 首页展示拍卖商品，支持分类筛选、模糊搜索，按创建时间/浏览量/收藏数排序 |
| ⏱️ 实时倒计时 | 商品详情页每 1 秒刷新价格与倒计时，低于 5 分钟高亮预警 |
| 📊 商品统计 | 详情页展示竞拍人数、出价次数、浏览量、收藏数 |
| ⭐ 商品收藏 | 一键收藏/取消收藏，菜单栏「商品收藏」管理所有收藏 |
| 🕐 历史浏览 | 自动记录浏览过的商品，菜单栏「历史浏览」管理浏览历史 |
| 💰 竞拍出价 | 余额充足时冻结保证金并出价，支持加价幅度校验，结束前出价自动延时 |
| 📋 出价记录 | 查看商品出价排行（前三名金银铜标签） |
| 📦 我的订单 | 查看订单列表，支持支付、选择/新增收货地址、确认收货 |
| 📍 收货地址 | 管理多个收货地址，支持省市区选择、设为默认地址 |
| 📬 通知中心 | 站内信 + 邮箱通知（竞拍成功、发货提醒等） |
| 💳 充值中心 | 模拟充值/提现，输入金额即可到账/扣款，查看余额流水 |
| 👤 个人中心 | 修改昵称，头像上传并在线裁切 |
| 🔒 安全中心 | 修改密码、修改邮箱、查看登录记录 |
| 📝 操作日志 | 查看自己的非查询类操作记录 |

### 管理员

| 功能 | 描述 |
|------|------|
| 👥 用户管理 | 查询所有用户 |
| 📁 分类管理 | 商品分类增删改查 |
| 🛒 商品管理 | 商品上架/下架，设置起拍价、保证金、加价幅度、延迟周期、开始/结束时间，支持图片上传至 OSS，分页管理 |
| 🚚 订单发货 | 填写物流信息（快递公司 + 单号），支持修改物流 |
| 📝 操作日志 | 查看所有用户的操作日志，支持关键词搜索 |
| ✉️ 通知发送 | 发货时自动发送站内信 + 邮件通知 |

### 系统自动化

| 定时任务 | Cron | 说明 |
|---------|------|------|
| 过期订单关闭 | 每 5 分钟 | 待支付超过 24 小时自动关闭，不予退还保证金 |
| 自动确认收货 | 每 5 分钟 | 已发货超过 7 天自动标记为已完成 |
| 商品状态刷新 | 定时轮询 | 根据时间自动切换待开始 → 竞拍中 |
| 竞拍结束检查 | 每 5 秒 | 检查竞拍中商品是否到达结束时间，自动成交/流拍 → 创建订单 → 退还其他竞拍者保证金 |
| 商品开始检查 | 每 5 秒 | 检查待开始商品是否到达开始时间，自动切换为竞拍中 |

---

## � 界面预览

### 用户端

<p align="center">
  <img src="./preview-images/1.png" alt="首页" width="45%" />
  <img src="./preview-images/2.png" alt="商品详情" width="45%" />
</p>

<p align="center">
  <img src="./preview-images/3.png" alt="用户功能" width="45%" />
  <img src="./preview-images/4.png" alt="用户功能" width="45%" />
</p>

### 管理端

<p align="center">
  <img src="./preview-images/5.png" alt="管理员后台" width="45%" />
  <img src="./preview-images/6.png" alt="管理员后台" width="45%" />
</p>

---

## �🚀 快速开始

### 前置环境

- **JDK 17+**
- **MySQL 8.0+**
- **Redis**（用于验证码缓存和 Token 管理）
- **RabbitMQ 3.x**（用于异步消息解耦操作日志、统计更新、登录记录、站内信与邮件通知）
- **Nacos 2.x**（注册与配置中心）
- **Node.js 16+**（前端开发）
- **Maven 3.8+**

### 1. 克隆项目

```bash
git clone https://github.com/your-username/auction.git
cd auction
```

### 2. 初始化数据库

执行 `init.sql` 脚本，自动创建 5 个业务数据库并插入示例数据：

```bash
mysql -u root -p < init.sql
```

生成的数据库：

| 数据库 | 用途 |
|--------|------|
| `auction_user` | 用户信息 + 余额流水 + 收货地址 + 登录记录 + 操作日志 + 商品收藏 + 浏览记录 |
| `auction_product` | 商品 + 分类 |
| `auction_bid` | 出价记录 |
| `auction_order` | 竞拍订单 |
| `auction_notice` | 站内通知 |

**内置测试账号**（密码均为 `123456`）：

| 邮箱 | 角色 | 余额 |
|------|------|------|
| `admin@litx.cn` | 管理员 | ¥200,000 |
| `x@litx.cn` | 普通用户 | ¥20,000 |
| `y@litx.cn` | 普通用户 | ¥20,000 |

### 3. 配置 Nacos

确保 Nacos 服务运行在 `localhost:8848`，导入各模块 `application.yml` 中的配置（或直接使用本地配置）。

### 4. 启动后端微服务

推荐按以下顺序启动：

```bash
# 1. 基础设施
cd auction-gateway      && mvn spring-boot:run   # 网关 (8080)

# 2. 业务服务（可并行启动）
cd auction-auth         && mvn spring-boot:run   # 认证中心
cd auction-user         && mvn spring-boot:run   # 用户中心
cd auction-product      && mvn spring-boot:run   # 商品中心
cd auction-bid          && mvn spring-boot:run   # 竞拍中心
cd auction-order        && mvn spring-boot:run   # 订单中心
cd auction-notice       && mvn spring-boot:run   # 通知中心
```

### 5. 启动前端

```bash
cd auction-web
npm install
npm run dev
```

访问 `http://localhost:3000` 即可打开系统。

---

## 📁 项目结构

```
auction/
├── auction-common/          # 公共模块（DTO / 工具类 / Feign 接口 / MQ 消息体 / 全局异常处理）
├── auction-gateway/         # API 网关（路由转发 + JWT 鉴权 + 白名单）
├── auction-auth/            # 认证中心（登录 / 注册 / 验证码 / 忘记密码）
├── auction-user/            # 用户中心（信息管理 / 余额 / 充值 / MQ 消费者）
├── auction-product/         # 商品中心（CRUD / 分类 / OSS 图片上传 / MQ 消费者）
├── auction-bid/             # 竞拍中心（出价 / 最高价维护 / 保证金冻结）
├── auction-order/           # 订单中心（订单 / 支付 / 发货 / 确认收货 / 定时任务）
├── auction-notice/          # 通知中心（站内信 / 邮件发送 / MQ 消费者）
├── auction-web/             # Vue 3 前端
│   ├── src/
│   │   ├── api/             # API 接口封装
│   │   ├── views/           # 页面组件
│   │   │   ├── home/        # 首页
│   │   │   ├── login/       # 登录 / 注册
│   │   │   ├── product/     # 商品详情
│   │   │   ├── orders/      # 我的订单
│   │   │   ├── profile/     # 个人中心
│   │   │   ├── security/    # 安全中心
│   │   │   ├── recharge/    # 充值中心
│   │   │   ├── address/     # 收货地址
│   │   │   ├── logs/        # 操作日志
│   │   │   ├── favorites/   # 商品收藏
│   │   │   ├── history/     # 历史浏览
│   │   │   ├── notices/     # 通知中心
│   │   │   └── admin/       # 管理后台
│   │   ├── layout/          # 侧边栏 + 顶栏布局
│   │   ├── router/          # 路由 + 权限守卫
│   │   ├── store/           # Pinia 状态管理
│   │   └── utils/           # Axios 封装
│   └── vite.config.ts
├── init.sql                 # 数据库初始化脚本
├── 接口文档.md               # 后端 API 文档
└── pom.xml                  # Maven 父 POM
```

---

## 📄 API 文档

详细的接口文档请参阅 [接口文档.md](./接口文档.md)，涵盖所有微服务的接口路径、请求方式、参数说明。

启动后端后也可通过 Knife4j 在线查看：

```
http://localhost:{port}/doc.html
```

---

## 📝 License

本项目基于 [MIT License](LICENSE) 开源，欢迎 Star ⭐ 和 PR。

---

<p align="center">
  <a href="https://litx.cn" target="_blank">Powered By Litx</a>
</p>
