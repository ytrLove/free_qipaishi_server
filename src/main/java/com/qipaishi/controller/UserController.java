package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.BalanceDTO;
import com.qipaishi.dto.BillDTO;
import com.qipaishi.dto.CouponDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.PayResultDTO;
import com.qipaishi.entity.Member;
import com.qipaishi.service.UserService;
import com.qipaishi.vo.BillPageVO;
import com.qipaishi.vo.CouponPageVO;
import com.qipaishi.vo.RechargeVO;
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
@RequestMapping("/member/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/get")
    public R<Member> get() {
        return R.ok(userService.getCurrentUser());
    }

    @PostMapping("/getCouponPage")
    public R<PageDTO<CouponDTO>> getCouponPage(@RequestBody CouponPageVO vo) {
        return R.ok(userService.getCouponPage(vo));
    }

    @GetMapping("/getGiftBalanceList")
    public R<List<BillDTO>> getGiftBalanceList() {
        return R.ok(userService.getGiftBalanceList());
    }

    @PostMapping("/getMoneyBillPage")
    public R<PageDTO<BillDTO>> getMoneyBillPage(@RequestBody BillPageVO vo) {
        return R.ok(userService.getMoneyBillPage(vo));
    }

    @GetMapping("/getStoreBalance/{storeId}")
    public R<BalanceDTO> getStoreBalance(@PathVariable Long storeId) {
        return R.ok(userService.getStoreBalance(storeId));
    }

    @PostMapping("/updateAvatar")
    public R<Void> updateAvatar(@RequestParam String avatarUrl) {
        userService.updateAvatar(avatarUrl);
        return R.ok();
    }

    @PostMapping("/updateNickname")
    public R<Void> updateNickname(@RequestParam String nickname) {
        userService.updateNickname(nickname);
        return R.ok();
    }

    @PostMapping("/update-mobile")
    public R<Void> updateMobile(@RequestBody MobileReq req) {
        userService.updateMobile(req.getMobile());
        return R.ok();
    }

    @PostMapping("/preRechargeBalance")
    public R<PayResultDTO> preRechargeBalance(@RequestBody RechargeVO vo) {
        return R.ok(userService.preRechargeBalance(vo));
    }

    @PostMapping("/rechargeBalance")
    public R<Void> rechargeBalance(@RequestBody RechargeVO vo) {
        userService.rechargeBalance(vo);
        return R.ok();
    }

    @lombok.Data
    public static class MobileReq {
        private String mobile;
    }
}
