package com.qipaishi.controller;

import com.qipaishi.common.R;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.service.ProductService;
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
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/category/list")
    public R<List<Map<String, Object>>> categoryList(@RequestParam Long shopId) {
        return R.ok(productService.categoryList(shopId));
    }

    @PostMapping("/category/create")
    public R<Void> categoryCreate(@RequestBody CategoryReq req) {
        productService.categoryCreate(req.getShopId(), req.getName(), req.getStatus());
        return R.ok();
    }

    @PostMapping("/category/delete/{id}")
    public R<Void> categoryDelete(@PathVariable Long id) {
        productService.categoryDelete(id);
        return R.ok();
    }

    @PostMapping("/category/update")
    public R<Void> categoryUpdate(@RequestBody CategoryReq req) {
        productService.categoryUpdate(req.getId(), req.getShopId(), req.getName(), req.getStatus());
        return R.ok();
    }

    @GetMapping("/store-product/products")
    public R<List<Map<String, Object>>> products(@RequestParam Long shopId) {
        return R.ok(productService.products(shopId));
    }

    @PostMapping("/store-product/create")
    public R<Void> productCreate(@RequestBody Map<String, Object> req) {
        productService.productCreate(req);
        return R.ok();
    }

    @GetMapping("/store-product/info/{productId}")
    public R<Map<String, Object>> productInfo(@PathVariable Long productId) {
        return R.ok(productService.productInfo(productId));
    }

    @PostMapping("/store-product/page")
    public R<PageDTO<Map<String, Object>>> productPage(@RequestBody ProductPageReq req) {
        return R.ok(productService.productPage(req.getStoreId(), req.getCateId(), req.getPageNo(), req.getPageSize()));
    }

    @PostMapping("/store-product/delete/{id}")
    public R<Void> productDelete(@PathVariable Long id) {
        productService.productDelete(id);
        return R.ok();
    }

    @PostMapping("/store-product/sale")
    public R<Void> productSale(@RequestBody SaleReq req) {
        productService.productSale(req.getId(), req.getStatus());
        return R.ok();
    }

    @PostMapping("/order/create")
    public R<Map<String, Object>> orderCreate(@RequestBody OrderCreateReq req) {
        return R.ok(productService.orderCreate(req.getProductInfo(), req.getRoomId(), req.getMark()));
    }

    @PostMapping("/order/cancel")
    public R<Void> orderCancel(@RequestBody OrderIdReq req) {
        productService.orderCancel(req.getOrderId() != null ? req.getOrderId()
                : parseOrderId(req.getOrderNo()));
        return R.ok();
    }

    @PostMapping("/order/cancelByAdmin")
    public R<Void> orderCancelByAdmin(@RequestBody OrderIdReq req) {
        productService.orderCancelByAdmin(req.getOrderId() != null ? req.getOrderId()
                : parseOrderId(req.getOrderNo()));
        return R.ok();
    }

    @GetMapping("/order/getstore")
    public R<List<Map<String, Object>>> getstore() {
        return R.ok(productService.getstore());
    }

    @PostMapping("/order/page")
    public R<PageDTO<Map<String, Object>>> orderPage(@RequestBody OrderPageReq req) {
        return R.ok(productService.orderPage(req.getStoreId(), req.getStatus(), req.getPageNo(), req.getPageSize()));
    }

    @PostMapping("/order/manage/page")
    public R<PageDTO<Map<String, Object>>> managePage(@RequestBody OrderPageReq req) {
        return R.ok(productService.managePage(req.getStatus(), req.getPageNo(), req.getPageSize()));
    }

    @PostMapping("/order/pay/{orderId}")
    public R<Map<String, Object>> orderPay(@PathVariable Long orderId) {
        return R.ok(productService.orderPay(orderId));
    }

    @PostMapping("/order/finish/{orderId}")
    public R<Void> orderFinish(@PathVariable Long orderId) {
        productService.orderFinish(orderId);
        return R.ok();
    }

    @GetMapping("/order/phone/{orderId}")
    public R<String> orderPhone(@PathVariable Long orderId) {
        return R.ok(productService.orderPhone(orderId));
    }

    @PostMapping("/order/info/{orderId}")
    public R<Map<String, Object>> orderInfo(@PathVariable Long orderId) {
        return R.ok(productService.orderInfo(orderId));
    }

    private Long parseOrderId(String orderNo) {
        if (orderNo == null) {
            return null;
        }
        try {
            return Long.parseLong(orderNo);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Data
    public static class CategoryReq {
        private Long id;
        private Long shopId;
        private String name;
        private Integer status;
    }

    @Data
    public static class ProductPageReq {
        private Long storeId;
        private Long cateId;
        private Integer pageNo = 1;
        private Integer pageSize = 10;
    }

    @Data
    public static class SaleReq {
        private Long id;
        private Integer status;
    }

    @Data
    public static class OrderCreateReq {
        private List<Map<String, Object>> productInfo;
        private Long roomId;
        private String mark;
    }

    @Data
    public static class OrderIdReq {
        private Long orderId;
        private String orderNo;
    }

    @Data
    public static class OrderPageReq {
        private Long storeId;
        private Integer status;
        private Integer pageNo = 1;
        private Integer pageSize = 10;
    }
}
