package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.service.ChartService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/member/chart")
@RequiredArgsConstructor
public class ChartController {

    private final ChartService chartService;

    @PostMapping("/getRevenueChart")
    public R<Map<String, Object>> getRevenueChart(@RequestBody ChartReq req) {
        return R.ok(chartService.getRevenueChart(req.getStoreId()));
    }

    @PostMapping("/getBusinessStatistics")
    public R<Map<String, Object>> getBusinessStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getBusinessStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/getRevenueStatistics")
    public R<List<Map<String, Object>>> getRevenueStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getRevenueStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/getOrderStatistics")
    public R<List<Map<String, Object>>> getOrderStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getOrderStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/getMemberStatistics")
    public R<List<Map<String, Object>>> getMemberStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getMemberStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/getRoomUseStatistics")
    public R<List<Map<String, Object>>> getRoomUseStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getRoomUseStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/getRoomUseHourStatistics")
    public R<List<Map<String, Object>>> getRoomUseHourStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getRoomUseHourStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/getIncomeStatistics")
    public R<List<Map<String, Object>>> getIncomeStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getIncomeStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/getRechargeStatistics")
    public R<List<Map<String, Object>>> getRechargeStatistics(@RequestBody ChartReq req) {
        return R.ok(chartService.getRechargeStatistics(req.getStoreId(), req.getStartTime(), req.getEndTime()));
    }

    @Data
    public static class ChartReq {
        private Long storeId;
        private String startTime;
        private String endTime;
    }
}
