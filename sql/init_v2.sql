-- 自主棋牌室后台 二期变更脚本
-- 在一期 init.sql 基础上执行：表结构变更 + 新表 + 二期演示数据

USE free_qipaishi;

SET FOREIGN_KEY_CHECKS = 0;

-- ==================== 1. 表变更 ====================

ALTER TABLE member ADD COLUMN user_type TINYINT NOT NULL DEFAULT 11 COMMENT '11普通 12管理员 13超管 14保洁员' AFTER status;

ALTER TABLE store
    ADD COLUMN qr_code VARCHAR(500) DEFAULT NULL COMMENT '小程序码' AFTER store_env_img,
    ADD COLUMN notice TEXT COMMENT '门店公告(富文本)' AFTER qr_code,
    ADD COLUMN expire_time DATETIME DEFAULT NULL COMMENT '到期时间' AFTER status,
    ADD COLUMN lock_data VARCHAR(500) DEFAULT NULL COMMENT '锁数据' AFTER expire_time,
    ADD COLUMN btn_img VARCHAR(500) DEFAULT NULL AFTER lock_data,
    ADD COLUMN qh_img VARCHAR(500) DEFAULT NULL AFTER btn_img,
    ADD COLUMN tg_img VARCHAR(500) DEFAULT NULL AFTER qh_img,
    ADD COLUMN cz_img VARCHAR(500) DEFAULT NULL AFTER tg_img,
    ADD COLUMN open_img VARCHAR(500) DEFAULT NULL AFTER cz_img,
    ADD COLUMN wifi_img VARCHAR(500) DEFAULT NULL AFTER open_img,
    ADD COLUMN kf_img VARCHAR(500) DEFAULT NULL AFTER wifi_img,
    ADD COLUMN order_webhook VARCHAR(500) DEFAULT NULL AFTER kf_img,
    ADD COLUMN clear_open TINYINT(1) DEFAULT 1 COMMENT '开启保洁' AFTER order_webhook,
    ADD COLUMN delay_light INT DEFAULT 30 COMMENT '延时关灯(秒)' AFTER clear_open,
    ADD COLUMN order_door_open TINYINT(1) DEFAULT 0 COMMENT '下单自动开门' AFTER delay_light,
    ADD COLUMN clear_open_door TINYINT(1) DEFAULT 1 COMMENT '保洁可开门' AFTER order_door_open;

ALTER TABLE room
    ADD COLUMN jump_clear TINYINT(1) DEFAULT 0 COMMENT '跳过保洁' AFTER sort_id,
    ADD COLUMN reserve TINYINT(1) DEFAULT 1 COMMENT '可预约' AFTER jump_clear,
    ADD COLUMN ban_time_start VARCHAR(10) DEFAULT NULL COMMENT '禁用开始 HH:mm' AFTER reserve,
    ADD COLUMN ban_time_end VARCHAR(10) DEFAULT NULL COMMENT '禁用结束 HH:mm' AFTER ban_time_start,
    ADD COLUMN yunlaba_sound VARCHAR(255) DEFAULT NULL COMMENT '房间喇叭自定义内容' AFTER ban_time_end;

ALTER TABLE pkg
    ADD COLUMN enable TINYINT(1) DEFAULT 1 COMMENT '上架' AFTER status,
    ADD COLUMN expire_day INT DEFAULT 0 COMMENT '过期天数,0不过期' AFTER enable,
    ADD COLUMN max_num INT DEFAULT 0 COMMENT '限购数量,0不限' AFTER expire_day,
    ADD COLUMN mt_id VARCHAR(100) DEFAULT NULL COMMENT '美团ID' AFTER max_num,
    ADD COLUMN dy_id VARCHAR(100) DEFAULT NULL COMMENT '抖音ID' AFTER mt_id,
    ADD COLUMN ks_id VARCHAR(100) DEFAULT NULL COMMENT '快手ID' AFTER dy_id,
    ADD COLUMN enable_room VARCHAR(255) DEFAULT NULL COMMENT '适用房间,逗号分隔,空为全部' AFTER ks_id,
    ADD COLUMN enable_holiday TINYINT(1) DEFAULT 0 COMMENT '节假日可用' AFTER enable_room;

ALTER TABLE group_pay ADD COLUMN platform TINYINT DEFAULT NULL COMMENT '1美团 2抖音 3快手' AFTER hours;

