package com.qipaishi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderTimeItem {

    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime endTime;
}
