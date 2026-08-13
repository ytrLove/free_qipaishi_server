package com.qipaishi.vo;

import lombok.Data;

@Data
public class OrderPageVO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private Integer status;
    private String orderColumn;
    private Long storeId;
    private Long userId;
}
