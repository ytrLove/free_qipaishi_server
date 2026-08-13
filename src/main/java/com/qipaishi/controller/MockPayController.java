package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.service.OrderService;
import com.qipaishi.service.ProductService;
import com.qipaishi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mock")
@RequiredArgsConstructor
public class MockPayController {

    private final OrderService orderService;
    private final UserService userService;
    private final ProductService productService;

    @PostMapping("/pay/{orderNo}")
    public R<Void> mockPay(@PathVariable String orderNo) {
        if (orderNo.startsWith("CZ")) {
            userService.mockRechargePaySuccess(orderNo);
        } else if (orderNo.startsWith("SP")) {
            productService.mockPaySuccess(orderNo);
        } else {
            orderService.mockPaySuccess(orderNo);
        }
        return R.ok();
    }
}