-- ==================== 2. 新表 ====================

DROP TABLE IF EXISTS store_admin;
CREATE TABLE store_admin (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    user_id BIGINT DEFAULT NULL,
    name VARCHAR(50) DEFAULT NULL,
    mobile VARCHAR(20) NOT NULL,
    is_admin TINYINT(1) NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_sa_tenant (tenant_id),
    KEY idx_sa_store (store_id),
    KEY idx_sa_user (user_id)
) ENGINE=InnoDB COMMENT='门店员工(管理员)';

DROP TABLE IF EXISTS store_cleaner;
CREATE TABLE store_cleaner (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    user_id BIGINT DEFAULT NULL,
    name VARCHAR(50) DEFAULT NULL,
    mobile VARCHAR(20) NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_sc_tenant (tenant_id),
    KEY idx_sc_store (store_id),
    KEY idx_sc_user (user_id)
) ENGINE=InnoDB COMMENT='门店保洁员';

DROP TABLE IF EXISTS device;
CREATE TABLE device (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT DEFAULT NULL,
    room_id BIGINT DEFAULT NULL,
    device_sn VARCHAR(100) NOT NULL,
    device_type INT NOT NULL DEFAULT 1 COMMENT '1门禁 2空开 3云喇叭 4灯具 5密码锁 6网关 7插座 8锁球器控制器 9人脸门禁机 10智能语音喇叭 11二维码识别器 12红外控制器 13三路控制器',
    share_device TINYINT(1) DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_dev_tenant (tenant_id),
    KEY idx_dev_store (store_id)
) ENGINE=InnoDB COMMENT='设备';

DROP TABLE IF EXISTS face_record;
CREATE TABLE face_record (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    name VARCHAR(50) DEFAULT NULL,
    type TINYINT DEFAULT 0 COMMENT '0普通 1黑名单',
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_fr_tenant (tenant_id),
    KEY idx_fr_store (store_id)
) ENGINE=InnoDB COMMENT='人脸识别记录';

DROP TABLE IF EXISTS face_blacklist;
CREATE TABLE face_blacklist (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    name VARCHAR(50) DEFAULT NULL,
    remark VARCHAR(255) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_fb_tenant (tenant_id),
    KEY idx_fb_store (store_id)
) ENGINE=InnoDB COMMENT='人脸黑名单';

DROP TABLE IF EXISTS store_sound;
CREATE TABLE store_sound (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    welcome_text VARCHAR(500) DEFAULT NULL,
    end_text30 VARCHAR(500) DEFAULT NULL,
    end_text5 VARCHAR(500) DEFAULT NULL,
    night_text VARCHAR(500) DEFAULT NULL,
    customize_text VARCHAR(500) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_store (store_id),
    KEY idx_ss_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='门店语音文案';

DROP TABLE IF EXISTS reserve_rule;
CREATE TABLE reserve_rule (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    refundable TINYINT(1) DEFAULT 1 COMMENT '是否可退款',
    add_order_before INT DEFAULT 24 COMMENT '最多提前下单小时',
    refund_before INT DEFAULT 60 COMMENT '开始前可退款分钟',
    notify_phone VARCHAR(50) DEFAULT NULL COMMENT '退款通知手机号',
    irregular_refund TINYINT(1) DEFAULT 0 COMMENT '非正常时段退款',
    latest_period_rule_point VARCHAR(50) DEFAULT NULL COMMENT '最新时段规则点 yyyy-MM-dd HH:mm:ss',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_store (store_id),
    KEY idx_rr_tenant (tenant_id)
) ENGINE=InnoDB COMMENT='预约退款规则';

DROP TABLE IF EXISTS yd_cancel_auth;
CREATE TABLE yd_cancel_auth (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    store_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    audit_result TINYINT DEFAULT NULL COMMENT '0拒绝 1同意',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_yd_tenant (tenant_id),
    KEY idx_yd_store (store_id)
) ENGINE=InnoDB COMMENT='抖音取消授权申请';

DROP TABLE IF EXISTS withdrawal;
CREATE TABLE withdrawal (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    user_id BIGINT NOT NULL,
    store_id BIGINT DEFAULT NULL,
    money BIGINT NOT NULL DEFAULT 0 COMMENT '提现金额(分)',
    fee BIGINT NOT NULL DEFAULT 0 COMMENT '手续费(分)',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1已打款',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_wd_tenant (tenant_id),
    KEY idx_wd_user (user_id)
) ENGINE=InnoDB COMMENT='提现记录';

DROP TABLE IF EXISTS product_category;
CREATE TABLE product_category (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    shop_id BIGINT NOT NULL COMMENT '门店ID',
    name VARCHAR(100) NOT NULL,
    status TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
    sort_id INT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_pc_tenant (tenant_id),
    KEY idx_pc_shop (shop_id)
) ENGINE=InnoDB COMMENT='商品分类';

DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    shop_id BIGINT NOT NULL COMMENT '门店ID',
    shop_name VARCHAR(100) DEFAULT NULL,
    store_name VARCHAR(200) NOT NULL COMMENT '商品名',
    store_info TEXT COMMENT '商品描述',
    image VARCHAR(500) DEFAULT NULL,
    slider_image TEXT COMMENT '轮播图,逗号分隔',
    cate_id BIGINT DEFAULT NULL,
    price BIGINT NOT NULL DEFAULT 0 COMMENT '价格(分)',
    unit_name VARCHAR(20) DEFAULT '份',
    items TEXT COMMENT '规格组JSON',
    attrs TEXT COMMENT 'SKU JSON',
    spec_type VARCHAR(10) DEFAULT '1',
    is_show TINYINT(1) NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    stock INT DEFAULT 999,
    sort_id INT DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_p_tenant (tenant_id),
    KEY idx_p_shop (shop_id),
    KEY idx_p_cate (cate_id)
) ENGINE=InnoDB COMMENT='商品';

