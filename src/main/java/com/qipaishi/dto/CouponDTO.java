package com.qipaishi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CouponDTO {

    private Long couponId;
    private String couponName;
    private Integer type;
    private BigDecimal price;
    private BigDecimal minUsePrice;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime expriceTime;
    private Integer roomType;
    private Integer status;
    private Long storeId;
    private String storeName;
}
