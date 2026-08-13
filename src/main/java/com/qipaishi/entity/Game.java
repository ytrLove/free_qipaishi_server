package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("game")
public class Game {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    Long userId; Long storeId; Long roomId; String ruleDesc; Integer userNum; LocalDateTime startTime; LocalDateTime endTime; Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

