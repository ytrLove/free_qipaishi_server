package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.PkgDTO;
import com.qipaishi.service.PkgService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member/pkg")
@RequiredArgsConstructor
public class PkgController {

    private final PkgService pkgService;

    @PostMapping("/getPkgPage")
    public R<PageDTO<PkgDTO>> getPkgPage(@RequestBody PkgPageReq req) {
        return R.ok(pkgService.getPkgPage(req.getStoreId(), req.getRoomId()));
    }

    @lombok.Data
    public static class PkgPageReq {
        private Long storeId;
        private Long roomId;
    }
}
