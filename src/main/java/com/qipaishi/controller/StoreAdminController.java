package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.DiscountRuleDTO;
import com.qipaishi.dto.KeyValueDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.RoomDTO;
import com.qipaishi.entity.Device;
import com.qipaishi.entity.FaceBlacklist;
import com.qipaishi.entity.FaceRecord;
import com.qipaishi.entity.Room;
import com.qipaishi.entity.Store;
import com.qipaishi.entity.StoreSound;
import com.qipaishi.service.StoreAdminService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/member/store")
@RequiredArgsConstructor
public class StoreAdminController {

    private final StoreAdminService storeAdminService;

    @GetMapping("/getStoreList")
    public R<List<KeyValueDTO>> getStoreList() {
        return R.ok(storeAdminService.getMyStoreList());
    }

    @PostMapping("/getPageList")
    public R<PageDTO<Store>> getPageList(@RequestBody PageReq req) {
        return R.ok(storeAdminService.getPageList(req.getPageNo(), req.getPageSize(), req.getName()));
    }

    @GetMapping("/getDetail/{storeId}")
    public R<Store> getDetail(@PathVariable Long storeId) {
        return R.ok(storeAdminService.getDetail(storeId));
    }

    @PostMapping("/save")
    public R<Void> save(@RequestBody Store store) {
        storeAdminService.save(store);
        return R.ok();
    }

    @GetMapping("/getRoomInfoList/{storeId}")
    public R<List<RoomDTO>> getRoomInfoListPath(@PathVariable Long storeId) {
        return R.ok(storeAdminService.getRoomInfoList(storeId));
    }

    @PostMapping("/getRoomInfoList")
    public R<List<RoomDTO>> getRoomInfoList(@RequestBody(required = false) StoreIdReq req,
                                            @RequestParam(required = false) Long storeId) {
        Long sid = req != null && req.getStoreId() != null ? req.getStoreId() : storeId;
        return R.ok(storeAdminService.getRoomInfoList(sid));
    }

    @GetMapping("/getRoomList/{storeId}")
    public R<List<KeyValueDTO>> getRoomList(@PathVariable Long storeId) {
        return R.ok(storeAdminService.getRoomDropdown(storeId));
    }

    @GetMapping("/getRoomDetail/{roomId}")
    public R<RoomDTO> getRoomDetail(@PathVariable Long roomId) {
        return R.ok(storeAdminService.getRoomDetail(roomId));
    }

    @PostMapping("/saveRoomDetail")
    public R<Void> saveRoomDetail(@RequestBody Room room) {
        storeAdminService.saveRoomDetail(room);
        return R.ok();
    }

    @PostMapping("/deleteRoomInfo/{roomId}")
    public R<Void> deleteRoomInfo(@PathVariable Long roomId) {
        storeAdminService.deleteRoomInfo(roomId);
        return R.ok();
    }

    @PostMapping("/openRoomDoor/{roomId}")
    public R<Void> openRoomDoor(@PathVariable Long roomId) {
        storeAdminService.openRoomDoor(roomId);
        return R.ok();
    }

    @PostMapping("/closeRoomDoor/{roomId}")
    public R<Void> closeRoomDoor(@PathVariable Long roomId) {
        storeAdminService.closeRoomDoor(roomId);
        return R.ok();
    }

    @PostMapping("/openStoreDoor/{storeId}")
    public R<Void> openStoreDoor(@PathVariable Long storeId) {
        storeAdminService.openStoreDoor(storeId);
        return R.ok();
    }

    @PostMapping("/getLockPwd")
    public R<String> getLockPwd(@RequestBody LockPwdReq req) {
        return R.ok(storeAdminService.getLockPwd(req.getStoreId(), req.getRoomId()));
    }

    @PostMapping("/disableRoom/{roomId}")
    public R<Void> disableRoom(@PathVariable Long roomId) {
        storeAdminService.disableRoom(roomId);
        return R.ok();
    }

    @PostMapping("/runYunlaba")
    public R<Void> runYunlaba(@RequestBody(required = false) YunlabaReq req) {
        storeAdminService.runYunlaba(req == null ? null : req.getStoreId(), req == null ? null : req.getRoomId());
        return R.ok();
    }

    @PostMapping("/testYunlaba/{roomId}")
    public R<Void> testYunlaba(@PathVariable Long roomId) {
        storeAdminService.testYunlaba(roomId);
        return R.ok();
    }

    @GetMapping("/clearAndFinish/{roomId}")
    public R<Void> clearAndFinish(@PathVariable Long roomId) {
        storeAdminService.clearAndFinish(roomId);
        return R.ok();
    }

    @GetMapping("/finishRoomOrder/{roomId}")
    public R<Void> finishRoomOrder(@PathVariable Long roomId) {
        storeAdminService.finishRoomOrder(roomId);
        return R.ok();
    }

    @PostMapping("/controlKT")
    public R<Void> controlKT(@RequestBody ControlKTReq req) {
        storeAdminService.controlKT(req.getRoomId(), req.getCmd());
        return R.ok();
    }

