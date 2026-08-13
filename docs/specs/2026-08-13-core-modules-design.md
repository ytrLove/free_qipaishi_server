# 自主棋牌室后台（核心模块）设计文档

- 日期：2026-08-13
- 状态：已确认
- 前端：F:\自主棋牌室\free_qipaishi（微信小程序）
- 后端：D:\projects\free_qipaishi_server

## 1. 目标与范围

为「自主棋牌室」微信小程序编写 Spring Boot 后台，**本期只做核心模块**：

1. 认证 `/member/auth`：微信一键登录、账号密码登录、退出
2. 门店/房间 `/member/index`：门店列表/详情、城市列表、房间列表/详情、轮播图、系统信息
3. 订单 `/member/order`：预下单、锁定微信支付、提交订单、续费、取消/结束、订单分页、开门/锁密码、空调控制、团购券验券
4. 用户/余额 `/member/user`：用户信息、门店余额、赠送余额、资金流水、修改头像/昵称/手机号、预充值、充值回调
5. 卡券 `/member/card`：可购买卡列表、我的卡
6. 套餐 `/member/pkg`：套餐列表
7. 通用：图片上传 `/member/store/uploadImg`

**不在本期范围**（二期）：管理端 `/member/manager`、`/member/store` 管理后台、商城 `/product`、保洁 `/member/clear`、统计 `/member/chart`、组局 `/member/game`。

## 2. 技术选型

| 项 | 选型 |
|---|---|
| 框架 | Spring Boot 3.3.x / JDK 21 / Maven |
| ORM | MyBatis-Plus 3.5.x（分页插件 + 多租户插件 TenantLineInnerInterceptor） |
| 数据库 | MySQL 8，库名 `free_qipaishi` |
| 鉴权 | JWT（`Authorization: Bearer <token>`）；失败返回 HTTP 401 + `{code:401,msg:...}` |
| 工具 | Lombok、Hutool、jjwt |

## 3. 统一规范（严格对齐前端 utils/http.js）

- 响应结构：`{code, msg, data}`，**成功 code=0**，失败 code 非 0（401=未登录）
- 分页请求 `{pageNo, pageSize, ...}`，分页响应 `data={list, total}`
- 请求头：`tenant-id`（多租户）、`Authorization: Bearer <token>`
- 所有业务表含 `tenant_id` 字段，由 MyBatis-Plus 租户插件自动拼接过滤（insert 自动写入，select 自动追加条件）
- 价格单位：分（BIGINT）
- 列表下拉接口（getStoreList GET 模式等）返回 `[{key,value}]`

## 4. 关键流程

### 4.1 登录
- `POST /member/auth/weixin-mini-app-login` 参数 `{phoneCode, loginCode}`
- 默认 mock 模式（`wechat.mock=true`）：用 loginCode 派生稳定 openid，phoneCode 直接作为手机号（或随机生成）；返回用户对象含 `accessToken`（JWT）、`userId`
- 真实模式（`wechat.mock=false`）：调微信 `code2session` + 手机号解密接口，需要 appid/secret 配置
- 返回用户对象字段至少包含：`userId`、`accessToken`（前端 http.js 用 `info.data.accessToken` 做后续 token）

### 4.2 下单支付（模拟微信支付）
1. `POST /member/order/preOrder` 参数 `{roomId, payType(1微信/2余额/3团购/4套餐), couponId, pkgId, nightLong, startTime, endTime}` → 校验房间可订/时间冲突 → 按房间计费规则算价（价格、包时段、通宵价、优惠券抵扣）→ 生成预订单（status=待支付）→ 返回 `{orderNo, payPrice, timeStamp, nonceStr, pkg, signType, paySign}`（模拟支付参数，`pkg="prepay_id=mock..."`）
2. 前端 `wx.requestPayment`（模拟环境支付会失败，属预期）
3. 提供模拟支付成功接口：`POST /mock/pay/{orderNo}` → 标记订单已支付 → 订单状态=已生效
4. `lockWxOrder` 锁定订单支付（防止重复支付）；`save` 最终提交（余额/团购/套餐支付类型直接生效）

### 4.3 开门/空调/云喇叭
- 定义 `HardwareService` 接口：`openRoomDoor(roomId)`、`openStoreDoor(storeId)`、`getLockPwd(roomId)`、`controlKT(roomId, cmd)`
- 本期实现 `MockHardwareService`：记录日志并返回成功/模拟密码
- 后续接真实设备（如 TTLock）时新增实现类替换

## 5. 数据表（12 张）

| 表 | 说明 | 关键字段 |
|---|---|---|
| `member` | 用户 | id, tenant_id, openid, mobile, password, nickname, avatar, status, create_time |
| `store` | 门店 | id, tenant_id, store_name, city_name, lat, lon, address, kefu_phone, banner_img, store_env_img, simple_model, wifi_info, clear_time, tx_hour, tx_start_hour, deposit |
| `room` | 房间 | id, tenant_id, store_id, room_name, room_class, price, min_hour, lead_hour, tongxiao_price, deposit, status(0禁用1空闲2待清洁3使用中4预约), image_urls, time_slot |
| `room_order` | 房间订单 | id, tenant_id, order_no, order_key, user_id, store_id, room_id, status(0待支付1已支付2使用中3已完成4已取消5已退款), start_time, end_time, pay_type(1微信2余额3团购4套餐), pay_price, real_pay_price, coupon_id, pkg_id, group_pay_no, night_long, create_time, pay_time |
| `balance` | 门店余额 | id, tenant_id, user_id, store_id, balance(分), gift_balance(分) |
| `money_bill` | 资金流水 | id, tenant_id, user_id, store_id, type(1充值2消费3赠送4退款), money, remark, create_time |
| `coupon` | 优惠券模板 | id, tenant_id, store_id, coupon_name, price, min_use_price, exprice_time, room_type, type, total_num, stock |
| `user_coupon` | 用户券 | id, tenant_id, user_id, coupon_id, store_id, status(0未用1已用2过期), get_time, use_time |
| `pkg` | 套餐 | id, tenant_id, store_id, pkg_name, hours, price, enable_week, enable_time, room_type |
| `discount_rule` | 充值档位 | id, tenant_id, store_id, pay_money, gift_money, exprice_time, status |
| `banner` | 轮播图 | id, tenant_id, image, sort_id |
| `sys_info` | 系统信息 | id, tenant_id, content |

