package com.qipaishi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class GroupPayDTO {

    private String ticketNo;
    private Long storeId;
    private String storeName;
    private Integer hours;
    private Integer status;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime expireTime;
}