    @PostMapping("/addLock")
    public R<Object> addLock(@RequestBody LockReq req) {
        return R.ok(storeAdminService.addLock(req.getLockData(), req.getUpData(), req.getDeviceSn()));
    }

    @PostMapping("/addDevice")
    public R<Void> addDevice(@RequestBody Device device) {
        storeAdminService.addDevice(device);
        return R.ok();
    }

    @PostMapping("/delDevice/{deviceId}")
    public R<Void> delDevice(@PathVariable Long deviceId) {
        storeAdminService.delDevice(deviceId);
        return R.ok();
    }

    @PostMapping("/getGroupPayAuthUrl")
    public R<String> getGroupPayAuthUrl(@RequestBody GroupPayAuthReq req) {
        return R.ok(storeAdminService.getGroupPayAuthUrl(req.getStoreId(), req.getGroupPayType()));
    }

    @PostMapping("/getDiscountRulesPage")
    public R<PageDTO<DiscountRuleDTO>> getDiscountRulesPage(@RequestBody PageReq req) {
        return R.ok(storeAdminService.getDiscountRulesPage(req.getPageNo(), req.getPageSize(), req.getStoreId()));
    }

    @PostMapping("/changeDiscountRulesStatus/{discountId}")
    public R<Void> changeDiscountRulesStatus(@PathVariable Long discountId) {
        storeAdminService.changeDiscountRulesStatus(discountId);
        return R.ok();
    }

    @GetMapping("/getDiscountRuleDetail/{discountId}")
    public R<DiscountRuleDTO> getDiscountRuleDetail(@PathVariable Long discountId) {
        return R.ok(storeAdminService.getDiscountRuleDetail(discountId));
    }

    @PostMapping("/saveDiscountRuleDetail")
    public R<Void> saveDiscountRuleDetail(@RequestBody DiscountRuleDTO dto) {
        storeAdminService.saveDiscountRuleDetail(dto);
        return R.ok();
    }

    @GetMapping("/getStoreSoundInfo/{storeId}")
    public R<StoreSound> getStoreSoundInfo(@PathVariable Long storeId) {
        return R.ok(storeAdminService.getStoreSoundInfo(storeId));
    }

    @PostMapping("/saveStoreSoundInfo")
    public R<Void> saveStoreSoundInfo(@RequestBody StoreSound sound) {
        storeAdminService.saveStoreSoundInfo(sound);
        return R.ok();
    }

    @PostMapping("/getFaceBlacklistPage")
    public R<PageDTO<FaceBlacklist>> getFaceBlacklistPage(@RequestBody PageReq req) {
        return R.ok(storeAdminService.getFaceBlacklistPage(req.getPageNo(), req.getPageSize(), req.getStoreId()));
    }

    @PostMapping("/moveFaceById/{id}")
    public R<Void> moveFaceById(@PathVariable Long id) {
        storeAdminService.moveFaceById(id);
        return R.ok();
    }

    @PostMapping("/getFaceRecordPage")
    public R<PageDTO<FaceRecord>> getFaceRecordPage(@RequestBody PageReq req) {
        return R.ok(storeAdminService.getFaceRecordPage(req.getPageNo(), req.getPageSize(), req.getStoreId()));
    }

    @PostMapping("/moveFaceByRecord")
    public R<Void> moveFaceByRecord(@RequestBody MoveFaceReq req) {
        storeAdminService.moveFaceByRecord(req.getId(), req.getRemark());
        return R.ok();
    }

    @PostMapping("/vip/blacklist")
    public R<PageDTO<FaceBlacklist>> vipBlacklist(@RequestBody BlacklistReq req) {
        return R.ok(storeAdminService.getVipBlacklist(req.getStoreId(), req.getPageNo(), req.getPageSize()));
    }

    @PostMapping("/addBlackList")
    public R<Void> addBlackList(@RequestBody BlacklistReq req) {
        storeAdminService.addVipBlacklist(req.getPhone(), req.getStoreId());
        return R.ok();
    }

    @PostMapping("/remove/{id}")
    public R<Void> removeBlacklist(@PathVariable Long id) {
        storeAdminService.removeVipBlacklist(id);
        return R.ok();
    }

    @Data
    public static class PageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private String name;
        private Long storeId;
    }

    @Data
    public static class StoreIdReq {
        private Long storeId;
    }

    @Data
    public static class LockPwdReq {
        private Long storeId;
        private Long roomId;
    }

    @Data
    public static class YunlabaReq {
        private Long storeId;
        private Long roomId;
    }

    @Data
    public static class ControlKTReq {
        private Long roomId;
        private Integer cmd;
    }

    @Data
    public static class LockReq {
        private String lockData;
        private String upData;
        private String deviceSn;
    }

    @Data
    public static class GroupPayAuthReq {
        private Long storeId;
        private Integer groupPayType;
    }

    @Data
    public static class MoveFaceReq {
        private Long id;
        private String remark;
    }

    @Data
    public static class BlacklistReq {
        private Long storeId;
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private String phone;
    }
}
