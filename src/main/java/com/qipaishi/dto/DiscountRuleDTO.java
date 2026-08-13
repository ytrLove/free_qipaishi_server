package com.qipaishi.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DiscountRuleDTO {

    private Long discountId;
    private Long storeId;
    private BigDecimal payMoney;
    private BigDecimal giftMoney;
    private LocalDateTime expriceTime;
    private Integer status;
}
