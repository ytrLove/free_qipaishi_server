package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("store_sound")
public class StoreSound {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    Long storeId; String welcomeText; String endText30; String endText5; String nightText; String customizeText;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

