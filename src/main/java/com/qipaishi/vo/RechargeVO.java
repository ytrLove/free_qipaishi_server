package com.qipaishi.vo;

import lombok.Data;

@Data
public class RechargeVO {

    private Long userId;
    private Long storeId;
    private Long price;
    private String orderNo;
}
