package com.qipaishi.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PayResultDTO {

    private String orderNo;
    private BigDecimal payPrice;
    private String timeStamp;
    private String nonceStr;
    private String pkg;
    private String signType;
    private String paySign;
}
