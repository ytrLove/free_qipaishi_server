package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.Constants;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.TenantContext;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.entity.Member;
import com.qipaishi.entity.Product;
import com.qipaishi.entity.ProductCategory;
import com.qipaishi.entity.ProductOrder;
import com.qipaishi.entity.Store;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.mapper.ProductCategoryMapper;
import com.qipaishi.mapper.ProductMapper;
import com.qipaishi.mapper.ProductOrderMapper;
import com.qipaishi.mapper.StoreMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductCategoryMapper productCategoryMapper;
    private final ProductMapper productMapper;
    private final ProductOrderMapper productOrderMapper;
    private final StoreMapper storeMapper;
    private final MemberMapper memberMapper;
    private final AdminPermissionService permissionService;

    public List<Map<String, Object>> categoryList(Long shopId) {
        return productCategoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getShopId, shopId).orderByAsc(ProductCategory::getSortId))
                .stream().map(c -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("id", c.getId());
                    m.put("name", c.getName());
                    m.put("status", c.getStatus());
                    return m;
                }).collect(Collectors.toList());
    }

    public void categoryCreate(Long shopId, String name, Integer status) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(shopId);
        ProductCategory category = new ProductCategory();
        category.setTenantId(TenantContext.get());
        category.setShopId(shopId);
        category.setName(name);
        category.setStatus(status == null ? 1 : status);
        productCategoryMapper.insert(category);
    }

    public void categoryUpdate(Long id, Long shopId, String name, Integer status) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(shopId);
        ProductCategory category = productCategoryMapper.selectById(id);
        if (category == null) {
            throw new BizException("分类不存在");
        }
        category.setName(name);
        category.setStatus(status == null ? category.getStatus() : status);
        productCategoryMapper.updateById(category);
    }

    public void categoryDelete(Long id) {
        permissionService.requireAdmin();
        ProductCategory category = productCategoryMapper.selectById(id);
        if (category != null) {
            permissionService.checkStoreAccess(category.getShopId());
            productCategoryMapper.deleteById(id);
        }
    }

    public List<Map<String, Object>> products(Long shopId) {
        List<ProductCategory> categories = productCategoryMapper.selectList(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getShopId, shopId).eq(ProductCategory::getStatus, 1)
                .orderByAsc(ProductCategory::getSortId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (ProductCategory category : categories) {
            List<Map<String, Object>> goods = productMapper.selectList(new LambdaQueryWrapper<Product>()
                            .eq(Product::getShopId, shopId)
                            .eq(Product::getCateId, category.getId())
                            .eq(Product::getIsShow, true)
                            .orderByAsc(Product::getSortId))
                    .stream().map(this::toGoodsMap).collect(Collectors.toList());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", category.getId());
            m.put("name", category.getName());
            m.put("goodsList", goods);
            result.add(m);
        }
        return result;
    }

    public PageDTO<Map<String, Object>> productPage(Long storeId, Long cateId, Integer pageNo, Integer pageSize) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>().eq(Product::getShopId, storeId);
        if (cateId != null) {
            wrapper.eq(Product::getCateId, cateId);
        }
        wrapper.orderByDesc(Product::getId);
        Page<Product> page = productMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(this::toGoodsMap).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    @Transactional
    public void productCreate(Map<String, Object> req) {
        permissionService.requireAdmin();
        Long shopId = toLong(req.get("shopId"));
        if (shopId == null) {
            throw new BizException("请选择门店");
        }
        permissionService.checkStoreAccess(shopId);
        Product product;
        Object idObj = req.get("id");
        if (idObj != null && !String.valueOf(idObj).isBlank()) {
            product = productMapper.selectById(toLong(idObj));
            if (product == null) {
                throw new BizException("商品不存在");
            }
        } else {
            product = new Product();
            product.setTenantId(TenantContext.get());
        }
        product.setShopId(shopId);
        product.setShopName(String.valueOf(req.get("shopName") == null ? "" : req.get("shopName")));
        product.setStoreName(String.valueOf(req.get("store_name") == null ? "" : req.get("store_name")));
        product.setStoreInfo(String.valueOf(req.get("store_info") == null ? "" : req.get("store_info")));
        product.setImage(String.valueOf(req.get("image") == null ? "" : req.get("image")));
        Object slider = req.get("slider_image");
        if (slider instanceof List<?> list) {
            product.setSliderImage(list.stream().map(String::valueOf).collect(Collectors.joining(",")));
        } else if (slider != null) {
            product.setSliderImage(String.valueOf(slider));
        }
        product.setCateId(toLong(req.get("cate_id")));
        product.setPrice(MoneyUtil.yuanToFen(toBigDecimal(req.get("price"))));
        product.setUnitName(String.valueOf(req.get("unit_name") == null ? "份" : req.get("unit_name")));
        product.setItems(jsonOrNull(req.get("items")));
        product.setAttrs(jsonOrNull(req.get("attrs")));
        product.setSpecType(String.valueOf(req.get("spec_type") == null ? "1" : req.get("spec_type")));
        if (idObj == null || String.valueOf(idObj).isBlank()) {
            product.setIsShow(true);
            productMapper.insert(product);
        } else {
            productMapper.updateById(product);
        }
    }

    public Map<String, Object> productInfo(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BizException("商品不存在");
        }
        Map<String, Object> info = new LinkedHashMap<>();
        info.put("id", product.getId());
        info.put("shopId", product.getShopId());
        info.put("image", product.getImage());
        info.put("slider_image", StringUtils.hasText(product.getSliderImage())
                ? List.of(product.getSliderImage().split(",")) : List.of());
        info.put("store_name", product.getStoreName());
        info.put("store_info", product.getStoreInfo());
        info.put("cate_id", product.getCateId());
        info.put("price", MoneyUtil.fenToYuan(product.getPrice()));
        info.put("unit_name", product.getUnitName());
        info.put("items", com.qipaishi.common.JsonUtil.parseArray(product.getItems()));
        List<Map<String, Object>> attrs = com.qipaishi.common.JsonUtil.parseArray(product.getAttrs());
        List<Map<String, Object>> newAttrs = new ArrayList<>();
        for (Map<String, Object> attr : attrs) {
            Map<String, Object> a = new LinkedHashMap<>();
            String value1 = String.valueOf(attr.getOrDefault("value1", ""));
            String value2 = String.valueOf(attr.getOrDefault("value2", ""));
            a.put("sku", (value1 + "," + value2).replaceAll("^,+|,+$", ""));
            a.put("pic", attr.get("pic"));
            a.put("price", attr.get("price"));
            a.put("stock", attr.get("stock"));
            newAttrs.add(a);
        }
        info.put("attrs", newAttrs);
        Map<String, Object> result = new HashMap<>();
        result.put("productInfo", info);
        return result;
    }

    public void productSale(Long id, Integer status) {
        permissionService.requireAdmin();
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new BizException("商品不存在");
        }
        permissionService.checkStoreAccess(product.getShopId());
        product.setIsShow(status != null && status == 1);
        productMapper.updateById(product);
    }

    public void productDelete(Long id) {
        permissionService.requireAdmin();
        Product product = productMapper.selectById(id);
        if (product != null) {
            permissionService.checkStoreAccess(product.getShopId());
            productMapper.deleteById(id);
        }
    }

    @Transactional
    public Map<String, Object> orderCreate(List<Map<String, Object>> productInfo, Long roomId, String mark) {
        if (productInfo == null || productInfo.isEmpty()) {
            throw new BizException("购物车为空");
        }
        long totalFen = 0;
        Long storeId = null;
        List<Map<String, Object>> snapshot = new ArrayList<>();
        for (Map<String, Object> item : productInfo) {
            Long productId = toLong(item.get("id"));
            Product product = productMapper.selectById(productId);
            if (product == null) {
                throw new BizException("商品不存在");
            }
            storeId = product.getShopId();
            int number = item.get("number") == null ? 1 : Integer.parseInt(String.valueOf(item.get("number")));
            totalFen += product.getPrice() * number;
            Map<String, Object> snap = new LinkedHashMap<>();
            snap.put("id", productId);
            snap.put("name", product.getStoreName());
            snap.put("image", product.getImage());
            snap.put("price", MoneyUtil.fenToYuan(product.getPrice()));
            snap.put("number", number);
            snap.put("valueStr", item.getOrDefault("valueStr", ""));
            snapshot.add(snap);
        }
        if (storeId == null) {
            throw new BizException("商品信息错误");
        }
        ProductOrder order = new ProductOrder();
        order.setTenantId(TenantContext.get());
        order.setOrderNo("SP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + (1000 + ThreadLocalRandom.current().nextInt(9000)));
        order.setUserId(UserContext.userId());
        order.setStoreId(storeId);
        order.setRoomId(roomId);
        order.setMark(mark);
        order.setProductInfo(com.qipaishi.common.JsonUtil.toJson(snapshot));
        order.setPayType(1);
        order.setPayPrice(totalFen);
        order.setStatus(0);
        Member member = memberMapper.selectById(UserContext.userId());
        order.setMobile(member == null ? null : member.getMobile());
        productOrderMapper.insert(order);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("orderNo", order.getOrderNo());
        result.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        result.put("nonceStr", UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        result.put("pkg", "prepay_id=mock_" + order.getOrderNo());
        result.put("signType", "MD5");
        result.put("paySign", "MOCK_PAY_SIGN");
        return result;
    }

    public PageDTO<Map<String, Object>> orderPage(Long storeId, Integer status, Integer pageNo, Integer pageSize) {
        Long userId = UserContext.userId();
        LambdaQueryWrapper<ProductOrder> wrapper = new LambdaQueryWrapper<ProductOrder>()
                .eq(ProductOrder::getUserId, userId);
        if (storeId != null) {
            wrapper.eq(ProductOrder::getStoreId, storeId);
        }
        if (status != null && status >= 0) {
            wrapper.eq(ProductOrder::getStatus, status);
        }
        wrapper.orderByDesc(ProductOrder::getId);
        Page<ProductOrder> page = productOrderMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(this::toOrderMap).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public PageDTO<Map<String, Object>> managePage(Integer status, Integer pageNo, Integer pageSize) {
        permissionService.requireAdmin();
        LambdaQueryWrapper<ProductOrder> wrapper = new LambdaQueryWrapper<>();
        List<Long> storeIds = permissionService.myStoreIds();
        if (storeIds != null) {
            wrapper.in(ProductOrder::getStoreId, storeIds);
        }
        if (status != null && status >= 0) {
            wrapper.eq(ProductOrder::getStatus, status);
        }
        wrapper.orderByDesc(ProductOrder::getId);
        Page<ProductOrder> page = productOrderMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(this::toOrderMap).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public List<Map<String, Object>> getstore() {
        permissionService.requireAdmin();
        LambdaQueryWrapper<Store> wrapper = new LambdaQueryWrapper<Store>().orderByAsc(Store::getId);
        List<Long> storeIds = permissionService.myStoreIds();
        if (storeIds != null) {
            wrapper.in(Store::getId, storeIds);
        }
        return storeMapper.selectList(wrapper).stream().map(s -> {
            Map<String, Object> m = new HashMap<>();
            m.put("storeId", s.getId());
            m.put("storeName", s.getStoreName());
            return m;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void orderCancel(Long orderId) {
        ProductOrder order = productOrderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(UserContext.userId())) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BizException("订单已支付，无法取消");
        }
        order.setStatus(3);
        productOrderMapper.updateById(order);
    }

    @Transactional
    public void orderCancelByAdmin(Long orderId) {
        permissionService.requireAdmin();
        ProductOrder order = productOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        permissionService.checkStoreAccess(order.getStoreId());
        order.setStatus(3);
        productOrderMapper.updateById(order);
    }

    public Map<String, Object> orderPay(Long orderId) {
        ProductOrder order = productOrderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(UserContext.userId())) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BizException("订单状态不可支付");
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        result.put("nonceStr", UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        result.put("pkg", "prepay_id=mock_" + order.getOrderNo());
        result.put("signType", "MD5");
        result.put("paySign", "MOCK_PAY_SIGN");
        return result;
    }

    @Transactional
    public void mockPaySuccess(String orderNo) {
        ProductOrder order = productOrderMapper.selectOne(new LambdaQueryWrapper<ProductOrder>()
                .eq(ProductOrder::getOrderNo, orderNo));
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() == 0) {
            order.setStatus(1);
            productOrderMapper.updateById(order);
        }
    }

    @Transactional
    public void orderFinish(Long orderId) {
        ProductOrder order = productOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BizException("订单状态不可完成");
        }
        order.setStatus(2);
        productOrderMapper.updateById(order);
    }

    public String orderPhone(Long orderId) {
        ProductOrder order = productOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        return order.getMobile();
    }

    public Map<String, Object> orderInfo(Long orderId) {
        ProductOrder order = productOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        return toOrderMap(order);
    }

    private Map<String, Object> toOrderMap(ProductOrder order) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orderId", order.getId());
        m.put("orderNo", order.getOrderNo());
        m.put("status", order.getStatus());
        m.put("payPrice", MoneyUtil.fenToYuan(order.getPayPrice()));
        m.put("storeId", order.getStoreId());
        m.put("roomId", order.getRoomId());
        m.put("mark", order.getMark());
        m.put("mobile", order.getMobile());
        m.put("createTime", com.qipaishi.common.DateUtil.display(order.getCreateTime()));
        m.put("productInfoVoList", com.qipaishi.common.JsonUtil.parseArray(order.getProductInfo()));
        Store store = storeMapper.selectById(order.getStoreId());
        m.put("storeName", store == null ? null : store.getStoreName());
        return m;
    }

    private Map<String, Object> toGoodsMap(Product product) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", product.getId());
        m.put("shopId", product.getShopId());
        m.put("store_name", product.getStoreName());
        m.put("store_info", product.getStoreInfo());
        m.put("image", product.getImage());
        m.put("cate_id", product.getCateId());
        m.put("cateId", product.getCateId());
        m.put("price", MoneyUtil.fenToYuan(product.getPrice()));
        m.put("unit_name", product.getUnitName());
        m.put("stock", product.getStock());
        m.put("isShow", product.getIsShow());
        m.put("name", product.getStoreName());
        return m;
    }

    private Long toLong(Object obj) {
        if (obj == null) {
            return null;
        }
        if (obj instanceof Number n) {
            return n.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(obj).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private BigDecimal toBigDecimal(Object obj) {
        if (obj == null) {
            return BigDecimal.ZERO;
        }
        if (obj instanceof BigDecimal b) {
            return b;
        }
        try {
            return new BigDecimal(String.valueOf(obj));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private String jsonOrNull(Object obj) {
        return obj == null ? null : com.qipaishi.common.JsonUtil.toJson(obj);
    }
}
