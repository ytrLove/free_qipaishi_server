package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("room")
public class Room {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long storeId;
    private String roomName;
    private String roomCallName;
    private Integer roomClass;
    private Integer roomType;
    private String label;
    private String imageUrls;
    private Long price;
    private Long workPrice;
    private Boolean enableWorkPrice;
    private Long tongxiaoPrice;
    private Long deposit;
    private Integer minHour;
    private Integer leadHour;
    private Integer txHour;
    private Integer txStartHour;
    private Integer status;
    private Integer sortId;
    private Boolean jumpClear;
    private Boolean reserve;
    private String banTimeStart;
    private String banTimeEnd;
    private String yunlabaSound;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
