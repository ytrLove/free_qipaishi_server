package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.CardDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/member/card")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping("/getSaleCardPage")
    public R<PageDTO<CardDTO>> getSaleCardPage(@RequestBody CardPageReq req) {
        return R.ok(cardService.getSaleCardPage(req.getPageNo(), req.getPageSize(), req.getStoreId()));
    }

    @PostMapping("/getMyCardPage")
    public R<PageDTO<CardDTO>> getMyCardPage(@RequestBody CardPageReq req) {
        return R.ok(cardService.getMyCardPage(req.getPageNo(), req.getPageSize()));
    }

    @lombok.Data
    public static class CardPageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Long storeId;
        private Long userId;
    }
}
