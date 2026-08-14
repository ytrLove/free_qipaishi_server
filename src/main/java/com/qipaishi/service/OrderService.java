package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.Constants;
import com.qipaishi.common.DateUtil;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.CouponDTO;
import com.qipaishi.dto.DiscountRuleDTO;
import com.qipaishi.dto.GroupPayDTO;
import com.qipaishi.dto.OrderDTO;
import com.qipaishi.dto.OrderTimeItem;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.PayResultDTO;
import com.qipaishi.entity.Balance;
import com.qipaishi.entity.Coupon;
import com.qipaishi.entity.DiscountRule;
import com.qipaishi.entity.GroupPay;
import com.qipaishi.entity.MoneyBill;
import com.qipaishi.entity.Pkg;
import com.qipaishi.entity.Room;
import com.qipaishi.entity.RoomOrder;
import com.qipaishi.entity.Store;
import com.qipaishi.entity.UserCard;
import com.qipaishi.entity.UserCoupon;
import com.qipaishi.mapper.BalanceMapper;
import com.qipaishi.mapper.CouponMapper;
import com.qipaishi.mapper.DiscountRuleMapper;
import com.qipaishi.mapper.GroupPayMapper;
import com.qipaishi.mapper.MoneyBillMapper;
import com.qipaishi.mapper.PkgMapper;
import com.qipaishi.mapper.RoomMapper;
import com.qipaishi.mapper.RoomOrderMapper;
import com.qipaishi.mapper.StoreMapper;
import com.qipaishi.mapper.UserCardMapper;
import com.qipaishi.mapper.UserCouponMapper;
import com.qipaishi.service.hardware.HardwareService;
import com.qipaishi.vo.OrderPageVO;
import com.qipaishi.vo.PreGroupNoVO;
import com.qipaishi.vo.PreOrderVO;
import com.qipaishi.vo.RenewVO;
import com.qipaishi.vo.SaveOrderVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final RoomOrderMapper roomOrderMapper;
    private final RoomMapper roomMapper;
    private final StoreMapper storeMapper;
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final PkgMapper pkgMapper;
    private final UserCardMapper userCardMapper;
    private final BalanceMapper balanceMapper;
    private final MoneyBillMapper moneyBillMapper;
    private final GroupPayMapper groupPayMapper;
    private final DiscountRuleMapper discountRuleMapper;
    private final HardwareService hardwareService;

    @org.springframework.beans.factory.annotation.Value("${qipaishi.wechat.mock:true}")
    private boolean wechatMock;

    @Transactional
    public PayResultDTO preOrder(PreOrderVO vo) {
        Long userId = UserContext.userId();
        Room room = roomMapper.selectById(vo.getRoomId());
        if (room == null) {
            throw new BizException("房间不存在");
        }
        if (room.getStatus() == Constants.RoomStatus.DISABLED) {
            throw new BizException("房间已禁用");
        }
        LocalDateTime start = DateUtil.parse(vo.getStartTime());
        LocalDateTime end = DateUtil.parse(vo.getEndTime());
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BizException("请选择正确的开始结束时间");
        }
        checkConflict(room.getId(), start, end, vo.getOrderId());

        Long rent = calcRent(room, start, end, vo.getNightLong());
        Long deposit = room.getDeposit() == null ? 0L : room.getDeposit();
        if (vo.getOrderId() != null) {
            deposit = 0L;
        }
        Coupon coupon = null;
        if (vo.getCouponId() != null) {
            coupon = checkUserCoupon(userId, vo.getCouponId(), room, start, end);
            if (coupon != null) {
                rent = applyCoupon(rent, coupon, room, start);
            }
        }
        if (vo.getPayType() != null && vo.getPayType() == Constants.PayType.PKG) {
            Pkg pkg = vo.getPkgId() == null ? null : pkgMapper.selectById(vo.getPkgId());
            if (pkg == null) {
                throw new BizException("套餐不存在");
            }
            rent = pkg.getPrice();
            end = start.plusHours(pkg.getHours());
        } else if (vo.getPayType() != null && vo.getPayType() == Constants.PayType.GROUP) {
            rent = 0L;
        } else if (vo.getPayType() != null && vo.getPayType() == Constants.PayType.CARD) {
            rent = 0L;
        }

        RoomOrder order = new RoomOrder();
        order.setTenantId(UserContext.get().getTenantId());
        order.setOrderNo(genOrderNo());
        order.setOrderKey(UUID.randomUUID().toString().replace("-", ""));
        order.setUserId(userId);
        order.setStoreId(room.getStoreId());
        order.setRoomId(room.getId());
        order.setStatus(Constants.OrderStatus.WAIT_PAY);
        order.setStartTime(start);
        order.setEndTime(end);
        order.setPayType(vo.getPayType() == null ? Constants.PayType.WX : vo.getPayType());
        order.setPayPrice(rent + deposit);
        order.setRealPayPrice(rent + deposit);
        order.setDeposit(deposit);
        order.setCouponId(vo.getCouponId());
        order.setPkgId(vo.getPkgId());
        order.setUserCardId(vo.getUserCardId());
        order.setGroupPayNo(vo.getGroupPayNo());
        order.setNightLong(Boolean.TRUE.equals(vo.getNightLong()));
        order.setPaid(false);
        roomOrderMapper.insert(order);

        PayResultDTO result = new PayResultDTO();
        result.setOrderNo(order.getOrderNo());
        result.setPayPrice(MoneyUtil.fenToYuan(order.getPayPrice()));
        fillMockPayParams(result, order.getOrderNo());
        return result;
    }

    @Transactional
    public PayResultDTO lockWxOrder(PreOrderVO vo) {
        Long userId = UserContext.userId();
        LambdaQueryWrapper<RoomOrder> wrapper = new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getUserId, userId)
                .eq(RoomOrder::getStatus, Constants.OrderStatus.WAIT_PAY)
                .orderByDesc(RoomOrder::getId)
                .last("limit 1");
        if (vo.getRoomId() != null) {
            wrapper.eq(RoomOrder::getRoomId, vo.getRoomId());
        }
        RoomOrder order = roomOrderMapper.selectOne(wrapper);
        if (order == null) {
            throw new BizException("请先提交订单");
        }
        if (wechatMock) {
            mockAutoPay(vo, order);
        }
        PayResultDTO result = new PayResultDTO();
        result.setOrderNo(order.getOrderNo());
        result.setPayPrice(MoneyUtil.fenToYuan(order.getPayPrice()));
        fillMockPayParams(result, order.getOrderNo());
        return result;
    }

    private void mockAutoPay(PreOrderVO vo, RoomOrder preOrder) {
        if (vo.getOrderId() != null) {
            RoomOrder parent = roomOrderMapper.selectById(vo.getOrderId());
            if (parent != null && parent.getUserId().equals(preOrder.getUserId())) {
                parent.setEndTime(preOrder.getEndTime());
                roomOrderMapper.updateById(parent);
            }
            if (preOrder.getCouponId() != null) {
                consumeCoupon(preOrder.getUserId(), preOrder.getCouponId());
            }
            preOrder.setStatus(Constants.OrderStatus.FINISHED);
            preOrder.setPaid(true);
            roomOrderMapper.updateById(preOrder);
            return;
        }
        if (preOrder.getPayType() != null
                && (preOrder.getPayType() == Constants.PayType.WX || preOrder.getPayType() == Constants.PayType.PKG)) {
            activate(preOrder);
        } else {
            preOrder.setPaid(true);
            roomOrderMapper.updateById(preOrder);
        }
    }

    @Transactional
    public String save(SaveOrderVO vo) {
        Long userId = UserContext.userId();
        if (!StringUtils.hasText(vo.getOrderNo())) {
            throw new BizException("订单号不能为空");
        }
        RoomOrder order = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getOrderNo, vo.getOrderNo())
                .eq(RoomOrder::getUserId, userId));
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != Constants.OrderStatus.WAIT_PAY) {
            return order.getOrderNo();
        }
        int payType = vo.getPayType() == null ? order.getPayType() : vo.getPayType();
        handlePayment(order, payType, vo.getGroupPayNo());
        activate(order);
        return order.getOrderNo();
    }

    @Transactional
    public void renew(RenewVO vo) {
        Long userId = UserContext.userId();
        RoomOrder order = roomOrderMapper.selectById(vo.getOrderId());
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() == Constants.OrderStatus.FINISHED || order.getStatus() == Constants.OrderStatus.CANCELED) {
            throw new BizException("订单已结束，无法续费");
        }
        LocalDateTime newEnd = DateUtil.parse(vo.getEndTime());
        if (newEnd == null || !newEnd.isAfter(order.getEndTime())) {
            throw new BizException("续费时间错误");
        }
        RoomOrder preOrder = null;
        if (StringUtils.hasText(vo.getOrderNo())) {
            preOrder = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                    .eq(RoomOrder::getOrderNo, vo.getOrderNo())
                    .eq(RoomOrder::getUserId, userId));
        }
        if (preOrder == null) {
            preOrder = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                    .eq(RoomOrder::getUserId, userId)
                    .eq(RoomOrder::getRoomId, order.getRoomId())
                    .eq(RoomOrder::getStatus, Constants.OrderStatus.WAIT_PAY)
                    .orderByDesc(RoomOrder::getId)
                    .last("limit 1"));
        }
        if (preOrder == null) {
            throw new BizException("请先提交续费订单");
        }
        int payType = vo.getPayType() == null ? Constants.PayType.WX : vo.getPayType();
        checkConflict(order.getRoomId(), order.getEndTime(), newEnd, order.getId());
        handlePayment(preOrder, payType, vo.getGroupPayNo());
        if (preOrder.getCouponId() != null) {
            consumeCoupon(userId, preOrder.getCouponId());
        }
        order.setEndTime(newEnd);
        preOrder.setStatus(Constants.OrderStatus.FINISHED);
        preOrder.setPaid(true);
        roomOrderMapper.updateById(order);
        roomOrderMapper.updateById(preOrder);
    }

    public OrderDTO getOrderInfo(Long orderId, String orderKey) {
        RoomOrder order = null;
        if (orderId != null) {
            order = roomOrderMapper.selectById(orderId);
        } else if (StringUtils.hasText(orderKey)) {
            order = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                    .eq(RoomOrder::getOrderKey, orderKey));
        } else {
            Long userId = UserContext.userId();
            order = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                    .eq(RoomOrder::getUserId, userId)
                    .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                    .orderByAsc(RoomOrder::getStartTime)
                    .last("limit 1"));
        }
        if (order == null) {
            return null;
        }
        return toOrderDTO(order);
    }

    public PageDTO<OrderDTO> getOrderPage(OrderPageVO vo) {
        Long userId = UserContext.userId();
        LambdaQueryWrapper<RoomOrder> wrapper = new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getUserId, userId)
                .ne(RoomOrder::getStatus, Constants.OrderStatus.WAIT_PAY)
                .ne(RoomOrder::getStatus, Constants.OrderStatus.REFUNDED);
        if (vo.getStatus() != null && vo.getStatus() >= 0) {
            wrapper.eq(RoomOrder::getStatus, vo.getStatus());
        }
        if ("createTime".equals(vo.getOrderColumn())) {
            wrapper.orderByDesc(RoomOrder::getCreateTime);
        } else if ("startTime".equals(vo.getOrderColumn())) {
            wrapper.orderByDesc(RoomOrder::getStartTime);
        } else {
            wrapper.orderByDesc(RoomOrder::getId);
        }
        Page<RoomOrder> page = roomOrderMapper.selectPage(new Page<>(vo.getPageNo(), vo.getPageSize()), wrapper);
        List<OrderDTO> list = page.getRecords().stream().map(this::toOrderDTO).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public OrderDTO getOrderByRoomId(Long roomId) {
        RoomOrder order = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getRoomId, roomId)
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                .orderByAsc(RoomOrder::getStartTime)
                .last("limit 1"));
        return order == null ? null : toOrderDTO(order);
    }

    @Transactional
    public void closeOrder(Long orderId) {
        Long userId = UserContext.userId();
        RoomOrder order = roomOrderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() != Constants.OrderStatus.USING && order.getStatus() != Constants.OrderStatus.PAID_NOT_START) {
            throw new BizException("订单当前状态不可结束");
        }
        if (order.getDeposit() != null && order.getDeposit() > 0) {
            refund(order, order.getDeposit(), "押金退还");
        }
        order.setStatus(Constants.OrderStatus.FINISHED);
        roomOrderMapper.updateById(order);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        Long userId = UserContext.userId();
        RoomOrder order = roomOrderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() == Constants.OrderStatus.USING) {
            throw new BizException("订单已开始，无法取消");
        }
        if (order.getStatus() == Constants.OrderStatus.FINISHED || order.getStatus() == Constants.OrderStatus.CANCELED) {
            throw new BizException("订单已结束");
        }
        if (Boolean.TRUE.equals(order.getPaid()) && order.getRealPayPrice() != null && order.getRealPayPrice() > 0) {
            refund(order, order.getRealPayPrice(), "订单取消退款");
        }
        if (order.getCouponId() != null) {
            returnCoupon(userId, order.getCouponId());
        }
        order.setStatus(Constants.OrderStatus.CANCELED);
        roomOrderMapper.updateById(order);
    }

    @Transactional
    public void openRoomDoor(String orderKey) {
        RoomOrder order = checkOrderKey(orderKey);
        LocalDateTime now = LocalDateTime.now();
        if (order.getStatus() == Constants.OrderStatus.PAID_NOT_START && order.getStartTime().isAfter(now)) {
            long minutes = java.time.Duration.between(order.getStartTime(), order.getEndTime()).toMinutes();
            order.setStartTime(now);
            order.setEndTime(now.plusMinutes(minutes));
        }
        order.setStatus(Constants.OrderStatus.USING);
        roomOrderMapper.updateById(order);
        hardwareService.openRoomDoor(order.getRoomId());
    }

    @Transactional
    public void openStoreDoor(String orderKey) {
        RoomOrder order = checkOrderKey(orderKey);
        hardwareService.openStoreDoor(order.getStoreId());
    }

    public String getLockPwd(String orderKey) {
        RoomOrder order = checkOrderKey(orderKey);
        return hardwareService.getLockPwd(order.getRoomId());
    }

    public void controlKT(String orderKey, Integer cmd) {
        RoomOrder order = checkOrderKey(orderKey);
        hardwareService.controlKT(order.getRoomId(), cmd);
    }

    public GroupPayDTO preGroupNo(PreGroupNoVO vo) {
        GroupPay groupPay = groupPayMapper.selectOne(new LambdaQueryWrapper<GroupPay>()
                .eq(GroupPay::getStoreId, vo.getStoreId())
                .eq(GroupPay::getTicketNo, vo.getCode()));
        if (groupPay == null) {
            throw new BizException("团购券不存在");
        }
        if (groupPay.getStatus() != 0) {
            throw new BizException("团购券已使用");
        }
        GroupPayDTO dto = new GroupPayDTO();
        dto.setTicketNo(groupPay.getTicketNo());
        dto.setStoreId(groupPay.getStoreId());
        dto.setHours(groupPay.getHours());
        dto.setStatus(groupPay.getStatus());
        dto.setExpireTime(groupPay.getExpireTime());
        return dto;
    }

    public List<DiscountRuleDTO> getDiscountRules(Long storeId) {
        return discountRuleMapper.selectList(new LambdaQueryWrapper<DiscountRule>()
                        .eq(DiscountRule::getStoreId, storeId)
                        .eq(DiscountRule::getStatus, 1))
                .stream().map(r -> {
                    DiscountRuleDTO dto = new DiscountRuleDTO();
                    dto.setDiscountId(r.getId());
                    dto.setPayMoney(MoneyUtil.fenToYuan(r.getPayMoney()));
                    dto.setGiftMoney(MoneyUtil.fenToYuan(r.getGiftMoney()));
                    dto.setExpriceTime(r.getExpriceTime());
                    dto.setStatus(r.getStatus());
                    return dto;
                }).collect(Collectors.toList());
    }

    public List<CouponDTO> getCouponList(Long storeId, Integer status, Long roomId) {
        Long userId = UserContext.userId();
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId);
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        if (storeId != null) {
            wrapper.eq(UserCoupon::getStoreId, storeId);
        }
        List<UserCoupon> userCoupons = userCouponMapper.selectList(wrapper);
        Room room = roomId == null ? null : roomMapper.selectById(roomId);
        return userCoupons.stream().map(uc -> {
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null) {
                return null;
            }
            if (room != null && coupon.getRoomType() != null && !coupon.getRoomType().equals(room.getRoomType())) {
                return null;
            }
            CouponDTO dto = new CouponDTO();
            dto.setCouponId(coupon.getId());
            dto.setCouponName(coupon.getCouponName());
            dto.setType(coupon.getType());
            dto.setPrice(MoneyUtil.fenToYuan(coupon.getPrice()));
            dto.setMinUsePrice(MoneyUtil.fenToYuan(coupon.getMinUsePrice()));
            dto.setExpriceTime(coupon.getExpriceTime());
            dto.setRoomType(coupon.getRoomType());
            dto.setStatus(uc.getStatus());
            dto.setStoreId(coupon.getStoreId());
            return dto;
        }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
    }

    @Transactional
    public void mockPaySuccess(String orderNo) {
        RoomOrder order = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getOrderNo, orderNo));
        if (order != null) {
            if (order.getStatus() == Constants.OrderStatus.WAIT_PAY && !Boolean.TRUE.equals(order.getPaid())) {
                order.setPaid(true);
                if (order.getPayType() == Constants.PayType.WX || order.getPayType() == Constants.PayType.PKG
                        || order.getPayType() == Constants.PayType.CARD) {
                    activate(order);
                } else {
                    roomOrderMapper.updateById(order);
                }
            }
            return;
        }
        throw new BizException("订单不存在");
    }

    private void activate(RoomOrder order) {
        LocalDateTime now = LocalDateTime.now();
        order.setPaid(true);
        order.setStatus(order.getStartTime().isAfter(now)
                ? Constants.OrderStatus.PAID_NOT_START : Constants.OrderStatus.USING);
        if (order.getCouponId() != null) {
            consumeCoupon(order.getUserId(), order.getCouponId());
        }
        if (order.getUserCardId() != null) {
            UserCard userCard = userCardMapper.selectById(order.getUserCardId());
            if (userCard != null && userCard.getStatus() == 0) {
                userCard.setStatus(1);
                userCard.setUseTime(now);
                userCardMapper.updateById(userCard);
            }
        }
        roomOrderMapper.updateById(order);
    }

    private void handlePayment(RoomOrder order, int payType, String groupPayNo) {
        switch (payType) {
            case Constants.PayType.WX -> {
                if (!Boolean.TRUE.equals(order.getPaid())) {
                    throw new BizException("请先完成微信支付");
                }
            }
            case Constants.PayType.BALANCE -> {
                long need = order.getPayPrice() == null ? 0 : order.getPayPrice();
                if (Boolean.TRUE.equals(order.getPaid())) {
                    long deposit = order.getDeposit() == null ? 0 : order.getDeposit();
                    need = Math.max(0, need - deposit);
                }
                if (need > 0) {
                    deductBalance(order.getUserId(), order.getStoreId(), need, "房间消费");
                }
                order.setPaid(true);
                roomOrderMapper.updateById(order);
            }
            case Constants.PayType.GROUP -> {
                if (!StringUtils.hasText(groupPayNo) && !StringUtils.hasText(order.getGroupPayNo())) {
                    throw new BizException("团购券号不能为空");
                }
                String ticketNo = StringUtils.hasText(groupPayNo) ? groupPayNo : order.getGroupPayNo();
                GroupPay groupPay = groupPayMapper.selectOne(new LambdaQueryWrapper<GroupPay>()
                        .eq(GroupPay::getStoreId, order.getStoreId())
                        .eq(GroupPay::getTicketNo, ticketNo));
                if (groupPay == null || groupPay.getStatus() != 0) {
                    throw new BizException("团购券无效或已使用");
                }
                groupPay.setStatus(1);
                groupPay.setUseTime(LocalDateTime.now());
                groupPayMapper.updateById(groupPay);
                order.setGroupPayNo(ticketNo);
                order.setPaid(true);
                roomOrderMapper.updateById(order);
            }
            case Constants.PayType.PKG -> {
                if (!Boolean.TRUE.equals(order.getPaid())) {
                    throw new BizException("请先完成微信支付");
                }
            }
            case Constants.PayType.CARD -> {
                if (order.getUserCardId() == null) {
                    throw new BizException("请选择会员卡");
                }
                order.setPaid(true);
                roomOrderMapper.updateById(order);
            }
            default -> throw new BizException("不支持的支付方式");
        }
    }

    private Coupon checkUserCoupon(Long userId, Long couponId, Room room, LocalDateTime start, LocalDateTime end) {
        UserCoupon userCoupon = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, 0));
        if (userCoupon == null) {
            throw new BizException("优惠券不可用");
        }
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BizException("优惠券不存在");
        }
        if (coupon.getRoomType() != null && !coupon.getRoomType().equals(room.getRoomType())) {
            throw new BizException("优惠券不适用于该房间");
        }
        return coupon;
    }

    private Long applyCoupon(Long rent, Coupon coupon, Room room, LocalDateTime start) {
        if (coupon.getMinUsePrice() != null && rent < coupon.getMinUsePrice()) {
            throw new BizException("未满足优惠券使用门槛");
        }
        long discount = 0;
        if (coupon.getType() == 1) {
            long hours = coupon.getPrice() / 100;
            long hourlyPrice = getHourlyPrice(room, start);
            discount = hours * hourlyPrice;
        } else if (coupon.getType() == 2) {
            discount = coupon.getPrice();
        }
        return Math.max(0, rent - discount);
    }

    private void consumeCoupon(Long userId, Long couponId) {
        UserCoupon userCoupon = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, 0));
        if (userCoupon != null) {
            userCoupon.setStatus(1);
            userCoupon.setUseTime(LocalDateTime.now());
            userCouponMapper.updateById(userCoupon);
        }
    }

    private void returnCoupon(Long userId, Long couponId) {
        UserCoupon userCoupon = userCouponMapper.selectOne(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getStatus, 1));
        if (userCoupon != null) {
            userCoupon.setStatus(0);
            userCoupon.setUseTime(null);
            userCouponMapper.updateById(userCoupon);
        }
    }

    private Long calcRent(Room room, LocalDateTime start, LocalDateTime end, Boolean nightLong) {
        if (Boolean.TRUE.equals(nightLong)) {
            return room.getTongxiaoPrice() == null ? 0L : room.getTongxiaoPrice();
        }
        long minutes = java.time.Duration.between(start, end).toMinutes();
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, java.math.RoundingMode.HALF_UP);
        long hourlyPrice = getHourlyPrice(room, start);
        return hours.multiply(BigDecimal.valueOf(hourlyPrice)).setScale(0, java.math.RoundingMode.HALF_UP).longValue();
    }

    private long getHourlyPrice(Room room, LocalDateTime start) {
        int day = start.getDayOfWeek().getValue();
        if (day >= 1 && day <= 4 && Boolean.TRUE.equals(room.getEnableWorkPrice()) && room.getWorkPrice() != null) {
            return room.getWorkPrice();
        }
        return room.getPrice() == null ? 0L : room.getPrice();
    }

    private void checkConflict(Long roomId, LocalDateTime start, LocalDateTime end, Long excludeOrderId) {
        LambdaQueryWrapper<RoomOrder> wrapper = new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getRoomId, roomId)
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                .lt(RoomOrder::getStartTime, end)
                .gt(RoomOrder::getEndTime, start);
        if (excludeOrderId != null) {
            wrapper.ne(RoomOrder::getId, excludeOrderId);
        }
        Long count = roomOrderMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BizException("该时段房间已被预订，请更换时间");
        }
    }

    private RoomOrder checkOrderKey(String orderKey) {
        if (!StringUtils.hasText(orderKey)) {
            throw new BizException("订单参数错误");
        }
        RoomOrder order = roomOrderMapper.selectOne(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getOrderKey, orderKey));
        if (order == null) {
            throw new BizException("订单不存在");
        }
        if (order.getStatus() == Constants.OrderStatus.FINISHED || order.getStatus() == Constants.OrderStatus.CANCELED) {
            throw new BizException("订单已结束");
        }
        if (order.getStatus() == Constants.OrderStatus.WAIT_PAY) {
            throw new BizException("订单未支付");
        }
        return order;
    }

    private void deductBalance(Long userId, Long storeId, Long money, String remark) {
        if (money == null || money <= 0) {
            return;
        }
        Balance balance = balanceMapper.selectOne(new LambdaQueryWrapper<Balance>()
                .eq(Balance::getUserId, userId)
                .eq(Balance::getStoreId, storeId));
        if (balance == null) {
            throw new BizException("余额不足");
        }
        long gift = balance.getGiftBalance() == null ? 0 : balance.getGiftBalance();
        long main = balance.getBalance() == null ? 0 : balance.getBalance();
        if (gift + main < money) {
            throw new BizException("余额不足，请充值");
        }
        long fromGift = Math.min(gift, money);
        long fromMain = money - fromGift;
        balance.setGiftBalance(gift - fromGift);
        balance.setBalance(main - fromMain);
        balanceMapper.updateById(balance);
        insertBill(userId, storeId, Constants.BillType.CONSUME, money, remark);
    }

    private void refund(RoomOrder order, Long money, String remark) {
        if (order.getPayType() != null && order.getPayType() == Constants.PayType.BALANCE) {
            Balance balance = balanceMapper.selectOne(new LambdaQueryWrapper<Balance>()
                    .eq(Balance::getUserId, order.getUserId())
                    .eq(Balance::getStoreId, order.getStoreId()));
            if (balance != null) {
                balance.setBalance((balance.getBalance() == null ? 0 : balance.getBalance()) + money);
                balanceMapper.updateById(balance);
            }
        }
        insertBill(order.getUserId(), order.getStoreId(), Constants.BillType.REFUND, money, remark);
    }

    private void insertBill(Long userId, Long storeId, int type, Long money, String remark) {
        MoneyBill bill = new MoneyBill();
        bill.setTenantId(UserContext.get().getTenantId());
        bill.setUserId(userId);
        bill.setStoreId(storeId);
        bill.setType(type);
        bill.setMoney(money);
        bill.setRemark(remark);
        moneyBillMapper.insert(bill);
    }

    private OrderDTO toOrderDTO(RoomOrder order) {
        OrderDTO dto = new OrderDTO();
        dto.setOrderId(order.getId());
        dto.setOrderNo(order.getOrderNo());
        dto.setOrderKey(order.getOrderKey());
        dto.setUserId(order.getUserId());
        dto.setStoreId(order.getStoreId());
        dto.setRoomId(order.getRoomId());
        dto.setStatus(order.getStatus());
        dto.setStartTime(order.getStartTime());
        dto.setEndTime(order.getEndTime());
        dto.setPayType(order.getPayType());
        dto.setPayPrice(MoneyUtil.fenToYuan(order.getPayPrice()));
        dto.setRealPayPrice(MoneyUtil.fenToYuan(order.getRealPayPrice()));
        dto.setDeposit(MoneyUtil.fenToYuan(order.getDeposit()));
        dto.setNightLong(order.getNightLong());
        dto.setCreateTime(order.getCreateTime());
        dto.setGroupPayNo(order.getGroupPayNo());
        Store store = storeMapper.selectById(order.getStoreId());
        if (store != null) {
            dto.setStoreName(store.getStoreName());
            dto.setKefuPhone(store.getKefuPhone());
            dto.setWifiInfo(store.getWifiInfo());
            dto.setWifiPwd(store.getWifiPwd());
            dto.setLat(store.getLat());
            dto.setLon(store.getLon());
            dto.setAddress(store.getAddress());
        }
        Room room = roomMapper.selectById(order.getRoomId());
        if (room != null) {
            dto.setRoomName(room.getRoomName());
            dto.setRoomType(room.getRoomType());
            dto.setRoomClass(room.getRoomClass());
            dto.setRoomPrice(MoneyUtil.fenToYuan(room.getPrice()));
            dto.setWorkPrice(MoneyUtil.fenToYuan(room.getWorkPrice()));
            dto.setLockData(true);
            dto.setKongtiaoCount(1);
        }
        if (order.getCouponId() != null) {
            Coupon coupon = couponMapper.selectById(order.getCouponId());
            dto.setCouponName(coupon == null ? null : coupon.getCouponName());
        }
        if (order.getPkgId() != null) {
            Pkg pkg = pkgMapper.selectById(order.getPkgId());
            dto.setPkgName(pkg == null ? null : pkg.getPkgName());
        }
        return dto;
    }

    private String genOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "QP" + time + (1000 + ThreadLocalRandom.current().nextInt(9000));
    }

    private void fillMockPayParams(PayResultDTO result, String orderNo) {
        result.setTimeStamp(String.valueOf(System.currentTimeMillis() / 1000));
        result.setNonceStr(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        result.setPkg("prepay_id=mock_" + orderNo);
        result.setSignType("MD5");
        result.setPaySign("MOCK_PAY_SIGN");
    }
}
