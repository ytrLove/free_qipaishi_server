package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("yd_cancel_auth")
public class YdCancelAuth {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    Long storeId; Long orderId; Integer auditResult;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

