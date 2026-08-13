package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("store_admin")
public class StoreAdmin {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    Long storeId; Long userId; String name; String mobile; Boolean isAdmin;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

