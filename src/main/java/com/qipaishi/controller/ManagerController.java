package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.CouponDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.entity.ClearOrder;
import com.qipaishi.entity.StoreAdmin;
import com.qipaishi.entity.StoreCleaner;
import com.qipaishi.service.ManagerService;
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
@RequestMapping("/member/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    @PostMapping("/getAdminUserPage")
    public R<PageDTO<StoreAdmin>> getAdminUserPage(@RequestBody PageReq req) {
        return R.ok(managerService.getAdminUserPage(req.getPageNo(), req.getPageSize(), req.getStoreId()));
    }

    @PostMapping("/deleteAdminUser/{storeId}/{userId}")
    public R<Void> deleteAdminUser(@PathVariable Long storeId, @PathVariable Long userId) {
        managerService.deleteAdminUser(storeId, userId);
        return R.ok();
    }

    @PostMapping("/saveAdminUser")
    public R<Void> saveAdminUser(@RequestBody AdminUserReq req) {
        managerService.saveAdminUser(req.getStoreId(), req.getName(), req.getMobile(), req.getIsAdmin());
        return R.ok();
    }

    @PostMapping("/getClearUserPage")
    public R<PageDTO<StoreCleaner>> getClearUserPage(@RequestBody PageReq req) {
        return R.ok(managerService.getClearUserPage(req.getPageNo(), req.getPageSize(), req.getStoreId()));
    }

    @PostMapping("/deleteClearUser/{storeId}/{userId}")
    public R<Void> deleteClearUser(@PathVariable Long storeId, @PathVariable Long userId) {
        managerService.deleteClearUser(storeId, userId);
        return R.ok();
    }

    @PostMapping("/saveClearUser")
    public R<Void> saveClearUser(@RequestBody ClearUserReq req) {
        managerService.saveClearUser(req.getStoreId(), req.getName(), req.getMobile());
        return R.ok();
    }

    @PostMapping("/useGroupNo")
    public R<Void> useGroupNo(@RequestBody GroupNoReq req) {
        managerService.useGroupNo(req.getStoreId(), req.getGroupPayNo());
        return R.ok();
    }

    @PostMapping("/getCouponPage")
    public R<PageDTO<CouponDTO>> getCouponPage(@RequestBody CouponPageReq req) {
        return R.ok(managerService.getCouponPage(req.getPageNo(), req.getPageSize(), req.getStoreId(),
                req.getType(), req.getRoomId(), req.getOrderHour()));
    }

    @PostMapping("/giftCoupon")
    public R<Void> giftCoupon(@RequestBody GiftCouponReq req) {
        managerService.giftCoupon(req.getCouponId(), req.getUserId());
        return R.ok();
    }

    @GetMapping("/getCouponDetail/{couponId}")
    public R<CouponDTO> getCouponDetail(@PathVariable Long couponId) {
        return R.ok(managerService.getCouponDetail(couponId));
    }

    @PostMapping("/saveCouponDetail")
    public R<Void> saveCouponDetail(@RequestBody CouponDTO dto) {
        managerService.saveCouponDetail(dto);
        return R.ok();
    }

    @PostMapping("/getOrderPage")
    public R<PageDTO<Map<String, Object>>> getOrderPage(@RequestBody OrderPageReq req) {
        return R.ok(managerService.getOrderPage(req.getPageNo(), req.getPageSize(), req.getStatus(),
                req.getStoreId(), req.getUserId(), req.getOrderColumn()));
    }

    @PostMapping("/changeOrderUser")
    public R<Void> changeOrderUser(@RequestBody ChangeOrderUserReq req) {
        managerService.changeOrderUser(req.getOrderId(), req.getMobile());
        return R.ok();
    }

    @PostMapping("/changeOrder")
    public R<Void> changeOrder(@RequestBody ChangeOrderReq req) {
        managerService.changeOrder(req.getOrderId(), req.getRoomId(), req.getStartTime(), req.getEndTime());
        return R.ok();
    }

    @PostMapping("/cancelOrder/{orderId}")
    public R<Void> cancelOrder(@PathVariable Long orderId) {
        managerService.cancelOrder(orderId);
        return R.ok();
    }

    @PostMapping("/refundOrder/{orderId}")
    public R<Void> refundOrder(@PathVariable Long orderId) {
        managerService.refundOrder(orderId);
        return R.ok();
    }

    @PostMapping("/renewByAdmin")
    public R<Void> renewByAdmin(@RequestBody RenewAdminReq req) {
        managerService.renewByAdmin(req.getOrderId(), req.getEndTime(), req.getPayType(), req.getOrderNo());
        return R.ok();
    }

    @PostMapping("/getMemberPage")
    public R<PageDTO<Map<String, Object>>> getMemberPage(@RequestBody MemberPageReq req) {
        return R.ok(managerService.getMemberPage(req.getPageNo(), req.getPageSize(), req.getName(),
                req.getCloumnName(), req.getSortRule()));
    }

    @PostMapping("/recharge")
    public R<Void> recharge(@RequestBody RechargeAdminReq req) {
        managerService.recharge(req.getUserId(), req.getStoreId(), req.getMoney());
        return R.ok();
    }

    @PostMapping("/getClearManagerPage")
    public R<PageDTO<ClearOrder>> getClearManagerPage(@RequestBody ClearPageReq req) {
        return R.ok(managerService.getClearManagerPage(req.getPageNo(), req.getPageSize(), req.getStoreId(),
                req.getUserId(), req.getStatus(), req.getStartTime(), req.getEndTime()));
    }

    @PostMapping("/cancelClear/{id}")
    public R<Void> cancelClear(@PathVariable Long id) {
        managerService.cancelClear(id);
        return R.ok();
    }

    @PostMapping("/settlementClearUser")
    public R<Void> settlementClearUser(@RequestBody SettlementReq req) {
        managerService.settlementClearUser(req.getUserId(), req.getStoreId(), req.getMoney(),
                req.getStartTime(), req.getEndTime());
        return R.ok();
    }

    @PostMapping("/complaintClearInfo")
    public R<Void> complaintClearInfo(@RequestBody ComplaintReq req) {
        managerService.complaintClearInfo(req.getClearId(), req.getComplaint(), req.getComplaintDesc());
        return R.ok();
    }

    @PostMapping("/getUserCouponByAdmin")
    public R<List<CouponDTO>> getUserCouponByAdmin(@RequestBody UserIdReq req) {
        return R.ok(managerService.getUserCouponByAdmin(req.getUserId()));
    }

    @PostMapping("/revokeCoupon/{couponId}")
    public R<Void> revokeCoupon(@PathVariable Long couponId) {
        managerService.revokeCoupon(couponId);
        return R.ok();
    }

    @PostMapping("/getYDCancelAuthList/{storeId}")
    public R<List<Map<String, Object>>> getYDCancelAuthList(@PathVariable Long storeId) {
        return R.ok(managerService.getYDCancelAuthList(storeId));
    }

    @PostMapping("/auditYD")
    public R<Void> auditYD(@RequestBody AuditYDReq req) {
        managerService.auditYD(req.getAuditResult(), req.getStoreId(), req.getOrderId());
        return R.ok();
    }

    @PostMapping("/applyWithdrawal")
    public R<Map<String, Object>> applyWithdrawal() {
        return R.ok(managerService.applyWithdrawal());
    }

    @PostMapping("/submitOrder")
    public R<String> submitOrder(@RequestBody SubmitOrderReq req) {
        return R.ok(managerService.submitOrder(req.getRoomId(), req.getStartTime(), req.getEndTime(),
                req.getMobile(), req.getStatistics()));
    }

    @Data
    public static class PageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Long storeId;
    }

    @Data
    public static class AdminUserReq {
        private Long storeId;
        private String name;
        private String mobile;
        private Boolean isAdmin;
    }

    @Data
    public static class ClearUserReq {
        private Long storeId;
        private String name;
        private String mobile;
    }

    @Data
    public static class GroupNoReq {
        private Long storeId;
        private String groupPayNo;
    }

    @Data
    public static class CouponPageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Long storeId;
        private Integer type;
        private Long roomId;
        private Integer orderHour;
    }

    @Data
    public static class GiftCouponReq {
        private Long couponId;
        private Long userId;
    }

    @Data
    public static class OrderPageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private Integer status;
        private Long storeId;
        private Long userId;
        private String orderColumn;
    }

    @Data
    public static class ChangeOrderUserReq {
        private Long orderId;
        private String mobile;
    }

    @Data
    public static class ChangeOrderReq {
        private Long orderId;
        private Long roomId;
        private String startTime;
        private String endTime;
    }

    @Data
    public static class RenewAdminReq {
        private Long orderId;
        private String endTime;
        private Integer payType;
        private String orderNo;
    }

    @Data
    public static class MemberPageReq {
        private Integer pageNo = 1;
        private Integer pageSize = 10;
        private String name;
        private String cloumnName;
        private String sortRule;
    }

    @Data
    public static class RechargeAdminReq {
        private Long userId;
        private Long storeId;
        private BigDecimal money;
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
    public static class SettlementReq {
        private Long userId;
        private Long storeId;
        private BigDecimal money;
        private String startTime;
        private String endTime;
    }

    @Data
    public static class ComplaintReq {
        private Long clearId;
        private Boolean complaint;
        private String complaintDesc;
    }

    @Data
    public static class UserIdReq {
        private Long userId;
    }

    @Data
    public static class AuditYDReq {
        private Integer auditResult;
        private Long storeId;
        private Long orderId;
    }

    @Data
    public static class SubmitOrderReq {
        private Long roomId;
        private String startTime;
        private String endTime;
        private String mobile;
        private Boolean statistics;
    }
}
