package com.qipaishi.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PkgDTO {

    private Long pkgId;
    private String pkgName;
    private Integer hours;
    private BigDecimal price;
    private List<Integer> enableWeek;
    private List<Integer> enableTime;
    private Integer roomType;
    private Boolean balanceBuy;
}
