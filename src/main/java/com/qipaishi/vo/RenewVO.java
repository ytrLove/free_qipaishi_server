package com.qipaishi.vo;

import lombok.Data;

@Data
public class RenewVO {

    private Long orderId;
    private Long couponId;
    private String endTime;
    private Integer payType;
    private String orderNo;
    private Long pkgId;
    private String groupPayNo;
}
