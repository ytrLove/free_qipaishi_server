package com.qipaishi.vo;

import lombok.Data;

@Data
public class SaveOrderVO {

    private Long roomId;
    private Long couponId;
    private Long pkgId;
    private Boolean nightLong;
    private String startTime;
    private String endTime;
    private Integer payType;
    private String groupPayNo;
    private String orderNo;
    private Long userCardId;
}
