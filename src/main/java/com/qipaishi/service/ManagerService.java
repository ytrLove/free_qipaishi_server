package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.Constants;
import com.qipaishi.common.DateUtil;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.TenantContext;
import com.qipaishi.dto.CouponDTO;
import com.qipaishi.dto.OrderDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.entity.Balance;
import com.qipaishi.entity.ClearOrder;
import com.qipaishi.entity.Coupon;
import com.qipaishi.entity.GroupPay;
import com.qipaishi.entity.Member;
import com.qipaishi.entity.MoneyBill;
import com.qipaishi.entity.Room;
import com.qipaishi.entity.RoomOrder;
import com.qipaishi.entity.StoreAdmin;
import com.qipaishi.entity.StoreCleaner;
import com.qipaishi.entity.UserCoupon;
import com.qipaishi.entity.Withdrawal;
import com.qipaishi.entity.YdCancelAuth;
import com.qipaishi.mapper.BalanceMapper;
import com.qipaishi.mapper.ClearOrderMapper;
import com.qipaishi.mapper.CouponMapper;
import com.qipaishi.mapper.GroupPayMapper;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.mapper.MoneyBillMapper;
import com.qipaishi.mapper.RoomMapper;
import com.qipaishi.mapper.RoomOrderMapper;
import com.qipaishi.mapper.StoreAdminMapper;
import com.qipaishi.mapper.StoreCleanerMapper;
import com.qipaishi.mapper.UserCouponMapper;
import com.qipaishi.mapper.WithdrawalMapper;
import com.qipaishi.mapper.YdCancelAuthMapper;
import cn.hutool.crypto.digest.MD5;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ManagerService {

    private final MemberMapper memberMapper;
    private final StoreAdminMapper storeAdminMapper;
    private final StoreCleanerMapper storeCleanerMapper;
    private final GroupPayMapper groupPayMapper;
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final RoomOrderMapper roomOrderMapper;
    private final RoomMapper roomMapper;
    private final BalanceMapper balanceMapper;
    private final MoneyBillMapper moneyBillMapper;
    private final ClearOrderMapper clearOrderMapper;
    private final com.qipaishi.mapper.ClearBillMapper clearBillMapper;
    private final WithdrawalMapper withdrawalMapper;
    private final YdCancelAuthMapper ydCancelAuthMapper;
    private final AdminPermissionService permissionService;

    public PageDTO<StoreAdmin> getAdminUserPage(Integer pageNo, Integer pageSize, Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Page<StoreAdmin> page = storeAdminMapper.selectPage(new Page<>(pageNo, pageSize),
                new LambdaQueryWrapper<StoreAdmin>().eq(StoreAdmin::getStoreId, storeId).orderByDesc(StoreAdmin::getId));
        return new PageDTO<>(page.getRecords(), page.getTotal());
    }

    @Transactional
    public void saveAdminUser(Long storeId, String name, String mobile, Boolean isAdmin) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Member member = findOrCreateMember(mobile, com.qipaishi.common.LoginUser.USER_TYPE_ADMIN, name);
        StoreAdmin exist = storeAdminMapper.selectOne(new LambdaQueryWrapper<StoreAdmin>()
                .eq(StoreAdmin::getStoreId, storeId).eq(StoreAdmin::getMobile, mobile));
        if (exist == null) {
            StoreAdmin admin = new StoreAdmin();
            admin.setTenantId(TenantContext.get());
            admin.setStoreId(storeId);
            admin.setUserId(member.getId());
            admin.setName(name);
            admin.setMobile(mobile);
            admin.setIsAdmin(isAdmin);
            storeAdminMapper.insert(admin);
        } else {
            exist.setName(name);
            exist.setUserId(member.getId());
            exist.setIsAdmin(isAdmin);
            storeAdminMapper.updateById(exist);
        }
    }

    @Transactional
    public void deleteAdminUser(Long storeId, Long userId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        storeAdminMapper.delete(new LambdaQueryWrapper<StoreAdmin>()
                .eq(StoreAdmin::getStoreId, storeId).eq(StoreAdmin::getUserId, userId));
    }

    public PageDTO<StoreCleaner> getClearUserPage(Integer pageNo, Integer pageSize, Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Page<StoreCleaner> page = storeCleanerMapper.selectPage(new Page<>(pageNo, pageSize),
                new LambdaQueryWrapper<StoreCleaner>().eq(StoreCleaner::getStoreId, storeId).orderByDesc(StoreCleaner::getId));
        return new PageDTO<>(page.getRecords(), page.getTotal());
    }

    @Transactional
    public void saveClearUser(Long storeId, String name, String mobile) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Member member = findOrCreateMember(mobile, com.qipaishi.common.LoginUser.USER_TYPE_CLEANER, name);
        StoreCleaner exist = storeCleanerMapper.selectOne(new LambdaQueryWrapper<StoreCleaner>()
                .eq(StoreCleaner::getStoreId, storeId).eq(StoreCleaner::getMobile, mobile));
        if (exist == null) {
            StoreCleaner cleaner = new StoreCleaner();
            cleaner.setTenantId(TenantContext.get());
            cleaner.setStoreId(storeId);
            cleaner.setUserId(member.getId());
            cleaner.setName(name);
            cleaner.setMobile(mobile);
            storeCleanerMapper.insert(cleaner);
        } else {
            exist.setName(name);
            exist.setUserId(member.getId());
            storeCleanerMapper.updateById(exist);
        }
    }

    @Transactional
    public void deleteClearUser(Long storeId, Long userId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Long unfinished = clearOrderMapper.selectCount(new LambdaQueryWrapper<ClearOrder>()
                .eq(ClearOrder::getStoreId, storeId).eq(ClearOrder::getUserId, userId)
                .in(ClearOrder::getStatus, 0, 1, 2, 3));
        if (unfinished != null && unfinished > 0) {
            throw new BizException("该保洁员有未结算任务，请先结算");
        }
        storeCleanerMapper.delete(new LambdaQueryWrapper<StoreCleaner>()
                .eq(StoreCleaner::getStoreId, storeId).eq(StoreCleaner::getUserId, userId));
    }

    public void useGroupNo(Long storeId, String groupPayNo) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        GroupPay groupPay = groupPayMapper.selectOne(new LambdaQueryWrapper<GroupPay>()
                .eq(GroupPay::getStoreId, storeId).eq(GroupPay::getTicketNo, groupPayNo));
        if (groupPay == null) {
            throw new BizException("团购券不存在");
        }
        if (groupPay.getStatus() != 0) {
            throw new BizException("团购券已核销");
        }
        groupPay.setStatus(1);
        groupPay.setUseTime(LocalDateTime.now());
        groupPayMapper.updateById(groupPay);
    }

    public PageDTO<CouponDTO> getCouponPage(Integer pageNo, Integer pageSize, Long storeId, Integer type,
                                            Long roomId, Integer orderHour) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getStoreId, storeId);
        if (type != null) {
            wrapper.eq(Coupon::getType, type);
        }
        wrapper.orderByDesc(Coupon::getId);
        Page<Coupon> page = couponMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<CouponDTO> list = page.getRecords().stream().map(c -> {
            CouponDTO dto = new CouponDTO();
            dto.setCouponId(c.getId());
            dto.setCouponName(c.getCouponName());
            dto.setType(c.getType());
            dto.setPrice(MoneyUtil.fenToYuan(c.getPrice()));
            dto.setMinUsePrice(MoneyUtil.fenToYuan(c.getMinUsePrice()));
            dto.setExpriceTime(c.getExpriceTime());
            dto.setRoomType(c.getRoomType());
            dto.setStatus(c.getStatus());
            dto.setStoreId(c.getStoreId());
            return dto;
        }).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    @Transactional
    public void giftCoupon(Long couponId, Long userId) {
        permissionService.requireAdmin();
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BizException("优惠券不存在");
        }
        permissionService.checkStoreAccess(coupon.getStoreId());
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setTenantId(TenantContext.get());
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStoreId(coupon.getStoreId());
        userCoupon.setStatus(0);
        userCouponMapper.insert(userCoupon);
    }

    public CouponDTO getCouponDetail(Long couponId) {
        permissionService.requireAdmin();
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BizException("优惠券不存在");
        }
        permissionService.checkStoreAccess(coupon.getStoreId());
        CouponDTO dto = new CouponDTO();
        dto.setCouponId(coupon.getId());
        dto.setCouponName(coupon.getCouponName());
        dto.setType(coupon.getType());
        dto.setPrice(MoneyUtil.fenToYuan(coupon.getPrice()));
        dto.setMinUsePrice(MoneyUtil.fenToYuan(coupon.getMinUsePrice()));
        dto.setExpriceTime(coupon.getExpriceTime());
        dto.setRoomType(coupon.getRoomType());
        dto.setStatus(coupon.getStatus());
        dto.setStoreId(coupon.getStoreId());
        return dto;
    }

    @Transactional
    public void saveCouponDetail(CouponDTO dto) {
        permissionService.requireAdmin();
        if (dto.getStoreId() == null) {
            throw new BizException("请选择门店");
        }
        permissionService.checkStoreAccess(dto.getStoreId());
        Coupon coupon;
        if (dto.getCouponId() == null) {
            coupon = new Coupon();
            coupon.setTenantId(TenantContext.get());
        } else {
            coupon = couponMapper.selectById(dto.getCouponId());
            if (coupon == null) {
                throw new BizException("优惠券不存在");
            }
        }
        coupon.setStoreId(dto.getStoreId());
        coupon.setCouponName(dto.getCouponName());
        coupon.setExpriceTime(dto.getExpriceTime());
        coupon.setRoomType(dto.getRoomType());
        coupon.setStatus(1);
        int type = dto.getType() == null ? 2 : dto.getType();
        if (type == 3) {
            coupon.setType(1);
            coupon.setPrice(MoneyUtil.yuanToFen(dto.getPrice()).equals(0L)
                    ? 100 : MoneyUtil.yuanToFen(dto.getPrice()) * 100);
            coupon.setMinUsePrice(null);
        } else {
            coupon.setType(2);
            coupon.setPrice(MoneyUtil.yuanToFen(dto.getPrice()));
            coupon.setMinUsePrice(type == 2 ? MoneyUtil.yuanToFen(dto.getMinUsePrice()) : null);
        }
        if (dto.getCouponId() == null) {
            couponMapper.insert(coupon);
        } else {
            couponMapper.updateById(coupon);
        }
    }

    public PageDTO<Map<String, Object>> getOrderPage(Integer pageNo, Integer pageSize, Integer status,
                                                     Long storeId, Long userId, String orderColumn) {
        permissionService.requireAdmin();
        LambdaQueryWrapper<RoomOrder> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) {
            permissionService.checkStoreAccess(storeId);
            wrapper.eq(RoomOrder::getStoreId, storeId);
        } else {
            List<Long> storeIds = permissionService.myStoreIds();
            if (storeIds != null) {
                wrapper.in(RoomOrder::getStoreId, storeIds);
            }
        }
        if (userId != null) {
            wrapper.eq(RoomOrder::getUserId, userId);
        }
        if (status != null && status >= 0) {
            wrapper.eq(RoomOrder::getStatus, status);
        }
        wrapper.ne(RoomOrder::getStatus, Constants.OrderStatus.WAIT_PAY);
        if ("createTime".equals(orderColumn)) {
            wrapper.orderByDesc(RoomOrder::getCreateTime);
        } else if ("startTime".equals(orderColumn)) {
            wrapper.orderByDesc(RoomOrder::getStartTime);
        } else {
            wrapper.orderByDesc(RoomOrder::getId);
        }
        Page<RoomOrder> page = roomOrderMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(o -> {
            Map<String, Object> m = new HashMap<>();
            m.put("orderId", o.getId());
            m.put("orderNo", o.getOrderNo());
            m.put("orderKey", o.getOrderKey());
            m.put("status", o.getStatus());
            m.put("startTime", DateUtil.display(o.getStartTime()));
            m.put("endTime", DateUtil.display(o.getEndTime()));
            m.put("payType", o.getPayType());
            m.put("price", MoneyUtil.fenToYuan(o.getPayPrice()));
            m.put("payPrice", MoneyUtil.fenToYuan(o.getPayPrice()));
            m.put("storeId", o.getStoreId());
            m.put("roomId", o.getRoomId());
            Room room = roomMapper.selectById(o.getRoomId());
            m.put("roomName", room == null ? null : room.getRoomName());
            m.put("roomType", room == null ? null : room.getRoomType());
            Member member = memberMapper.selectById(o.getUserId());
            m.put("mobile", member == null ? null : member.getMobile());
            m.put("userId", o.getUserId());
            m.put("createTime", DateUtil.display(o.getCreateTime()));
            m.put("nightLong", o.getNightLong());
            return m;
        }).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    @Transactional
    public void changeOrderUser(Long orderId, String mobile) {
        permissionService.requireAdmin();
        RoomOrder order = roomOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        permissionService.checkStoreAccess(order.getStoreId());
        Member member = memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getMobile, mobile));
        if (member == null) {
            throw new BizException("该手机号用户不存在");
        }
        order.setUserId(member.getId());
        roomOrderMapper.updateById(order);
    }

    @Transactional
    public void changeOrder(Long orderId, Long roomId, String startTime, String endTime) {
        permissionService.requireAdmin();
        RoomOrder order = roomOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        permissionService.checkStoreAccess(order.getStoreId());
        if (roomId != null) {
            Room room = roomMapper.selectById(roomId);
            if (room == null) {
                throw new BizException("房间不存在");
            }
            order.setRoomId(roomId);
        }
        LocalDateTime start = DateUtil.parse(startTime);
        LocalDateTime end = DateUtil.parse(endTime);
        if (start != null) {
            order.setStartTime(start);
        }
        if (end != null) {
            order.setEndTime(end);
        }
        roomOrderMapper.updateById(order);
    }

    @Transactional
    public void cancelOrder(Long orderId) {
        permissionService.requireAdmin();
        RoomOrder order = roomOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        permissionService.checkStoreAccess(order.getStoreId());
        if (order.getStatus() == Constants.OrderStatus.USING) {
            throw new BizException("订单进行中，无法取消");
        }
        if (Boolean.TRUE.equals(order.getPaid()) && order.getRealPayPrice() != null && order.getRealPayPrice() > 0) {
            refundMoney(order, order.getRealPayPrice(), "订单取消退款");
        }
        order.setStatus(Constants.OrderStatus.CANCELED);
        roomOrderMapper.updateById(order);
    }

    @Transactional
    public void refundOrder(Long orderId) {
        permissionService.requireAdmin();
        RoomOrder order = roomOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        permissionService.checkStoreAccess(order.getStoreId());
        if (!Boolean.TRUE.equals(order.getPaid()) || order.getRealPayPrice() == null || order.getRealPayPrice() <= 0) {
            throw new BizException("订单无需退款");
        }
        refundMoney(order, order.getRealPayPrice(), "管理员退款");
        order.setStatus(Constants.OrderStatus.REFUNDED);
        roomOrderMapper.updateById(order);
    }

    @Transactional
    public void renewByAdmin(Long orderId, String endTime, Integer payType, String orderNo) {
        permissionService.requireAdmin();
        RoomOrder order = roomOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException("订单不存在");
        }
        permissionService.checkStoreAccess(order.getStoreId());
        LocalDateTime newEnd = DateUtil.parse(endTime);
        if (newEnd == null || !newEnd.isAfter(order.getEndTime())) {
            throw new BizException("续费时间错误");
        }
        if (payType != null && payType == Constants.PayType.BALANCE) {
            Room room = roomMapper.selectById(order.getRoomId());
            long minutes = java.time.Duration.between(order.getEndTime(), newEnd).toMinutes();
            BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, java.math.RoundingMode.HALF_UP);
            long hourlyPrice = room.getPrice() == null ? 0 : room.getPrice();
            long money = hours.multiply(BigDecimal.valueOf(hourlyPrice)).setScale(0, java.math.RoundingMode.HALF_UP).longValue();
            deductBalance(order.getUserId(), order.getStoreId(), money, "管理员续时");
        }
        order.setEndTime(newEnd);
        roomOrderMapper.updateById(order);
    }

    public PageDTO<Map<String, Object>> getMemberPage(Integer pageNo, Integer pageSize, String name,
                                                      String cloumnName, String sortRule) {
        permissionService.requireAdmin();
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(name)) {
            wrapper.and(w -> w.like(Member::getMobile, name).or().like(Member::getNickname, name));
        }
        wrapper.orderByDesc(Member::getId);
        Page<Member> page = memberMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        List<Map<String, Object>> list = page.getRecords().stream().map(m -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", m.getId());
            map.put("userId", m.getId());
            map.put("name", m.getNickname());
            map.put("mobile", m.getMobile());
            map.put("createTime", DateUtil.display(m.getCreateTime()));
            Long orderCount = roomOrderMapper.selectCount(new LambdaQueryWrapper<RoomOrder>()
                    .eq(RoomOrder::getUserId, m.getId())
                    .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START,
                            Constants.OrderStatus.USING, Constants.OrderStatus.FINISHED));
            map.put("orderCount", orderCount);
            return map;
        }).collect(Collectors.toList());
        if ("createTime".equals(cloumnName)) {
            list.sort((a, b) -> sortRule != null && "ASC".equalsIgnoreCase(sortRule)
                    ? String.valueOf(a.get("createTime")).compareTo(String.valueOf(b.get("createTime")))
                    : String.valueOf(b.get("createTime")).compareTo(String.valueOf(a.get("createTime"))));
        } else if ("orderCount".equals(cloumnName)) {
            list.sort((a, b) -> sortRule != null && "ASC".equalsIgnoreCase(sortRule)
                    ? Long.compare((Long) a.get("orderCount"), (Long) b.get("orderCount"))
                    : Long.compare((Long) b.get("orderCount"), (Long) a.get("orderCount")));
        }
        return new PageDTO<>(list, page.getTotal());
    }

    @Transactional
    public void recharge(Long userId, Long storeId, BigDecimal money) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        Long fen = MoneyUtil.yuanToFen(money);
        if (fen <= 0) {
            throw new BizException("充值金额必须大于0");
        }
        Balance balance = balanceMapper.selectOne(new LambdaQueryWrapper<Balance>()
                .eq(Balance::getUserId, userId).eq(Balance::getStoreId, storeId));
        if (balance == null) {
            balance = new Balance();
            balance.setTenantId(TenantContext.get());
            balance.setUserId(userId);
            balance.setStoreId(storeId);
            balance.setBalance(0L);
            balance.setGiftBalance(0L);
            balanceMapper.insert(balance);
        }
        balance.setBalance((balance.getBalance() == null ? 0 : balance.getBalance()) + fen);
        balanceMapper.updateById(balance);
        insertBill(userId, storeId, Constants.BillType.RECHARGE, fen, "管理员充值");
    }

    public PageDTO<ClearOrder> getClearManagerPage(Integer pageNo, Integer pageSize, Long storeId, Long userId,
                                                   Integer status, String startTime, String endTime) {
        permissionService.requireAdmin();
        if (storeId != null) {
            permissionService.checkStoreAccess(storeId);
        }
        LambdaQueryWrapper<ClearOrder> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) {
            wrapper.eq(ClearOrder::getStoreId, storeId);
        } else {
            List<Long> storeIds = permissionService.myStoreIds();
            if (storeIds != null) {
                wrapper.in(ClearOrder::getStoreId, storeIds);
            }
        }
        if (userId != null) {
            wrapper.eq(ClearOrder::getUserId, userId);
        }
        if (status != null && status >= 0) {
            wrapper.eq(ClearOrder::getStatus, status);
        }
        if (StringUtils.hasText(startTime)) {
            wrapper.ge(ClearOrder::getCreateTime, DateUtil.parse(startTime));
        }
        if (StringUtils.hasText(endTime)) {
            wrapper.le(ClearOrder::getCreateTime, DateUtil.parse(endTime));
        }
        wrapper.orderByDesc(ClearOrder::getId);
        Page<ClearOrder> page = clearOrderMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return new PageDTO<>(page.getRecords(), page.getTotal());
    }

    @Transactional
    public void cancelClear(Long id) {
        permissionService.requireAdmin();
        ClearOrder clearOrder = clearOrderMapper.selectById(id);
        if (clearOrder == null) {
            throw new BizException("任务不存在");
        }
        permissionService.checkStoreAccess(clearOrder.getStoreId());
        clearOrder.setStatus(4);
        clearOrderMapper.updateById(clearOrder);
    }

    @Transactional
    public void settlementClearUser(Long userId, Long storeId, BigDecimal money, String startTime, String endTime) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        LocalDateTime start = DateUtil.parse(startTime);
        LocalDateTime end = DateUtil.parse(endTime);
        List<ClearOrder> tasks = clearOrderMapper.selectList(new LambdaQueryWrapper<ClearOrder>()
                .eq(ClearOrder::getStoreId, storeId)
                .eq(ClearOrder::getUserId, userId)
                .eq(ClearOrder::getStatus, 3)
                .ge(start != null, ClearOrder::getCreateTime, start)
                .le(end != null, ClearOrder::getCreateTime, end));
        Long fen = MoneyUtil.yuanToFen(money);
        for (ClearOrder task : tasks) {
            task.setStatus(6);
            task.setSettlementMoney(fen);
            task.setSettlementTime(LocalDateTime.now());
            clearOrderMapper.updateById(task);
        }
        com.qipaishi.entity.ClearBill bill = new com.qipaishi.entity.ClearBill();
        bill.setTenantId(TenantContext.get());
        bill.setUserId(userId);
        bill.setStoreId(storeId);
        bill.setMoney(fen);
        bill.setTaskCount(tasks.size());
        bill.setStartTime(start);
        bill.setEndTime(end);
        clearBillMapper.insert(bill);
    }

    @Transactional
    public void complaintClearInfo(Long clearId, Boolean complaint, String complaintDesc) {
        permissionService.requireAdmin();
        ClearOrder clearOrder = clearOrderMapper.selectById(clearId);
        if (clearOrder == null) {
            throw new BizException("任务不存在");
        }
        permissionService.checkStoreAccess(clearOrder.getStoreId());
        clearOrder.setComplaint(complaint);
        clearOrder.setComplaintDesc(complaintDesc);
        clearOrder.setStatus(Boolean.TRUE.equals(complaint) ? 5 : 3);
        clearOrderMapper.updateById(clearOrder);
    }

    public List<CouponDTO> getUserCouponByAdmin(Long userId) {
        permissionService.requireAdmin();
        List<UserCoupon> list = userCouponMapper.selectList(new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId));
        return list.stream().map(uc -> {
            Coupon coupon = couponMapper.selectById(uc.getCouponId());
            if (coupon == null) {
                return null;
            }
            CouponDTO dto = new CouponDTO();
            dto.setCouponId(uc.getId());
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

    public void revokeCoupon(Long userCouponId) {
        permissionService.requireAdmin();
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        if (userCoupon != null) {
            permissionService.checkStoreAccess(userCoupon.getStoreId());
            userCouponMapper.deleteById(userCouponId);
        }
    }

    public List<Map<String, Object>> getYDCancelAuthList(Long storeId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        List<YdCancelAuth> list = ydCancelAuthMapper.selectList(new LambdaQueryWrapper<YdCancelAuth>()
                .eq(YdCancelAuth::getStoreId, storeId).isNull(YdCancelAuth::getAuditResult));
        return list.stream().map(a -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", a.getId());
            m.put("orderId", a.getOrderId());
            m.put("storeId", a.getStoreId());
            RoomOrder order = roomOrderMapper.selectById(a.getOrderId());
            if (order != null) {
                m.put("endTime", DateUtil.display(order.getEndTime()));
                m.put("orderNo", order.getOrderNo());
            }
            return m;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void auditYD(Integer auditResult, Long storeId, Long orderId) {
        permissionService.requireAdmin();
        permissionService.checkStoreAccess(storeId);
        YdCancelAuth auth = ydCancelAuthMapper.selectOne(new LambdaQueryWrapper<YdCancelAuth>()
                .eq(YdCancelAuth::getStoreId, storeId).eq(YdCancelAuth::getOrderId, orderId));
        if (auth == null) {
            throw new BizException("申请不存在");
        }
        auth.setAuditResult(auditResult);
        ydCancelAuthMapper.updateById(auth);
        if (auditResult != null && auditResult == 1) {
            RoomOrder order = roomOrderMapper.selectById(orderId);
            if (order != null && order.getStatus() == Constants.OrderStatus.PAID_NOT_START) {
                if (Boolean.TRUE.equals(order.getPaid()) && order.getRealPayPrice() != null && order.getRealPayPrice() > 0) {
                    refundMoney(order, order.getRealPayPrice(), "抖音取消授权退款");
                }
                order.setStatus(Constants.OrderStatus.CANCELED);
                roomOrderMapper.updateById(order);
            }
        }
    }

    @Transactional
    public Map<String, Object> applyWithdrawal() {
        permissionService.requireAdmin();
        Long userId = com.qipaishi.common.UserContext.userId();
        List<Long> storeIds = permissionService.myStoreIds();
        LambdaQueryWrapper<RoomOrder> wrapper = new LambdaQueryWrapper<RoomOrder>()
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START,
                        Constants.OrderStatus.USING, Constants.OrderStatus.FINISHED)
                .eq(RoomOrder::getPaid, true);
        if (storeIds != null) {
            wrapper.in(RoomOrder::getStoreId, storeIds);
        }
        Long revenue = roomOrderMapper.selectList(wrapper).stream()
                .mapToLong(o -> o.getRealPayPrice() == null ? 0 : o.getRealPayPrice()).sum();
        List<Withdrawal> withdrawals = withdrawalMapper.selectList(new LambdaQueryWrapper<Withdrawal>()
                .eq(Withdrawal::getUserId, userId));
        Long withdrawn = withdrawals.stream().mapToLong(w -> w.getMoney() == null ? 0 : w.getMoney()).sum();
        long available = revenue - withdrawn;
        if (available <= 0) {
            throw new BizException("暂无可提现余额");
        }
        long fee = Math.round(available * 0.01);
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setTenantId(TenantContext.get());
        withdrawal.setUserId(userId);
        withdrawal.setMoney(available);
        withdrawal.setFee(fee);
        withdrawal.setStatus(1);
        withdrawalMapper.insert(withdrawal);
        Map<String, Object> result = new HashMap<>();
        result.put("money", MoneyUtil.fenToYuan(available));
        result.put("fee", MoneyUtil.fenToYuan(fee));
        return result;
    }

    @Transactional
    public String submitOrder(Long roomId, String startTime, String endTime, String mobile, Boolean statistics) {
        permissionService.requireAdmin();
        Room room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new BizException("房间不存在");
        }
        permissionService.checkStoreAccess(room.getStoreId());
        LocalDateTime start = DateUtil.parse(startTime);
        LocalDateTime end = DateUtil.parse(endTime);
        if (start == null || end == null || !end.isAfter(start)) {
            throw new BizException("请选择正确的时间");
        }
        Member member = memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getMobile, mobile));
        if (member == null) {
            member = new Member();
            member.setTenantId(TenantContext.get());
            member.setMobile(mobile);
            member.setNickname("会员" + mobile.substring(7));
            member.setStatus(1);
            member.setUserType(com.qipaishi.common.LoginUser.USER_TYPE_NORMAL);
            memberMapper.insert(member);
        }
        Long count = roomOrderMapper.selectCount(new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getRoomId, roomId)
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START, Constants.OrderStatus.USING)
                .lt(RoomOrder::getStartTime, end).gt(RoomOrder::getEndTime, start));
        if (count != null && count > 0) {
            throw new BizException("该时段房间已被预订");
        }
        RoomOrder order = new RoomOrder();
        order.setTenantId(TenantContext.get());
        order.setOrderNo(genOrderNo());
        order.setOrderKey(java.util.UUID.randomUUID().toString().replace("-", ""));
        order.setUserId(member.getId());
        order.setStoreId(room.getStoreId());
        order.setRoomId(roomId);
        order.setStatus(start.isAfter(LocalDateTime.now())
                ? Constants.OrderStatus.PAID_NOT_START : Constants.OrderStatus.USING);
        order.setStartTime(start);
        order.setEndTime(end);
        order.setPayType(0);
        order.setPayPrice(0L);
        order.setRealPayPrice(0L);
        order.setDeposit(0L);
        order.setNightLong(false);
        order.setPaid(true);
        roomOrderMapper.insert(order);
        return order.getOrderNo();
    }

    private Member findOrCreateMember(String mobile, int userType, String name) {
        Member member = memberMapper.selectOne(new LambdaQueryWrapper<Member>().eq(Member::getMobile, mobile));
        if (member == null) {
            member = new Member();
            member.setTenantId(TenantContext.get());
            member.setMobile(mobile);
            member.setNickname(name == null ? "会员" + mobile.substring(7) : name);
            member.setPassword(MD5.create().digestHex("123456"));
            member.setStatus(1);
            member.setUserType(userType);
            memberMapper.insert(member);
        } else if (member.getUserType() == null || member.getUserType() == com.qipaishi.common.LoginUser.USER_TYPE_NORMAL) {
            member.setUserType(userType);
            memberMapper.updateById(member);
        }
        return member;
    }

    private void refundMoney(RoomOrder order, Long money, String remark) {
        if (order.getPayType() != null && order.getPayType() == Constants.PayType.BALANCE) {
            Balance balance = balanceMapper.selectOne(new LambdaQueryWrapper<Balance>()
                    .eq(Balance::getUserId, order.getUserId()).eq(Balance::getStoreId, order.getStoreId()));
            if (balance != null) {
                balance.setBalance((balance.getBalance() == null ? 0 : balance.getBalance()) + money);
                balanceMapper.updateById(balance);
            }
        }
        insertBill(order.getUserId(), order.getStoreId(), Constants.BillType.REFUND, money, remark);
    }

    private void deductBalance(Long userId, Long storeId, Long money, String remark) {
        Balance balance = balanceMapper.selectOne(new LambdaQueryWrapper<Balance>()
                .eq(Balance::getUserId, userId).eq(Balance::getStoreId, storeId));
        if (balance == null) {
            throw new BizException("余额不足");
        }
        long gift = balance.getGiftBalance() == null ? 0 : balance.getGiftBalance();
        long main = balance.getBalance() == null ? 0 : balance.getBalance();
        if (gift + main < money) {
            throw new BizException("余额不足");
        }
        long fromGift = Math.min(gift, money);
        balance.setGiftBalance(gift - fromGift);
        balance.setBalance(main - (money - fromGift));
        balanceMapper.updateById(balance);
        insertBill(userId, storeId, Constants.BillType.CONSUME, money, remark);
    }

    private void insertBill(Long userId, Long storeId, int type, Long money, String remark) {
        MoneyBill bill = new MoneyBill();
        bill.setTenantId(TenantContext.get());
        bill.setUserId(userId);
        bill.setStoreId(storeId);
        bill.setType(type);
        bill.setMoney(money);
        bill.setRemark(remark);
        moneyBillMapper.insert(bill);
    }

    private String genOrderNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "QP" + time + (1000 + ThreadLocalRandom.current().nextInt(9000));
    }
}
