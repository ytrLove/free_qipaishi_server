package com.qipaishi.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CardDTO {

    private Long cardId;
    private String cardName;
    private Integer hours;
    private BigDecimal price;
    private List<Integer> enableWeek;
    private List<Integer> enableTime;
    private Integer status;
    @JsonFormat(pattern = "yyyy/MM/dd HH:mm")
    private LocalDateTime expireTime;
    private Long storeId;
}
