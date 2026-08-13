package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("face_record")
public class FaceRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    Long storeId; String name; Integer type; String remark;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

