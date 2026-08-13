package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("reserve_rule")
public class ReserveRule {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    Long storeId; Boolean refundable; Integer addOrderBefore; Integer refundBefore; String notifyPhone; Boolean irregularRefund; String latestPeriodRulePoint;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

