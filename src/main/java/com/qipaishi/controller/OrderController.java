package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.CouponDTO;
import com.qipaishi.dto.DiscountRuleDTO;
import com.qipaishi.dto.GroupPayDTO;
import com.qipaishi.dto.OrderDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.PayResultDTO;
import com.qipaishi.service.OrderService;
import com.qipaishi.vo.ControlKTVO;
import com.qipaishi.vo.OrderPageVO;
import com.qipaishi.vo.PreGroupNoVO;
import com.qipaishi.vo.PreOrderVO;
import com.qipaishi.vo.RenewVO;
import com.qipaishi.vo.SaveOrderVO;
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
@RequestMapping("/member/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/getOrderInfo")
    public R<OrderDTO> getOrderInfo(@RequestParam(required = false) Long orderId,
                                    @RequestParam(required = false) String orderKey) {
        return R.ok(orderService.getOrderInfo(orderId, orderKey));
    }

    @PostMapping("/openRoomDoor")
    public R<Void> openRoomDoor(@RequestParam String orderKey) {
        orderService.openRoomDoor(orderKey);
        return R.ok();
    }

    @PostMapping("/openStoreDoor")
    public R<Void> openStoreDoor(@RequestParam String orderKey) {
        orderService.openStoreDoor(orderKey);
        return R.ok();
    }

    @PostMapping("/getLockPwd")
    public R<String> getLockPwd(@RequestParam String orderKey) {
        return R.ok(orderService.getLockPwd(orderKey));
    }

    @PostMapping("/preOrder")
    public R<PayResultDTO> preOrder(@RequestBody PreOrderVO vo) {
        return R.ok(orderService.preOrder(vo));
    }

    @PostMapping("/lockWxOrder")
    public R<PayResultDTO> lockWxOrder(@RequestBody PreOrderVO vo) {
        return R.ok(orderService.lockWxOrder(vo));
    }

    @PostMapping("/save")
    public R<String> save(@RequestBody SaveOrderVO vo) {
        return R.ok(orderService.save(vo), "预定成功");
    }

    @PostMapping("/renew")
    public R<Void> renew(@RequestBody RenewVO vo) {
        orderService.renew(vo);
        return R.ok();
    }

    @PostMapping("/startOrder/{orderId}")
    public R<Void> startOrder(@PathVariable Long orderId) {
        OrderDTO order = orderService.getOrderInfo(orderId, null);
        if (order != null) {
            orderService.openRoomDoor(order.getOrderKey());
        }
        return R.ok();
    }

    @PostMapping("/closeOrder/{orderId}")
    public R<Void> closeOrder(@PathVariable Long orderId) {
        orderService.closeOrder(orderId);
        return R.ok();
    }

    @PostMapping("/cancelOrder/{orderId}")
    public R<Void> cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
        return R.ok();
    }

    @PostMapping("/getOrderPage")
    public R<PageDTO<OrderDTO>> getOrderPage(@RequestBody OrderPageVO vo) {
        return R.ok(orderService.getOrderPage(vo));
    }

    @PostMapping("/getOrderByRoomId/{roomId}")
    public R<OrderDTO> getOrderByRoomId(@PathVariable Long roomId) {
        return R.ok(orderService.getOrderByRoomId(roomId));
    }

    @PostMapping("/preGroupNo")
    public R<GroupPayDTO> preGroupNo(@RequestBody PreGroupNoVO vo) {
        return R.ok(orderService.preGroupNo(vo));
    }

    @GetMapping("/getDiscountRules/{storeId}")
    public R<List<DiscountRuleDTO>> getDiscountRules(@PathVariable Long storeId) {
        return R.ok(orderService.getDiscountRules(storeId));
    }

    @PostMapping("/controlKT")
    public R<Void> controlKT(@RequestBody ControlKTVO vo) {
        orderService.controlKT(vo.getOrderKey(), vo.getCmd());
        return R.ok();
    }
}
