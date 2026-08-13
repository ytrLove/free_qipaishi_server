package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("room_order")
public class RoomOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private String orderNo;
    private String orderKey;
    private Long userId;
    private Long storeId;
    private Long roomId;
    private Integer status;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer payType;
    private Long payPrice;
    private Long realPayPrice;
    private Long deposit;
    private Long couponId;
    private Long pkgId;
    private Long userCardId;
    private String groupPayNo;
    private Boolean nightLong;
    private Boolean paid;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
