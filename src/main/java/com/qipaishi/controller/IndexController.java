package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.BannerDTO;
import com.qipaishi.dto.GroupPayDTO;
import com.qipaishi.dto.KeyValueDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.RoomDTO;
import com.qipaishi.dto.StoreDTO;
import com.qipaishi.service.IndexService;
import com.qipaishi.vo.StoreListVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/member/index")
@RequiredArgsConstructor
public class IndexController {

    private final IndexService indexService;

    @PostMapping("/getRoomInfoList")
    public R<List<RoomDTO>> getRoomInfoList(@RequestBody RoomListReq req) {
        return R.ok(indexService.getRoomInfoList(req.getStoreId(), req.getRoomClass()));
    }

    @PostMapping("/getRoomInfoList/{storeId}")
    public R<List<RoomDTO>> getRoomInfoListByPath(@PathVariable Long storeId, @RequestBody(required = false) RoomListReq req) {
        return R.ok(indexService.getRoomInfoList(storeId, req == null ? null : req.getRoomClass()));
    }

    @GetMapping("/getStoreInfo/{storeId}")
    public R<StoreDTO> getStoreInfo(@PathVariable Long storeId) {
        return R.ok(indexService.getStoreInfo(storeId));
    }

    @GetMapping("/getCityList")
    public R<List<String>> getCityList() {
        return R.ok(indexService.getCityList());
    }

    @GetMapping("/getStoreList")
    public R<List<KeyValueDTO>> getStoreDropdown(@RequestParam(required = false) String cityName) {
        return R.ok(indexService.getStoreDropdown(cityName));
    }

    @PostMapping("/getStoreList")
    public R<PageDTO<StoreDTO>> getStoreList(@RequestBody StoreListVO vo) {
        return R.ok(indexService.getStoreList(vo));
    }

    @GetMapping("/getBannerList")
    public R<List<BannerDTO>> getBannerList() {
        return R.ok(indexService.getBannerList());
    }

    @PostMapping("/getRoomInfo/{roomId}")
    public R<RoomDTO> getRoomInfo(@PathVariable Long roomId) {
        return R.ok(indexService.getRoomInfo(roomId));
    }

    @GetMapping("/getRoomList/{storeId}")
    public R<List<KeyValueDTO>> getRoomList(@PathVariable Long storeId) {
        return R.ok(indexService.getRoomDropdown(storeId));
    }

    @PostMapping("/groupPay/getListByPhone")
    public R<List<GroupPayDTO>> getGroupPayList(@RequestBody GroupPayListReq req) {
        return R.ok(indexService.getGroupPayListByPhone(req.getStoreId()));
    }

    @GetMapping("/getSysInfo")
    public R<String> getSysInfo() {
        return R.ok(indexService.getSysInfo());
    }

    @lombok.Data
    public static class RoomListReq {
        private Long storeId;
        private Integer roomClass;
    }

    @lombok.Data
    public static class GroupPayListReq {
        private Long storeId;
    }
}
