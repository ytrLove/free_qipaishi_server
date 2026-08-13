package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("clear_bill")
public class ClearBill {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    Long userId; Long storeId; Long money; Integer taskCount; LocalDateTime startTime; LocalDateTime endTime;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

