package com.qipaishi.vo;

import lombok.Data;

@Data
public class BillPageVO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private String startTime;
    private String endTime;
}
