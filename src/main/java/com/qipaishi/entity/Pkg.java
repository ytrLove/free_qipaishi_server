package com.qipaishi.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("pkg")
public class Pkg {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long tenantId;
    private Long storeId;
    private String pkgName;
    private Integer hours;
    private Long price;
    private String enableWeek;
    private String enableTime;
    private Integer roomType;
    private Boolean balanceBuy;
    private Integer status;
    private Boolean enable;
    private Integer expireDay;
    private Integer maxNum;
    private String mtId;
    private String dyId;
    private String ksId;
    private String enableRoom;
    private Boolean enableHoliday;
    private Integer sortId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
