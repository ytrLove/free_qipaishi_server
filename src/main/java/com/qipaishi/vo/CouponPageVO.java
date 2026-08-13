package com.qipaishi.vo;

import lombok.Data;

@Data
public class CouponPageVO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private Integer status;
    private Long storeId;
    private Long roomId;
    private Boolean nightLong;
    private String startTime;
    private String endTime;
}
