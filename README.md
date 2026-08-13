# 自主棋牌室后台服务（free-qipaishi-server）

「自主棋牌室」微信小程序的 Spring Boot 后台，核心模块已实现，与前端（F:\自主棋牌室\free_qipaishi）接口协议完全对齐。

## 技术栈

- Spring Boot 3.3.x / JDK 21 / Maven
- MyBatis-Plus 3.5.12（分页插件 + 多租户插件，自动按 `tenant-id` 隔离数据）
- MySQL 8.0
- JWT 鉴权（`Authorization: Bearer <token>`）、Hutool

## 快速开始

### 1. 初始化数据库

```bash
mysql -uroot -p < sql/init.sql
```

库名 `free_qipaishi`，自带演示数据：1 个门店、6 个房间、充值档位、优惠券、套餐、包时卡、团购券。

### 2. 修改配置（如需）

`src/main/resources/application.yml` 中的数据库账号密码（默认 root/root）。

### 3. 启动

```bash
mvn spring-boot:run
# 或
mvn -DskipTests package && java -jar target/free-qipaishi-server-1.0.0.jar
```

服务默认端口 `8080`。小程序端 `app.js` 的 `baseUrl` 配成 `http://<服务器IP>:8080` 即可联调。

## 演示账号

| 项 | 值 |
|---|---|
| 演示手机号 | 13700000001 |
| 密码（账号密码登录） | 123456 |
| 微信一键登录 | 任意 phoneCode/loginCode（mock 模式均登录演示账号） |
| 团购券码 | MT88888888（3小时）/ MT66666666（6小时） |
| 演示余额 | 本金 100 元 |

## 统一响应

```json
{ "code": 0, "msg": "success", "data": {} }
```

- `code=0` 成功；`code=401`（HTTP 401）未登录/Token 过期，前端自动跳登录
- 分页响应 `data={list, total}`
- 价格单位：数据库存分，接口返回元（两位小数）
- 时间格式：`yyyy/MM/dd HH:mm`（与前端一致）

## 已实现模块

| 模块 | 路径 | 说明 |
|---|---|---|
| 认证 | `/member/auth` | 微信一键登录、账号密码登录、退出 |
| 门店/房间 | `/member/index` | 门店列表/详情/下拉、城市、房间列表/详情、轮播图、团购券列表、系统信息 |
| 订单 | `/member/order` | 预下单、锁定微信支付、提交、续费、取消/结束、订单分页、开门/锁密码、空调控制、团购验券、充值档位 |
| 用户 | `/member/user` | 用户信息、优惠券、赠送余额、流水、门店余额、修改资料、预充值、充值回调 |
| 卡券 | `/member/card` `/member/pkg` | 包时卡购买/我的卡、套餐列表 |
| 通用 | `/member/store/uploadImg` | 图片上传（multipart，file 字段） |
| 模拟支付 | `/mock/pay/{orderNo}` | 模拟微信支付成功回调（订单转已支付 / 充值入账） |

## 模拟模式（默认开启）

1. **微信支付**：`preOrder`/`lockWxOrder`/`preRechargeBalance` 返回模拟支付参数（`timeStamp/nonceStr/pkg/paySign`），真机 `wx.requestPayment` 会失败属正常，开发调试时调用 `POST /mock/pay/{orderNo}` 模拟支付成功。
2. **微信登录**：`wechat.mock=true`，任意 phoneCode/loginCode 直接登录演示账号；接入真实微信需在 `application.yml` 关闭 mock 并实现 `WechatService` 中的真实接口。
3. **硬件**：开门/空调/云喇叭走 `HardwareService` 接口，当前为 `MockHardwareService`（打印日志），接真实设备时新增实现类替换 Bean 即可。

## 目录结构

```
src/main/java/com/qipaishi/
├── QipaishiApplication.java
├── common/      # 统一响应、异常、JWT、租户/用户上下文、金额/时间工具
├── config/      # MyBatis-Plus(租户+分页)、自动填充、鉴权拦截器、静态资源
├── controller/  # Auth/Index/Order/User/Card/Pkg/Store/MockPay
├── dto/ vo/     # 响应/请求对象
├── entity/ mapper/
└── service/     # 业务 + hardware 硬件抽象
sql/init.sql     # 建库建表 + 演示数据
```

## 二期规划（未实现）

管理端 `/member/manager`、`/member/store` 后台管理、商城 `/product`、保洁 `/member/clear`、统计 `/member/chart`、组局 `/member/game`、预约规则 `/reserve`。
