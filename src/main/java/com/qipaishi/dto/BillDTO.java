package com.qipaishi.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BillDTO {

    private Long id;
    private Integer type;
    private BigDecimal money;
    private String remark;
    private Long storeId;
    private String storeName;
    private LocalDateTime createTime;
}