DROP TABLE IF EXISTS product_order;
CREATE TABLE product_order (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    order_no VARCHAR(64) NOT NULL,
    user_id BIGINT NOT NULL,
    store_id BIGINT NOT NULL,
    room_id BIGINT DEFAULT NULL COMMENT '配送房间',
    mark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    product_info TEXT COMMENT '购物车快照JSON',
    pay_type TINYINT NOT NULL DEFAULT 1 COMMENT '1微信',
    pay_price BIGINT NOT NULL DEFAULT 0 COMMENT '实付(分)',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已完成 3已取消',
    mobile VARCHAR(20) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_po_no (order_no),
    KEY idx_po_tenant (tenant_id),
    KEY idx_po_user (user_id),
    KEY idx_po_store (store_id)
) ENGINE=InnoDB COMMENT='商品订单';

DROP TABLE IF EXISTS clear_order;
CREATE TABLE clear_order (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    order_no VARCHAR(64) DEFAULT NULL,
    store_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    user_id BIGINT DEFAULT NULL COMMENT '接单保洁员',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0待接单 1已接单 2已开始 3已完成 4已取消 5被驳回 6已结算',
    lat DECIMAL(10,6) DEFAULT NULL,
    lon DECIMAL(10,6) DEFAULT NULL,
    imgs TEXT COMMENT '完成照片,逗号分隔',
    complaint TINYINT(1) DEFAULT 0 COMMENT '是否驳回',
    complaint_desc VARCHAR(255) DEFAULT NULL,
    settlement_money BIGINT DEFAULT NULL COMMENT '结算金额(分)',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    finish_time DATETIME DEFAULT NULL,
    settlement_time DATETIME DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_co_tenant (tenant_id),
    KEY idx_co_store (store_id),
    KEY idx_co_user (user_id),
    KEY idx_co_status (status)
) ENGINE=InnoDB COMMENT='保洁任务';

DROP TABLE IF EXISTS clear_bill;
CREATE TABLE clear_bill (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    user_id BIGINT NOT NULL COMMENT '保洁员',
    store_id BIGINT NOT NULL,
    money BIGINT NOT NULL DEFAULT 0 COMMENT '金额(分)',
    task_count INT DEFAULT 0 COMMENT '任务数',
    start_time DATETIME DEFAULT NULL,
    end_time DATETIME DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_cb_tenant (tenant_id),
    KEY idx_cb_user (user_id)
) ENGINE=InnoDB COMMENT='保洁结算流水';

