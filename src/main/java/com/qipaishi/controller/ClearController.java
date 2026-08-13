package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.service.ClearService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/member/clear")
@RequiredArgsConstructor
public class ClearController {

    private final ClearService clearService;

    @PostMapping("/getClearPage")
    public R<PageDTO<Map<String, Object>>> getClearPage(@RequestBody ClearPageReq req) {
        return R.ok(clearService.getClearPage(req.getPageNo(), req.getPageSize(), req.getStoreId(),
                req.getStatus(), req.getStartTime(), req.getEndTime()));
    }

    @GetMapping("/getDetail/{clearId}")
    public R<Map<String, Object>> getDetail(@PathVariable Long clearId) {
        return R.ok(clearService.getDetail(clearId));
    }

    @PostMapping("/jiedan/{id}")
    public R<Void> jiedan(@PathVariable Long id) {
        clearService.jiedan(id);
        return R.ok();
    }

    @PostMapping("/cancel/{id}")
    public R<Void> cancel(@PathVariable Long id) {
        clearService.cancel(id);
        return R.ok();
    }

    @PostMapping("/start/{id}")
    public R<Void> start(@PathVariable Long id) {
        clearService.start(id);
        return R.ok();
    }

    @PostMapping("/openStoreDoor/{id}")
    public R<Void> openStoreDoor(@PathVariable Long id) {
        clearService.openStoreDoor(id);
        return R.ok();
    }

    @PostMapping("/openRoomDoor/{id}")
    public R<Void> openRoomDoor(@PathVariable Long id) {
        clearService.openRoomDoor(id);
        return R.ok();
    }

    @PostMapping("/finish/{id}")
    public R<Void> finish(@PathVariable Long id, @RequestBody FinishReq req) {
        clearService.finish(id, req.getLat(), req.getLon(), req.getImgs());
        return R.ok();
    }

    @GetMapping("/getChartData")
    public R<Map<String, Object>> getChartData() {
        return R.ok(clearService.getChartData());
    }

    @PostMapping("/getClearBillPage")
    public R<PageDTO<Map<String, Object>>> getClearBillPage(@RequestBody BillPageReq req) {
        return R.ok(clearService.getClearBillPage(req.getPageNo(), req.getPageSize()));
    }

    @Data
    public static class ClearPageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Long storeId;
        private Long userId;
        private Integer status;
        private String startTime;
        private String endTime;
    }

    @Data
    public static class FinishReq {
        private BigDecimal lat;
        private BigDecimal lon;
        private String imgs;
    }

    @Data
    public static class BillPageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
    }
}
