-- 自主棋牌室后台 初始化脚本
-- MySQL 8.0, 数据库 free_qipaishi

CREATE DATABASE IF NOT EXISTS free_qipaishi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE free_qipaishi;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS member;
CREATE TABLE member (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    tenant_id BIGINT NOT NULL DEFAULT 1 COMMENT '租户ID',
    openid VARCHAR(64) DEFAULT NULL COMMENT '微信openid',
    mobile VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    password VARCHAR(64) DEFAULT NULL COMMENT '密码(MD5)',
    nickname VARCHAR(64) DEFAULT NULL COMMENT '昵称',
    avatar VARCHAR(255) DEFAULT NULL COMMENT '头像',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态 0禁用 1正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_member_tenant (tenant_id),
    KEY idx_member_openid (openid),
    KEY idx_member_mobile (mobile)
) ENGINE=InnoDB COMMENT='用户';

DROP TABLE IF EXISTS store;
CREATE TABLE store (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '门店ID',
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_name VARCHAR(100) NOT NULL COMMENT '门店名称',
    city_name VARCHAR(50) DEFAULT NULL COMMENT '城市',
    lat DECIMAL(10,6) DEFAULT NULL,
    lon DECIMAL(10,6) DEFAULT NULL,
    address VARCHAR(255) DEFAULT NULL,
    kefu_phone VARCHAR(50) DEFAULT NULL COMMENT '客服电话/微信',
    head_img VARCHAR(500) DEFAULT NULL,
    banner_img TEXT COMMENT '轮播图,逗号分隔',
    store_env_img TEXT COMMENT '环境图,逗号分隔',
    simple_model TINYINT(1) NOT NULL DEFAULT 0 COMMENT '简洁模式',
    wifi_info VARCHAR(100) DEFAULT NULL,
    wifi_pwd VARCHAR(100) DEFAULT NULL,
    clear_time INT DEFAULT 30 COMMENT '订单结束后预留清洁时间(分钟)',
    tx_hour INT DEFAULT 8 COMMENT '通宵时长',
    tx_start_hour INT DEFAULT 23 COMMENT '通宵开始小时',
    show_tx_price TINYINT(1) DEFAULT 1,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1正常 0停用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_store_tenant (tenant_id),
    KEY idx_store_city (city_name)
) ENGINE=InnoDB COMMENT='门店';

