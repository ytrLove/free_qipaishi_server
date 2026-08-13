package com.qipaishi.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class StoreListVO {

    private Integer pageNo = 1;
    private Integer pageSize = 10;
    private String cityName;
    private BigDecimal lat;
    private BigDecimal lon;
    private String name;
    private Boolean often;
}
