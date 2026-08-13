package com.qipaishi.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class StoreDTO {

    private Long storeId;
    private String storeName;
    private String cityName;
    private String address;
    private BigDecimal lat;
    private BigDecimal lon;
    private String kefuPhone;
    private String headImg;
    private String bannerImg;
    private String storeEnvImg;
    private Boolean simpleModel;
    private String wifiInfo;
    private String wifiPwd;
    private Integer clearTime;
    private Integer txHour;
    private Integer txStartHour;
    private Boolean showTxPrice;
    private List<Integer> roomClassList;
}
