package com.qipaishi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderDTO {

    private Long orderId;
    private String orderNo;
    private String orderKey;
    private Long userId;
    private Long storeId;
    private String storeName;
    private Long roomId;
    private String roomName;
    private Integer roomType;
    private Integer roomClass;
    private Integer status;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime endTime;
    private Integer payType;
    private BigDecimal payPrice;
    private BigDecimal realPayPrice;
    private BigDecimal deposit;
    private Boolean nightLong;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime createTime;
    private String kefuPhone;
    private String wifiInfo;
    private String wifiPwd;
    private Integer kongtiaoCount;
    private Boolean lockData;
    private BigDecimal roomPrice;
    private BigDecimal workPrice;
    private BigDecimal lat;
    private BigDecimal lon;
    private String address;
    private String groupPayNo;
    private String couponName;
    private String pkgName;
    private BigDecimal bargainPrice;
}
