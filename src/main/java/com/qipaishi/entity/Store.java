package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("store")
public class Store {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String storeName;
    private String cityName;
    private BigDecimal lat;
    private BigDecimal lon;
    private String address;
    private String kefuPhone;
    private String headImg;
    private String bannerImg;
    private String storeEnvImg;
    private String qrCode;
    private String notice;
    private Boolean simpleModel;
    private String wifiInfo;
    private String wifiPwd;
    private Integer clearTime;
    private Integer txHour;
    private Integer txStartHour;
    private Boolean showTxPrice;
    private Integer status;
    private LocalDateTime expireTime;
    private String lockData;
    private String btnImg;
    private String qhImg;
    private String tgImg;
    private String czImg;
    private String openImg;
    private String wifiImg;
    private String kfImg;
    private String orderWebhook;
    private Boolean clearOpen;
    private Integer delayLight;
    private Boolean orderDoorOpen;
    private Boolean clearOpenDoor;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
