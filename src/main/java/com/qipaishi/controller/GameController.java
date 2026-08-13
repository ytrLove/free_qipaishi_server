package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.service.GameService;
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
@RequestMapping("/member/game")
@RequiredArgsConstructor
public class GameController {

    private final GameService gameService;

    @PostMapping("/getGamePage")
    public R<PageDTO<Map<String, Object>>> getGamePage(@RequestBody GamePageReq req) {
        return R.ok(gameService.getGamePage(req.getPageNo(), req.getPageSize(), req.getStoreId(), req.getStatus()));
    }

    @PostMapping("/deleteUser/{gameId}/{userId}")
    public R<Void> deleteUser(@PathVariable Long gameId, @PathVariable Long userId) {
        gameService.deleteUser(gameId, userId);
        return R.ok();
    }

    @PostMapping("/join/{gameId}")
    public R<Void> join(@PathVariable Long gameId) {
        gameService.join(gameId);
        return R.ok();
    }

    @PostMapping("/save")
    public R<Void> save(@RequestBody GameSaveReq req) {
        gameService.save(req.getStoreId(), req.getRoomId(), req.getRuleDesc(), req.getUserNum(),
                req.getStartTime(), req.getEndTime());
        return R.ok();
    }

    @Data
    public static class GamePageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Long storeId;
        private Integer status;
    }

    @Data
    public static class GameSaveReq {
        private Long storeId;
        private Long roomId;
        private String ruleDesc;
        private Integer userNum;
        private String startTime;
        private String endTime;
    }
}
