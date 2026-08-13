package com.qipaishi.vo;

import lombok.Data;

@Data
public class PreOrderVO {

    private Long roomId;
    private Integer payType;
    private Long couponId;
    private Long pkgId;
    private Boolean nightLong;
    private String startTime;
    private String endTime;
    private Long userCardId;
    private Long orderId;
    private String groupPayNo;
    private String orderNo;
}