DROP TABLE IF EXISTS game;
CREATE TABLE game (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    user_id BIGINT NOT NULL COMMENT '房主',
    store_id BIGINT NOT NULL,
    room_id BIGINT DEFAULT NULL,
    rule_desc VARCHAR(500) DEFAULT NULL,
    user_num INT NOT NULL DEFAULT 4 COMMENT '人数',
    start_time DATETIME DEFAULT NULL,
    end_time DATETIME DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0招募中 1已开始 2已结束',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_g_tenant (tenant_id),
    KEY idx_g_store (store_id)
) ENGINE=InnoDB COMMENT='组局';

DROP TABLE IF EXISTS game_user;
CREATE TABLE game_user (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tenant_id BIGINT NOT NULL DEFAULT 1,
    game_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_game_user (game_id, user_id),
    KEY idx_gu_tenant (tenant_id),
    KEY idx_gu_user (user_id)
) ENGINE=InnoDB COMMENT='组局成员';

SET FOREIGN_KEY_CHECKS = 1;

-- ==================== 2.1 新表补充 update_time ====================

ALTER TABLE device ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE face_record ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE face_blacklist ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE store_admin ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE store_cleaner ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE game_user ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE clear_bill ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE withdrawal ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE yd_cancel_auth ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE product_category ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;
ALTER TABLE clear_order ADD COLUMN update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP;

-- ==================== 3. 二期演示数据 ====================

-- 演示用户: 1=超管 2=保洁员 3=管理员 (密码均为 123456)
UPDATE member SET user_type = 13 WHERE id = 1;
INSERT INTO member (id, tenant_id, openid, mobile, password, nickname, status, user_type) VALUES
(2, 1, NULL, '13700000002', 'e10adc3949ba59abbe56e057f20f883e', '演示保洁员', 1, 14),
(3, 1, NULL, '13700000003', 'e10adc3949ba59abbe56e057f20f883e', '演示管理员', 1, 12)
ON DUPLICATE KEY UPDATE user_type = VALUES(user_type);

INSERT INTO store_admin (tenant_id, store_id, user_id, name, mobile, is_admin) VALUES
(1, 1, 3, '演示管理员', '13700000003', 1);

INSERT INTO store_cleaner (tenant_id, store_id, user_id, name, mobile) VALUES
(1, 1, 2, '演示保洁员', '13700000002');

INSERT INTO device (tenant_id, store_id, room_id, device_sn, device_type) VALUES
(1, 1, 1, 'DEV000001', 1),
(1, 1, 1, 'DEV000002', 3);

INSERT INTO store_sound (tenant_id, store_id, welcome_text, end_text30, end_text5, night_text, customize_text) VALUES
(1, 1, '欢迎光临本棋牌室，请按时离店。', '您的包间还有30分钟结束。', '您的包间还有5分钟结束，请收拾好随身物品。', '夜深了，请保持安静。', '');

INSERT INTO reserve_rule (tenant_id, store_id, refundable, add_order_before, refund_before, notify_phone, irregular_refund, latest_period_rule_point) VALUES
(1, 1, 1, 24, 60, '18888888888', 0, NULL);

INSERT INTO product_category (tenant_id, shop_id, name, status, sort_id) VALUES
(1, 1, '饮品', 1, 1),
(1, 1, '零食', 1, 2);

INSERT INTO product (tenant_id, shop_id, shop_name, store_name, store_info, image, slider_image, cate_id, price, unit_name, items, attrs, spec_type, is_show) VALUES
(1, 1, '杭州XX自助棋牌室(演示店)', '冰镇可乐', '330ml罐装', '', '', 1, 500, '罐', '[{"value":"温度","detail":["冰","常温"]}]', '[{"value1":"冰","value2":"","detail":{"温度":"冰"},"pic":"","price":500,"stock":100},{"value1":"常温","value2":"","detail":{"温度":"常温"},"pic":"","price":500,"stock":100}]', '1', 1),
(1, 1, '杭州XX自助棋牌室(演示店)', '矿泉水', '550ml', '', '', 1, 300, '瓶', NULL, '[{"value1":"","value2":"","detail":{},"pic":"","price":300,"stock":200}]', '1', 1),
(1, 1, '杭州XX自助棋牌室(演示店)', '瓜子', '原味瓜子500g', '', '', 2, 1200, '袋', NULL, '[{"value1":"","value2":"","detail":{},"pic":"","price":1200,"stock":50}]', '1', 1);

UPDATE group_pay SET platform = 1 WHERE ticket_no = 'MT88888888';
UPDATE group_pay SET platform = 2 WHERE ticket_no = 'MT66666666';
