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
mysql -uroot -p < sql/init.sql      # 一期建库建表+演示数据
mysql -uroot -p < sql/init_v2.sql   # 二期表变更+新表+演示数据
```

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

### 一期（核心）

| 模块 | 路径 | 说明 |
|---|---|---|
| 认证 | `/member/auth` | 微信一键登录、账号密码登录、退出 |
| 门店/房间 | `/member/index` | 门店列表/详情/下拉、城市、房间列表/详情、轮播图、团购券列表、系统信息 |
| 订单 | `/member/order` | 预下单、锁定微信支付、提交、续费、取消/结束、订单分页、开门/锁密码、空调控制、团购验券、充值档位 |
| 用户 | `/member/user` | 用户信息、优惠券、赠送余额、流水、门店余额、修改资料、预充值、充值回调 |
| 卡券 | `/member/card` `/member/pkg` | 包时卡购买/我的卡、套餐列表 |
| 通用 | `/member/store/uploadImg` | 图片上传（multipart，file 字段） |
| 模拟支付 | `/mock/pay/{orderNo}` | 模拟微信支付成功回调（订单转已支付 / 充值入账） |

### 二期（管理端/商城/保洁/统计/组局）

| 模块 | 路径 | 说明 |
|---|---|---|
| 门店管理 | `/member/store` | 门店/房间 CRUD、开门关电、空调/喇叭、锁密码、设备绑定、充值规则、语音文案、人脸黑白名单、会员黑名单、美团抖音授权 |
| 员工管理 | `/member/manager` | 管理员/保洁员管理、验团购券、优惠券管理、订单管理（改单/转移/取消/退款/续费/代下单）、会员管理、保洁任务管理/结算、提现（1%手续费）、抖音退款审核 |
| 保洁 | `/member/clear` | 任务大厅、接单/开始/开门/定位拍照完成、个人统计、结算账单 |
| 统计 | `/member/chart` | 营业额/经营统计/收入/订单/人数/房间使用率/时长折线 + 收入充值明细 |
| 组局 | `/member/game` | 发起/加入/退出/踢人（房主退出即解散） |
| 商城 | `/product` | 分类、商品（多规格 SKU JSON）、购物车下单、模拟支付、上下架、订单管理 |
| 其他 | `/member/pkg/admin` `/member/device` `/reserve` | 套餐管理、设备分页、预约退款规则 |

## 权限模型（接口级鉴权）

- `member.user_type`：11 普通 / 12 管理员 / 13 超管 / 14 保洁员
- 超管管全部门店；管理员/保洁员仅可操作被分配的门店（store_admin / store_cleaner）
- 无权限返回 `{code:403, msg:"无权限"}`，前端管理菜单按 userType 显隐
- 演示账号：13700000001 超管（wx 一键登录）、13700000002 保洁员、13700000003 管理员（密码登录 123456）

## 演示账号

| 项 | 值 |
|---|---|
| 演示手机号 | 13700000001（超管） |
| 密码（账号密码登录） | 123456 |
| 微信一键登录 | 任意 phoneCode/loginCode（mock 模式均登录演示超管） |
| 团购券码 | MT88888888（3小时）/ MT66666666（6小时） |
| 演示余额 | 本金 100 元 |

## 模拟模式（默认开启）

1. **微信支付**：`wechat.mock=true` 时全链路自动完成支付，无需真机支付：
   - 房间订单：`lockWxOrder` 自动标记已支付并激活订单（微信/套餐类型），余额/团购/包时卡类型在 `save` 时结算；续费单自动延长原订单
   - 充值：`preRechargeBalance` 自动入账（含赠送档位）
   - 商品订单：`order/create` 直接生成已支付订单
   - 关闭 mock 后（`wechat.mock=false`）恢复真实支付流程，由微信支付回调驱动，可用 `POST /mock/pay/{orderNo}` 手动模拟回调（房间订单 QP 前缀 / 充值 CZ 前缀 / 商品订单 SP 前缀）
2. **微信登录**：`wechat.mock=true`，任意 phoneCode/loginCode 直接登录演示超管；未登录浏览时前端携带 guest token `test1`，后端将其视为演示超管（仅 mock 模式建议使用）
3. **硬件**：开门/空调/云喇叭走 `HardwareService` 接口，当前为 `MockHardwareService`（打印日志），接真实设备时新增实现类替换 Bean 即可。
4. **三方能力**：人脸识别、美团/抖音团购授权、蓝牙锁初始化、设备均为 Mock 表+接口，可替换真实实现。

## 前后端联调

1. 小程序 `app.js` 中 `baseUrl` 指向后端（开发机默认 `http://localhost:8080`，微信开发者工具已关闭域名校验 `urlCheck: false`）
2. 真机预览需在微信公众平台配置 request 合法域名（https）或将后端部署到已备案域名
3. 演示账号：13700000001（超管，一键登录直达）/ 13700000002（保洁员）/ 13700000003（管理员），密码均为 123456

## 目录结构

```
src/main/java/com/qipaishi/
├── QipaishiApplication.java
├── common/      # 统一响应、异常、JWT、租户/用户上下文、金额/时间/JSON工具
├── config/      # MyBatis-Plus(租户+分页)、自动填充、鉴权拦截器、Jackson时间解析
├── controller/  # Auth/Index/Order/User/Card/Pkg/Store/StoreAdmin/Manager/Clear/Chart/Game/Product/PkgAdmin/Device/Reserve/MockPay
├── dto/ vo/     # 响应/请求对象
├── entity/ mapper/
└── service/     # 业务 + hardware 硬件抽象
sql/init.sql     # 一期建库建表 + 演示数据
sql/init_v2.sql  # 二期表变更 + 新表 + 演示数据
```
