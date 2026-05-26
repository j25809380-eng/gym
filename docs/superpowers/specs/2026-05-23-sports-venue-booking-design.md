# 体育场馆预约 Android App 设计规格书

**日期**：2026-05-23
**技术栈**：Java + XML（Android 原生）
**参考产品**：群体通

---

## 1. 概述

开发一款综合性体育场馆预约 Android App，支持三端角色（普通用户、场馆管理员、超级后台）。用户浏览场馆、选择场次、在线支付完成预约，支持退款。管理员预设场次和价格，查看预约数据。纯本地模拟数据运行，适合 Demo/毕设展示。

---

## 2. 架构设计

### 2.1 MVP + Repository 三层架构

```
View (Activity/Fragment/Adapter)  ←→  Presenter  ←→  Repository  ←→  LocalJsonDataSource
      XML 布局 + View 接口              业务逻辑            数据仓库            res/raw/ JSON 文件
```

- **View**：只负责 UI 展示和用户交互，通过 Contract 接口与 Presenter 通信
- **Presenter**：处理业务逻辑、状态调度、调用 Repository
- **Model**：Repository 封装数据访问，数据源为 `res/raw/` 下的 JSON 文件，Gson 解析后内存缓存
- Repository 内置 200-400ms 模拟延迟，方便将来切换到 Retrofit 真实网络请求

### 2.2 角色权限矩阵

| 功能 | USER | VENUE_ADMIN | SUPER_ADMIN |
|------|------|-------------|-------------|
| 浏览场馆 | ✓ | ✓ | ✓ |
| 预约场次 | ✓ | — | — |
| 查看/管理自己的订单 | ✓ | — | — |
| 管理自己场馆的场次 | — | ✓ | — |
| 查看自己场馆的预约 | — | ✓ | — |
| 管理所有场馆 | — | — | ✓ |
| 管理管理员账号 | — | — | ✓ |

---

## 3. 模块划分

### 3.1 登录模块
- 预设 5 个 Mock 账号，SharedPreferences 本地验证
- 账号格式：`user1/123456`（普通用户）、`admin1/123456`（管理员）、`super/admin888`（超级管理员）
- 支持记住密码、自动登录
- 登录后根据角色显示不同首页

### 3.2 场馆列表模块
- 运动类型横向滑动筛选（ChipGroup 图标+文字）
- 搜索框支持按名称搜索
- SwipeRefreshLayout + RecyclerView 卡片列表
- 卡片展示：图片、名称、类型标签、地址、最低价格

### 3.3 场馆详情模块
- ViewPager2 图片轮播 + 圆点指示器
- 场馆信息：名称、类型、地址、设施图标
- 日期横向选择器（7天）+ 场次网格列表
- 场次状态：可预约/已满/已过期，满场灰色不可点击

### 3.4 预约下单模块
- BottomSheetDialog 确认预约信息
- 时段冲突检测（同一用户同时间不能预约两个场次）
- 场次满额检测（bookedCount >= totalCount）
- 模拟支付（微信/支付宝二选一，模拟成功）

### 3.5 订单管理模块
- 订单状态机驱动：PENDING → CONFIRMED → USED / CANCELLED / REFUNDING → REFUNDED
- Tab 切换：全部 / 待支付 / 已确认 / 已完成 / 已取消
- 订单操作：支付、取消、申请退款、确认使用

### 3.6 个人中心模块
- 用户信息展示
- 订单入口跳转
- 切换账号 / 退出登录

### 3.7 管理员端模块
- 场馆管理：编辑场馆信息、预设场次、设置价格
- 预约查看：查看本场馆订单列表，手动确认到场
- 数据统计：当日/本周预约量、收入汇总（简化）

### 3.8 超级后台模块
- 管理员账号 CRUD
- 跨场馆全量数据查看

---

## 4. 代码包结构

```
com.example.sportsvenuebooking/
├── AppApplication.java
├── model/
│   ├── User.java, Venue.java, VenueType.java, Session.java
│   ├── Order.java, OrderStatus.java, PaymentMethod.java, UserRole.java
├── repository/
│   ├── IDataSource.java, LocalJsonDataSource.java
│   ├── UserRepository.java, VenueRepository.java
│   ├── SessionRepository.java, OrderRepository.java
├── presenter/
│   ├── BasePresenter.java
│   ├── LoginPresenter.java, VenueListPresenter.java
│   ├── VenueDetailPresenter.java, BookingPresenter.java
│   ├── OrderPresenter.java, ProfilePresenter.java
├── view/
│   ├── BaseActivity.java, BaseView.java
│   ├── login/LoginActivity.java
│   ├── venue/VenueListActivity.java, VenueDetailActivity.java, VenueAdapter.java
│   ├── booking/BookingActivity.java
│   ├── order/OrderListActivity.java, OrderAdapter.java
│   ├── profile/ProfileActivity.java
│   └── admin/AdminVenueActivity.java, AdminOrderActivity.java, SuperAdminActivity.java
├── contract/
│   ├── LoginContract.java, VenueListContract.java, VenueDetailContract.java
│   ├── BookingContract.java, OrderContract.java, ProfileContract.java
├── utils/
│   ├── JsonUtils.java, DateUtils.java, SessionConflictChecker.java
│   ├── OrderStateMachine.java, IdGenerator.java, Constants.java
├── data/
│   └── SessionManager.java
└── res/
    ├── layout/, drawable/, values/
    └── raw/  (users.json, venues.json, sessions.json, orders.json)
```

