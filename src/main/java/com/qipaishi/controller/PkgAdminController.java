package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.service.PkgService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/member/pkg/admin")
@RequiredArgsConstructor
public class PkgAdminController {

    private final PkgService pkgService;

    @PostMapping("/getAdminPkgPage")
    public R<PageDTO<Map<String, Object>>> getAdminPkgPage(@RequestBody PkgAdminPageReq req) {
        return R.ok(pkgService.getAdminPkgPage(req.getPageNo(), req.getPageSize(), req.getEnable(), req.getStoreId()));
    }

    @PostMapping("/saveAdminPkg")
    public R<Void> saveAdminPkg(@RequestBody Map<String, Object> req) {
        pkgService.saveAdminPkg(req);
        return R.ok();
    }

    @PostMapping("/enable/{pkgId}")
    public R<Void> enable(@PathVariable Long pkgId) {
        pkgService.enablePkg(pkgId);
        return R.ok();
    }

    @Data
    public static class PkgAdminPageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Boolean enable;
        private Long storeId;
    }
}
