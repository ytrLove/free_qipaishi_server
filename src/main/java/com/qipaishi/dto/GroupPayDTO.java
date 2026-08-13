package com.qipaishi.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GroupPayDTO {

    private String ticketNo;
    private Long storeId;
    private String storeName;
    private Integer hours;
    private Integer status;
    private LocalDateTime expireTime;
}
