package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("clear_order")
public class ClearOrder {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    String orderNo; Long storeId; Long roomId; Long userId; Integer status; BigDecimal lat; BigDecimal lon; String imgs; Boolean complaint; String complaintDesc; Long settlementMoney; LocalDateTime finishTime; LocalDateTime settlementTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    public Long getClearId() {
        return getId();
    }
}

