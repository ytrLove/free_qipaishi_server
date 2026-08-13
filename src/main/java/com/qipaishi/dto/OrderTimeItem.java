package com.qipaishi.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderTimeItem {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