通用字段：create_time / update_time（自动填充）。

## 6. 接口清单（本期实现）

### /member/auth
- POST `weixin-mini-app-login` `{phoneCode, loginCode}` → 用户对象(含 accessToken)
- POST `login` `{mobile, password}` → 用户对象
- POST `logout` → 成功

### /member/index
- POST `getRoomInfoList` `{storeId, roomClass?}` → 房间数组（含 orderTimeList 时间轴）
- GET `getStoreInfo/{storeId}` → 门店详情（含 roomClassList）
- GET `getCityList` → 字符串数组
- GET/POST `getStoreList`（GET 下拉带 cityName；POST 分页 `{pageNo,pageSize,cityName,lat,lon,name}`）
- GET `getBannerList` → 轮播图数组
- POST `getRoomInfo` `{roomId}` → 房间详情（计费字段）
- GET `getRoomList/{storeId}` → 房间下拉 `[{key,value}]`
- POST `groupPay/getListByPhone` `{storeId}` → 团购券列表
- GET `getSysInfo` → 系统信息

### /member/order
- GET `getOrderInfo` `{orderId?}` → 当前/指定订单
- POST `openRoomDoor?orderKey=` / `openStoreDoor?orderKey=` / `getLockPwd?orderKey=` 
- POST `preOrder` / `lockWxOrder` / `save` / `renew`
- POST `closeOrder/{orderId}` / `cancelOrder/{orderId}`
- POST `getOrderPage` `{pageNo,pageSize,status,...}` → `{list,total}`
- POST `getOrderByRoomId/{roomId}`
- POST `preGroupNo` `{storeId, code}` → 券信息（mock 验券）
- POST `controlKT` `{orderKey, cmd}`
- GET `getDiscountRules/{storeId}` → 充值档位

### /member/user
- GET `get` → 当前用户
- POST `getCouponPage` `{pageNo,pageSize,status,roomId?,...}` → 用户券分页
- GET `getGiftBalanceList` → 赠送余额明细
- POST `getMoneyBillPage` `{pageNo,pageSize,startTime,endTime}` → 流水分页
- GET `getStoreBalance/{storeId}` → `{balance, giftBalance}`
- POST `updateAvatar?avatarUrl=` / `updateNickname?nickname=` / `update-mobile` `{mobile}`
- POST `preRechargeBalance` `{storeId, price}` → 模拟支付参数
- POST `rechargeBalance` `{storeId, price, orderNo}` → 充值入账（含赠送）

### /member/card
- POST `getSaleCardPage` `{pageNo,pageSize,storeId}`
- POST `getMyCardPage` `{pageNo,pageSize}`

### /member/pkg
- POST `getPkgPage` `{storeId, roomId}`

### /member/store
- POST `uploadImg`（multipart，file 字段）→ 图片 URL

### /mock
- POST `/mock/pay/{orderNo}` → 模拟微信支付回调，订单转已支付

## 7. 目录结构

```
D:\projects\free_qipaishi_server\
├── pom.xml
├── sql/init.sql                    # 建库建表 + 演示数据（1 租户、1 门店、6 房间、充值档位、优惠券、套餐）
├── README.md
└── src/main/java/com/qipaishi/
    ├── QipaishiApplication.java
    ├── common/                     # R(统一响应)、BizException、GlobalExceptionHandler、JwtUtil、常量、UserContext
    ├── config/                     # MybatisPlusConfig(租户插件+分页)、WebConfig、拦截器(登录校验+tenant-id)
    ├── entity/ mapper/             # Member, Store, Room, RoomOrder, Balance, MoneyBill, Coupon, UserCoupon, Pkg, DiscountRule, Banner, SysInfo
    ├── dto/                        # 请求/响应 DTO
    ├── service/
    │   ├── hardware/HardwareService + MockHardwareService
    │   └── AuthService, IndexService, OrderService, PayService, UserService, CardService, PkgService, FileService
    └── controller/
        └── AuthController, IndexController, OrderController, UserController, CardController, PkgController, StoreController, MockPayController
```

## 8. 配置约定（application.yml）

- 端口 8080，context-path 无（前端 baseUrl 自行配置为 `http://<服务器IP>:8080`）
- `wechat.mock=true`（默认）
- `jwt.secret`、`jwt.expire-hours=720`
- `file.upload-dir=D:/projects/free_qipaishi_server/upload`，静态映射 `/upload/**`
- MySQL：`free_qipaishi` 库

## 9. 错误处理

- `@RestControllerAdvice` 全局异常：`BizException` → `{code:业务码, msg}`；参数校验 → `{code:400,msg}`；未登录/Token 过期 → HTTP 401 + `{code:401}`
- 未捕获异常 → `{code:500, msg:"系统繁忙"}`
