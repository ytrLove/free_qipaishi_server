package com.qipaishi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
public class RoomDTO {

    private Long roomId;
    private Long storeId;
    private String roomName;
    private String roomCallName;
    private Integer roomClass;
    private Integer roomType;
    private String label;
    private String imageUrls;
    private BigDecimal price;
    private BigDecimal workPrice;
    private Boolean enableWorkPrice;
    private BigDecimal tongxiaoPrice;
    private BigDecimal deposit;
    private Integer minHour;
    private Integer leadHour;
    private Integer txHour;
    private Integer txStartHour;
    private Integer clearTime;
    private Integer status;
    private Integer sortId;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime endTime;
    private List<OrderTimeItem> orderTimeList;
    private List<TimeSlotItem> timeSlot;
    private Map<String, List<List<OrderTimeItem>>> disabledTimeSlot;
}
