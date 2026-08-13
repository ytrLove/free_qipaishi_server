# 自主棋牌室后台二期设计文档（管理端/商城/保洁/统计/组局）

- 日期：2026-08-13
- 状态：已确认
- 前端：F:\自主棋牌室\free_qipaishi（微信小程序，packageA 为管理端页面）
- 后端：D:\projects\free_qipaishi_server

## 1. 范围

二期实现管理端、商城、保洁、统计、组局及配套模块，共约 120 个接口、20 张新表。所有三方能力（人脸识别、美团/抖音授权、蓝牙锁、设备）均为 Mock 实现，与一期一致。

## 2. 权限模型（后端接口级鉴权）

- `member.user_type`：11 普通 / 12 管理员 / 13 超管 / 14 保洁员
- 新表：`store_admin`（管理员-门店关系，含 name/mobile/is_admin）、`store_cleaner`（保洁员-门店关系）
- `AdminPermissionService`：
  - `requireAdmin()`：userType 12/13；`requireSuperAdmin()`：13；`requireCleaner()`：14
  - `myStoreIds()`：13 → 全部门店；12 → store_admin；14 → store_cleaner；其余 → 空
  - 无权限抛 `BizException(403, "无权限")`
- JWT 增加 userType claim；demo token "test1" → userType 13（超管）
- 演示数据：13700000001 超管、13700000002 保洁员（userType 14）、13700000003 管理员（userType 12）

## 3. 数据表

### 3.1 新表

| 表 | 说明 |
|---|---|
| store_admin | 管理员员工（store_id, user_id, name, mobile, is_admin） |
| store_cleaner | 保洁员（store_id, user_id, name, mobile） |
| device | 设备绑定（device_sn, share_device, device_type, store_id, room_id） |
| face_record / face_blacklist | 人脸识别记录/黑名单（Mock） |
| store_sound | 门店语音文案（welcome/end30/end5/night/customize） |
| reserve_rule | 预约退款规则（refundable, add_order_before, refund_before, notify_phone, irregular_refund, latest_period_rule_point） |
| yd_cancel_auth | 抖音取消授权申请（Mock，auditResult 审核） |
| withdrawal | 提现记录（money, fee 1%, status） |
| product_category | 商品分类（shop_id=store_id） |
| product | 商品（items/attrs 规格 JSON，slider_image 逗号，spec_type，is_show） |
| product_order | 商品订单（product_info 购物车快照 JSON，status 0待支付1已支付2已完成3已取消） |
| clear_order | 保洁任务（status 0待接单1已接单2已开始3已完成4已取消5被驳回6已结算，lat/lon/imgs/complaint） |
| clear_bill | 保洁结算流水 |
| game / game_user | 组局/组局成员 |

### 3.2 表变更

- store 加列：qr_code, notice, expire_time, lock_data, btn_img, qh_img, tg_img, cz_img, open_img, wifi_img, kf_img, order_webhook, clear_open, delay_light, order_door_open, clear_open_door
- room 加列：jump_clear, reserve, ban_time_start, ban_time_end, yunlaba_sound
- pkg 加列：enable, expire_day, max_num, mt_id, dy_id, ks_id, enable_room, enable_holiday
- group_pay 加列：platform（1美团 2抖音 3快手）

## 4. 接口清单

### 4.1 /member/store（管理端，requireAdmin）
getStoreList(GET 权限过滤下拉)、getPageList、getDetail/{storeId}、save、getRoomInfoList(3种)、getRoomList/{storeId}、getRoomDetail/{roomId}、saveRoomDetail、deleteRoomInfo/{roomId}、openRoomDoor/{roomId}、closeRoomDoor/{roomId}、openStoreDoor/{storeId}、getLockPwd、disableRoom/{roomId}、runYunlaba、testYunlaba/{roomId}、clearAndFinish/{roomId}、finishRoomOrder/{roomId}、controlKT、addLock(Mock)、addDevice、delDevice/{deviceId}(超管)、getGroupPayAuthUrl(Mock)、getDiscountRulesPage、changeDiscountRulesStatus/{discountId}、getDiscountRuleDetail/{discountId}、saveDiscountRuleDetail、getStoreSoundInfo/{storeId}、saveStoreSoundInfo、getFaceBlacklistPage、moveFaceById/{id}、getFaceRecordPage、moveFaceByRecord、vip/blacklist、addBlackList、remove/{id}