---

## 5. 依赖库

| 库 | 用途 |
|---|------|
| `androidx.recyclerview` 1.3.2 | 列表展示 |
| `com.google.android.material` 1.11.0 | Material Design 组件 |
| `com.github.bumptech.glide` 4.16.0 | 图片加载（含占位图） |
| `com.google.code.gson` 2.10.1 | JSON 解析 |
| `androidx.viewpager2` 1.0.0 | 图片轮播 |
| `androidx.swiperefreshlayout` 1.1.0 | 下拉刷新 |
| `com.google.android.flexbox` 3.0.0 | 流式标签布局 |

---

## 6. 数据模拟方案

### 6.1 JSON 数据文件

**venues.json** — 6 个预置场馆：

| 场馆 | 类型 | 区域 |
|------|------|------|
| 天河体育中心篮球馆 | 篮球 | 天河区 |
| 奥体中心羽毛球场 | 羽毛球 | 黄埔区 |
| 越秀山游泳馆 | 游泳 | 越秀区 |
| 大学城足球场 | 足球 | 番禺区 |
| 市体育馆网球场 | 网球 | 天河区 |
| 珠江新城乒乓馆 | 乒乓球 | 天河区 |

**sessions.json** — 每个场馆 × 7天 × 6个时段（08:00-19:30），每个时段独立设置价格和容量

**users.json** — 5 个预置账号

**orders.json** — 初始空数组，运行时通过 SharedPreferences 序列化实现伪持久化

### 6.2 图片方案
- 场馆图片：`res/drawable/` 下用 XML shape 生成不同运动主题色渐变背景（蓝-篮球、绿-足球、青-游泳等）
- 图标：Material Design Icons 的 VectorDrawable
- 用户头像：`res/drawable/` 下预设占位头像

---

## 7. 订单状态机

```
PENDING ──(支付)──→ CONFIRMED ──(到场)──→ USED
  │                    │
  └──(取消)──→ CANCELLED └──(申请退款)──→ REFUNDING ──(审核通过)──→ REFUNDED
```

**状态转移合法性表：**

| 当前状态 | 允许的操作 |
|---------|-----------|
| PENDING | 支付 → CONFIRMED，取消 → CANCELLED |
| CONFIRMED | 到场 → USED，申请退款 → REFUNDING（距离开场 > 2小时） |
| REFUNDING | 审核通过 → REFUNDED |

`OrderStateMachine.java` 统一入口：`transition(order, action)` 校验后执行状态转移。

---

## 8. 时段冲突检测

`SessionConflictChecker.java`：

1. **场次满额检测**：`s.bookedCount >= s.totalCount` → 不可预约
2. **时间重叠检测**：同一用户、同一天、时段重叠 → 冲突
3. **过期检测**：当前时间 > 场次开始时间 → 不可预约

检测时机：用户点击"确认预约"时，由 `BookingPresenter` 串联执行。

---

## 9. UI 色彩体系（政府蓝绿色系）

| 用途 | 色值 | 说明 |
|------|------|------|
| 主色 Primary | `#1565C0` | Toolbar、主按钮、Tab 选中 |
| 主色深色 | `#0D47A1` | 状态栏、按钮点击态 |
| 辅色 Secondary | `#00897B` | 价格、确认按钮、已约标记 |
| 辅色深色 | `#00695C` | 绿色按钮点击态 |
| 页面背景 | `#F5F7FA` | 全局背景 |
| 卡片白底 | `#FFFFFF` | CardView 圆角 12dp, elevation 4dp |
| 文字主色 | `#212121` | 标题正文 |
| 文字辅色 | `#757575` | 辅助信息 |
| 分割线 | `#E0E0E0` | 列表分割 |
| 警告红 | `#D32F2F` | 取消/退款按钮 |
| 成功绿 | `#43A047` | 支付成功 |

---

## 10. 页面流转

```
LoginActivity
  └── MainActivity (底部3Tab)
        ├── Tab1: VenueListActivity
        │     └── → VenueDetailActivity
        │           └── → BottomSheet 预约确认
        │                 └── → 模拟支付 Dialog → 返回订单详情
        ├── Tab2: OrderListActivity
        │     └── → 订单详情(取消/退款操作)
        └── Tab3: ProfileActivity
              ├── 我的信息
              ├── 我的订单 → Tab2
              └── 切换账号/退出 → LoginActivity
```

管理员和超级管理员登录后使用独立 Activity 或通过 BottomNav 切换功能页面。

---

## 11. 技术约束

- **最低 SDK**：API 24 (Android 7.0)
- **目标 SDK**：API 34 (Android 14)
- **语言**：Java 8+
- **包名**：`com.example.sportsvenuebooking`
- **无网络权限**：纯本地运行，无需 `INTERNET` 权限（Glide 加载本地资源）