DROP TABLE IF EXISTS room;
CREATE TABLE room (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '房间ID',
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL COMMENT '门店ID',
    room_name VARCHAR(100) NOT NULL COMMENT '房间名称',
    room_call_name VARCHAR(100) DEFAULT NULL COMMENT '语音播报名称',
    room_class TINYINT NOT NULL DEFAULT 0 COMMENT '房间类别 0棋牌 1台球 2自习室',
    room_type TINYINT DEFAULT NULL COMMENT '房型 1小包 2中包 3大包 4豪包 5商务包 6斯洛克 7中式黑八 8美式球桌',
    label VARCHAR(100) DEFAULT NULL COMMENT '标签',
    image_urls TEXT COMMENT '房间图片,逗号分隔',
    price BIGINT NOT NULL DEFAULT 0 COMMENT '单价(分/小时)',
    work_price BIGINT DEFAULT NULL COMMENT '工作日单价(分/小时)',
    enable_work_price TINYINT(1) NOT NULL DEFAULT 0 COMMENT '启用工作日价格',
    tongxiao_price BIGINT DEFAULT NULL COMMENT '通宵价(分)',
    deposit BIGINT DEFAULT 0 COMMENT '押金(分)',
    min_hour INT NOT NULL DEFAULT 1 COMMENT '最低起订小时',
    lead_hour INT DEFAULT 1 COMMENT '最多提前小时数',
    tx_hour INT DEFAULT NULL COMMENT '通宵时长',
    tx_start_hour INT DEFAULT NULL COMMENT '通宵开始小时',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '0禁用 1空闲 2待清洁',
    sort_id INT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_room_store (store_id),
    KEY idx_room_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='房间';

DROP TABLE IF EXISTS room_order;
CREATE TABLE room_order (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
    tenant_id BIGINT NOT NULL DEFAULT 1,
    order_no VARCHAR(64) NOT NULL COMMENT '订单号',
    order_key VARCHAR(64) DEFAULT NULL COMMENT '订单分享key',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    store_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    status TINYINT NOT NULL DEFAULT 4 COMMENT '0已支付未开始 1使用中 2已完成 3已取消 4待支付 5已退款',
    start_time DATETIME DEFAULT NULL,
    end_time DATETIME DEFAULT NULL,
    pay_type TINYINT NOT NULL DEFAULT 1 COMMENT '1微信 2余额 3团购 4套餐 5包时卡',
    pay_price BIGINT NOT NULL DEFAULT 0 COMMENT '应付金额(分)',
    real_pay_price BIGINT NOT NULL DEFAULT 0 COMMENT '实付金额(分)',
    deposit BIGINT DEFAULT 0 COMMENT '押金(分)',
    coupon_id BIGINT DEFAULT NULL,
    pkg_id BIGINT DEFAULT NULL,
    user_card_id BIGINT DEFAULT NULL,
    group_pay_no VARCHAR(64) DEFAULT NULL COMMENT '团购券号',
    night_long TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否通宵',
    paid TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已支付',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_order_tenant (tenant_id),
    KEY idx_order_user (user_id),
    KEY idx_order_room (room_id),
    KEY idx_order_status_time (status, start_time)
) ENGINE=InnoDB COMMENT='房间订单';

DROP TABLE IF EXISTS balance;
CREATE TABLE balance (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    user_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    balance BIGINT NOT NULL DEFAULT 0 COMMENT '本金余额(分)',
    gift_balance BIGINT NOT NULL DEFAULT 0 COMMENT '赠送余额(分)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_store (user_id, store_id),
    KEY idx_balance_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='门店余额';

DROP TABLE IF EXISTS money_bill;
CREATE TABLE money_bill (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    user_id BIGINT NOT NULL,
    store_id BIGINT DEFAULT NULL,
    type TINYINT NOT NULL COMMENT '1充值 2消费 3赠送 4退款',
    money BIGINT NOT NULL DEFAULT 0 COMMENT '金额(分)',
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_bill_tenant (tenant_id),
    KEY idx_bill_user (user_id)
) ENGINE=InnoDB COMMENT='资金流水';

DROP TABLE IF EXISTS coupon;
CREATE TABLE coupon (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '优惠券ID',
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    coupon_name VARCHAR(100) NOT NULL,
    type TINYINT NOT NULL DEFAULT 2 COMMENT '1时长券(price存小时*100) 2金额券(price存分)',
    price BIGINT NOT NULL DEFAULT 0,
    min_use_price BIGINT DEFAULT NULL COMMENT '满减门槛(分)',
    exprice_time DATETIME DEFAULT NULL COMMENT '过期时间',
    room_type TINYINT DEFAULT NULL COMMENT '适用房型,空为全部',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_coupon_tenant (tenant_id),
    KEY idx_coupon_store (store_id)
) ENGINE=InnoDB COMMENT='优惠券模板';

DROP TABLE IF EXISTS user_coupon;
CREATE TABLE user_coupon (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    use_time DATETIME DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_uc_tenant (tenant_id),
    KEY idx_uc_user (user_id)
) ENGINE=InnoDB COMMENT='用户优惠券';

DROP TABLE IF EXISTS pkg;
CREATE TABLE pkg (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    pkg_name VARCHAR(100) NOT NULL,
    hours INT NOT NULL COMMENT '时长(小时)',
    price BIGINT NOT NULL DEFAULT 0 COMMENT '价格(分)',
    enable_week VARCHAR(50) DEFAULT NULL COMMENT '可用星期,逗号分隔,空为全部',
    enable_time VARCHAR(100) DEFAULT NULL COMMENT '可用小时,逗号分隔,空为全天',
    room_type TINYINT DEFAULT NULL COMMENT '适用房型,空为全部',
    balance_buy TINYINT(1) DEFAULT 0 COMMENT '是否支持余额购买',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    sort_id INT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_pkg_tenant (tenant_id),
    KEY idx_pkg_store (store_id)
) ENGINE=InnoDB COMMENT='套餐';

DROP TABLE IF EXISTS card;
CREATE TABLE card (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '卡ID',
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    card_name VARCHAR(100) NOT NULL,
    hours INT NOT NULL COMMENT '包含时长(小时)',
    price BIGINT NOT NULL DEFAULT 0 COMMENT '价格(分)',
    enable_week VARCHAR(50) DEFAULT NULL,
    enable_time VARCHAR(100) DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_card_tenant (tenant_id),
    KEY idx_card_store (store_id)
) ENGINE=InnoDB COMMENT='包时卡模板';

DROP TABLE IF EXISTS user_card;
CREATE TABLE user_card (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    user_id BIGINT NOT NULL,
    card_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
    expire_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    use_time DATETIME DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_ucard_tenant (tenant_id),
    KEY idx_ucard_user (user_id)
) ENGINE=InnoDB COMMENT='用户包时卡';

DROP TABLE IF EXISTS discount_rule;
CREATE TABLE discount_rule (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    pay_money BIGINT NOT NULL COMMENT '充值金额(分)',
    gift_money BIGINT NOT NULL DEFAULT 0 COMMENT '赠送金额(分)',
    exprice_time DATETIME DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_dr_tenant (tenant_id),
    KEY idx_dr_store (store_id)
) ENGINE=InnoDB COMMENT='充值优惠档位';

DROP TABLE IF EXISTS banner;
CREATE TABLE banner (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    image VARCHAR(500) NOT NULL,
    title VARCHAR(100) DEFAULT NULL,
    sort_id INT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_banner_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='轮播图';

DROP TABLE IF EXISTS sys_info;
CREATE TABLE sys_info (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    content TEXT COMMENT '系统信息/公告',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_sysinfo_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='系统信息';

DROP TABLE IF EXISTS group_pay;
CREATE TABLE group_pay (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    ticket_no VARCHAR(64) NOT NULL COMMENT '券码',
    phone VARCHAR(20) DEFAULT NULL COMMENT '购买人手机号',
    hours INT NOT NULL DEFAULT 3 COMMENT '时长(小时)',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用',
    expire_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    use_time DATETIME DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ticket (ticket_no),
    KEY idx_gp_tenant (tenant_id),
    KEY idx_gp_store (store_id)
) ENGINE=InnoDB COMMENT='团购券';

DROP TABLE IF EXISTS recharge_order;
CREATE TABLE recharge_order (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    order_no VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    price BIGINT NOT NULL COMMENT '充值金额(分)',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_recharge_no (order_no),
    KEY idx_ro_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='充值订单';

SET FOREIGN_KEY_CHECKS = 1;

-- ==================== 演示数据 ====================

-- 演示用户: 手机号 13700000001, 密码 123456 (MD5)
INSERT INTO member (id, tenant_id, openid, mobile, password, nickname, status) VALUES
(1, 1, NULL, '13700000001', 'e10adc3949ba59abbe56e057f20f883e', '演示会员', 1);

-- 演示门店
INSERT INTO store (id, tenant_id, store_name, city_name, lat, lon, address, kefu_phone, head_img, banner_img, store_env_img, simple_model, wifi_info, wifi_pwd, clear_time, tx_hour, tx_start_hour, show_tx_price, status) VALUES
(1, 1, '杭州XX自助棋牌室(演示店)', '杭州市', 30.274084, 120.155070, '杭州市拱墅区XX路XX号', '18888888888', '', '', '', 0, 'Qipaishi-Free', '88888888', 30, 8, 23, 1, 1);

-- 演示房间: 4个棋牌包间
INSERT INTO room (tenant_id, store_id, room_name, room_call_name, room_class, room_type, label, image_urls, price, work_price, enable_work_price, tongxiao_price, deposit, min_hour, lead_hour, tx_hour, tx_start_hour, status, sort_id) VALUES
(1, 1, '888小包', '888小包', 0, 1, '麻将桌|空调|WiFi', '', 3000, 2500, 1, 12800, 5000, 1, 1, 8, 23, 1, 1),
(1, 1, '666中包', '666中包', 0, 2, '麻将桌|空调|WiFi', '', 3800, 3200, 1, 15800, 5000, 1, 1, 8, 23, 1, 2),
(1, 1, '999大包', '999大包', 0, 3, '麻将桌|沙发|空调|WiFi', '', 4500, 3800, 1, 18800, 8000, 1, 1, 8, 23, 1, 3),
(1, 1, '1号豪华包', '1号豪华包', 0, 4, '麻将桌|茶台|空调|WiFi', '', 5800, 4800, 1, 22800, 10000, 1, 1, 8, 23, 1, 4),
(1, 1, '台球1号桌', '台球1号桌', 1, 7, '中式黑八|空调', '', 4800, 4000, 1, 18800, 8000, 1, 1, 8, 23, 1, 5),
(1, 1, '自习1号位', '自习1号位', 2, NULL, '独立座位|台灯|WiFi', '', 2000, 1800, 1, 9800, 3000, 1, 1, 8, 23, 1, 6);

-- 充值档位: 充100送10 / 充300送50 / 充500送100
INSERT INTO discount_rule (tenant_id, store_id, pay_money, gift_money, status) VALUES
(1, 1, 10000, 1000, 1),
(1, 1, 30000, 5000, 1),
(1, 1, 50000, 10000, 1);

-- 优惠券
INSERT INTO coupon (tenant_id, store_id, coupon_name, type, price, min_use_price, exprice_time, room_type, status) VALUES
(1, 1, '满100减20券', 2, 2000, 10000, '2026-12-31 23:59:59', NULL, 1),
(1, 1, '免费加时1小时券', 1, 100, 3000, '2026-12-31 23:59:59', NULL, 1),
(1, 1, '棋牌满200减50券', 2, 5000, 20000, '2026-12-31 23:59:59', 1, 1);

-- 给演示用户发2张券
INSERT INTO user_coupon (tenant_id, user_id, coupon_id, store_id, status) VALUES
(1, 1, 1, 1, 0),
(1, 1, 2, 1, 0),
(1, 1, 3, 1, 0);

-- 套餐
INSERT INTO pkg (tenant_id, store_id, pkg_name, hours, price, enable_week, enable_time, room_type, balance_buy, status, sort_id) VALUES
(1, 1, '3小时畅玩套餐', 3, 8000, NULL, NULL, NULL, 1, 1, 1),
(1, 1, '6小时畅玩套餐', 6, 14000, NULL, NULL, NULL, 1, 1, 2),
(1, 1, '通宵畅玩套餐', 8, 12800, NULL, '22,23', NULL, 1, 1, 3);

-- 包时卡
INSERT INTO card (tenant_id, store_id, card_name, hours, price, enable_week, enable_time, status) VALUES
(1, 1, '10小时畅打卡', 10, 25000, NULL, NULL, 1),
(1, 1, '20小时畅打卡', 20, 45000, NULL, NULL, 1);

-- 轮播图(空图占位,可替换为真实URL)
INSERT INTO banner (tenant_id, image, title, sort_id) VALUES
(1, '', '24小时自助棋牌', 1),
(1, '', '新用户充100送10', 2);

-- 系统信息
INSERT INTO sys_info (tenant_id, content) VALUES
(1, '欢迎使用自助棋牌室！\n本店24小时营业，支持微信、余额、团购券、套餐多种支付方式。\n如遇问题请联系客服：18888888888');

-- 演示团购券(券码: MT88888888, 3小时, 手机号与演示用户一致)
INSERT INTO group_pay (tenant_id, store_id, ticket_no, phone, hours, status, expire_time) VALUES
(1, 1, 'MT88888888', '13700000001', 3, 0, '2026-12-31 23:59:59'),
(1, 1, 'MT66666666', '13700000001', 6, 0, '2026-12-31 23:59:59');

-- 演示余额: 本金100元
INSERT INTO balance (tenant_id, user_id, store_id, balance, gift_balance) VALUES
(1, 1, 1, 10000, 0);