### 4.2 /member/manager（requireAdmin）
getAdminUserPage、deleteAdminUser/{storeId}/{userId}、saveAdminUser、getClearUserPage、deleteClearUser/{storeId}/{userId}、saveClearUser、useGroupNo、getCouponPage、giftCoupon、getCouponDetail/{couponId}、saveCouponDetail、getOrderPage、changeOrderUser、changeOrder、cancelOrder/{orderId}、refundOrder/{orderId}、renewByAdmin、getMemberPage(cloumnName 兼容拼写)、recharge、getClearManagerPage、cancelClear/{id}、settlementClearUser、complaintClearInfo、getUserCouponByAdmin、revokeCoupon/{couponId}、getYDCancelAuthList/{storeId}、auditYD、applyWithdrawal、submitOrder

### 4.3 /member/clear（requireCleaner）
getClearPage、jiedan/{id}、cancel/{id}、start/{id}、openStoreDoor/{id}、openRoomDoor/{id}、getDetail/{clearId}、finish/{id}、getChartData、getClearBillPage

### 4.4 /member/chart（requireAdmin，9 接口）
getRevenueChart、getBusinessStatistics、getRevenueStatistics、getOrderStatistics、getMemberStatistics、getRoomUseStatistics、getRoomUseHourStatistics、getIncomeStatistics、getRechargeStatistics

### 4.5 /member/game
getGamePage、deleteUser/{gameId}/{userId}、join/{gameId}、save

### 4.6 /product
category list/create/delete/{id}/update；store-product products(GET)、create、info/{id}、page、delete/{id}、sale；order create、cancel、cancelByAdmin、getstore、page、manage/page、pay/{orderId}、finish/{orderId}、phone/{orderId}、info/{orderId}

### 4.7 其他
/member/pkg/admin getAdminPkgPage、saveAdminPkg、enable/{pkgId}；/member/device/getDevicePage；/reserve/push/rule

## 5. 关键逻辑

1. **保洁任务**：房间订单结束（finishRoomOrder）→ 生成待接单 clear_order；接单(1)→开始(2)→完成(3，需 lat/lon/imgs)；管理端驳回(5)→保洁重做(3)，或结算(6)；cancelClear 撤销。settlementClearUser 按时间段批量结算并写 clear_bill。
2. **统计**：聚合 room_order（paid）、money_bill、group_pay（platform 区分美团/抖音/快手）、member。折线返回 `[{key,value}]`。
3. **商城**：items=[{value,detail[]}]、attrs=[{value1,value2,detail,pic,price,stock}] 以 JSON 存储；下单存快照；商品订单号 SP 前缀，/mock/pay 兼容。
4. **优惠券类型**：管理端 1抵扣 2满减 3加时 → 存储统一一期模型（加时=type1 小时*100，满减=type2 带 min_use_price，抵扣=type2 无门槛）。
5. **提现**：totalMoney=Σ已支付订单实付-Σ已提现；applyWithdrawal 全额提现，fee=money*1%，状态已打款（Mock）。
6. **组局**：save 发起（房主）；join 加入/退出（房主退出=解散）；deleteUser 仅房主可踢人。
7. **代下单**：submitOrder 为 mobile 用户创建已支付订单（payType 0 管理员，statistics 控制是否计入统计）。
8. **抖音审核**：yd_cancel_auth Mock 表，auditYD 更新 auditResult。
9. **门锁**：addLock 校验模式返回设备信息 Mock；addDevice 写入 device 表。

## 6. 交付顺序

1. 表变更+权限体系+门店/房间管理端
2. /member/manager 接口
3. 保洁+统计
4. 组局+商城+套餐/设备/预约规则
5. 编译+全接口冒烟+README 更新+提交推送 GitHub
