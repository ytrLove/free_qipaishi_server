package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.entity.Device;
import com.qipaishi.service.StoreAdminService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member/device")
@RequiredArgsConstructor
public class DeviceController {

    private final StoreAdminService storeAdminService;

    @PostMapping("/getDevicePage")
    public R<PageDTO<Device>> getDevicePage(@RequestBody DevicePageReq req) {
        return R.ok(storeAdminService.getDevicePage(req.getPageNo(), req.getPageSize(), req.getType(), req.getStoreId()));
    }

    @Data
    public static class DevicePageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Integer type;
        private Long storeId;
    }
}
