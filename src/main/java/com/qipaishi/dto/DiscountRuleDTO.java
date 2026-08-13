package com.qipaishi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DiscountRuleDTO {

    private Long discountId;
    private BigDecimal payMoney;
    private BigDecimal giftMoney;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime expriceTime;
    private Integer status;
}
