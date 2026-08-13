package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qipaishi.common.Constants;
import com.qipaishi.common.DateUtil;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.UserContext;
import com.qipaishi.entity.GroupPay;
import com.qipaishi.entity.MoneyBill;
import com.qipaishi.entity.RoomOrder;
import com.qipaishi.entity.Store;
import com.qipaishi.entity.Withdrawal;
import com.qipaishi.mapper.GroupPayMapper;
import com.qipaishi.mapper.MoneyBillMapper;
import com.qipaishi.mapper.RoomOrderMapper;
import com.qipaishi.mapper.RoomMapper;
import com.qipaishi.mapper.StoreMapper;
import com.qipaishi.mapper.WithdrawalMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChartService {

    private final RoomOrderMapper roomOrderMapper;
    private final MoneyBillMapper moneyBillMapper;
    private final StoreMapper storeMapper;
    private final RoomMapper roomMapper;
    private final GroupPayMapper groupPayMapper;
    private final WithdrawalMapper withdrawalMapper;
    private final AdminPermissionService permissionService;

    private static final DateTimeFormatter KEY_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Map<String, Object> getRevenueChart(Long storeId) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, null, null);
        long totalMoney = orders.stream().mapToLong(o -> o.getRealPayPrice() == null ? 0 : o.getRealPayPrice()).sum();
        long totalOrder = orders.size();
        List<Withdrawal> withdrawals = withdrawalMapper.selectList(new LambdaQueryWrapper<Withdrawal>()
                .eq(Withdrawal::getUserId, UserContext.userId()));
        long withdrawalMoney = withdrawals.stream().mapToLong(w -> w.getMoney() == null ? 0 : w.getMoney()).sum();
        Map<String, Object> result = new HashMap<>();
        result.put("totalMoney", MoneyUtil.fenToYuan(totalMoney));
        result.put("totalOrder", totalOrder);
        result.put("withdrawalMoney", MoneyUtil.fenToYuan(withdrawalMoney));
        return result;
    }

    public Map<String, Object> getBusinessStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, parseStart(startTime), parseEnd(endTime));
        long total = orders.stream().mapToLong(o -> o.getRealPayPrice() == null ? 0 : o.getRealPayPrice()).sum();
        long userCount = orders.stream().map(RoomOrder::getUserId).distinct().count();
        long memberCount = memberCount(storeId);
        long mtMoney = platformMoney(orders, 1);
        long dyMoney = platformMoney(orders, 2);
        long ksMoney = platformMoney(orders, 3);
        long ydMoney = dyMoney;
        long money = total - mtMoney - dyMoney - ksMoney;
        Map<String, Object> result = new HashMap<>();
        result.put("total", MoneyUtil.fenToYuan(total));
        result.put("orderCount", orders.size());
        result.put("userCount", userCount);
        result.put("memberCount", memberCount);
        result.put("money", MoneyUtil.fenToYuan(money));
        result.put("mtMoney", MoneyUtil.fenToYuan(mtMoney));
        result.put("dyMoney", MoneyUtil.fenToYuan(dyMoney));
        result.put("ksMoney", MoneyUtil.fenToYuan(ksMoney));
        result.put("ydMoney", MoneyUtil.fenToYuan(ydMoney));
        return result;
    }

    public List<Map<String, Object>> getRevenueStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, parseStart(startTime), parseEnd(endTime));
        Map<String, Long> byDay = new TreeMap<>();
        for (RoomOrder o : orders) {
            String key = dayKey(o.getCreateTime());
            byDay.merge(key, o.getRealPayPrice() == null ? 0 : o.getRealPayPrice(), Long::sum);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> e : byDay.entrySet()) {
            result.add(kv(e.getKey(), MoneyUtil.fenToYuan(e.getValue()).doubleValue()));
        }
        return result;
    }

    public List<Map<String, Object>> getOrderStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, parseStart(startTime), parseEnd(endTime));
        Map<String, Long> byDay = new TreeMap<>();
        for (RoomOrder o : orders) {
            byDay.merge(dayKey(o.getCreateTime()), 1L, Long::sum);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> e : byDay.entrySet()) {
            result.add(kv(e.getKey(), e.getValue()));
        }
        return result;
    }

    public List<Map<String, Object>> getMemberStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, parseStart(startTime), parseEnd(endTime));
        Map<String, java.util.Set<Long>> byDay = new TreeMap<>();
        for (RoomOrder o : orders) {
            byDay.computeIfAbsent(dayKey(o.getCreateTime()), k -> new java.util.HashSet<>()).add(o.getUserId());
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, java.util.Set<Long>> e : byDay.entrySet()) {
            result.add(kv(e.getKey(), e.getValue().size()));
        }
        return result;
    }

    public List<Map<String, Object>> getRoomUseStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, parseStart(startTime), parseEnd(endTime));
        long roomCount = roomCount(storeId);
        Map<String, Long> minutesByDay = new TreeMap<>();
        for (RoomOrder o : orders) {
            long minutes = o.getStartTime() == null || o.getEndTime() == null ? 0
                    : java.time.Duration.between(o.getStartTime(), o.getEndTime()).toMinutes();
            minutesByDay.merge(dayKey(o.getStartTime()), Math.min(minutes, 1440), Long::sum);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> e : minutesByDay.entrySet()) {
            double rate = roomCount == 0 ? 0 : e.getValue() * 100.0 / (roomCount * 1440.0);
            result.add(kv(e.getKey(), Math.round(rate * 100.0) / 100.0));
        }
        return result;
    }

    public List<Map<String, Object>> getRoomUseHourStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, parseStart(startTime), parseEnd(endTime));
        Map<String, Long> minutesByDay = new TreeMap<>();
        for (RoomOrder o : orders) {
            long minutes = o.getStartTime() == null || o.getEndTime() == null ? 0
                    : java.time.Duration.between(o.getStartTime(), o.getEndTime()).toMinutes();
            minutesByDay.merge(dayKey(o.getStartTime()), minutes, Long::sum);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Long> e : minutesByDay.entrySet()) {
            double hours = Math.round(e.getValue() / 6.0) / 10.0;
            result.add(kv(e.getKey(), hours));
        }
        return result;
    }

    public List<Map<String, Object>> getIncomeStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        List<RoomOrder> orders = listPaidOrders(storeId, parseStart(startTime), parseEnd(endTime));
        List<Map<String, Object>> result = new ArrayList<>();
        for (RoomOrder o : orders) {
            Map<String, Object> m = new LinkedHashMap<>();
            Store store = storeMapper.selectById(o.getStoreId());
            m.put("storeName", store == null ? null : store.getStoreName());
            m.put("price", MoneyUtil.fenToYuan(o.getRealPayPrice()));
            m.put("payType", o.getPayType());
            m.put("createTime", DateUtil.display(o.getCreateTime()));
            result.add(m);
        }
        return result;
    }

    public List<Map<String, Object>> getRechargeStatistics(Long storeId, String startTime, String endTime) {
        permissionService.requireAdmin();
        LambdaQueryWrapper<MoneyBill> wrapper = new LambdaQueryWrapper<MoneyBill>()
                .eq(MoneyBill::getType, Constants.BillType.RECHARGE);
        if (storeId != null) {
            wrapper.eq(MoneyBill::getStoreId, storeId);
        }
        if (parseStart(startTime) != null) {
            wrapper.ge(MoneyBill::getCreateTime, parseStart(startTime));
        }
        if (parseEnd(endTime) != null) {
            wrapper.le(MoneyBill::getCreateTime, parseEnd(endTime));
        }
        wrapper.orderByDesc(MoneyBill::getId);
        return moneyBillMapper.selectList(wrapper).stream().map(b -> {
            Map<String, Object> m = new LinkedHashMap<>();
            Store store = b.getStoreId() == null ? null : storeMapper.selectById(b.getStoreId());
            m.put("storeName", store == null ? null : store.getStoreName());
            m.put("price", MoneyUtil.fenToYuan(b.getMoney()));
            m.put("createTime", DateUtil.display(b.getCreateTime()));
            return m;
        }).collect(Collectors.toList());
    }

    private List<RoomOrder> listPaidOrders(Long storeId, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<RoomOrder> wrapper = new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getPaid, true)
                .in(RoomOrder::getStatus, Constants.OrderStatus.PAID_NOT_START,
                        Constants.OrderStatus.USING, Constants.OrderStatus.FINISHED);
        if (storeId != null) {
            wrapper.eq(RoomOrder::getStoreId, storeId);
        } else {
            List<Long> storeIds = permissionService.myStoreIds();
            if (storeIds != null) {
                wrapper.in(RoomOrder::getStoreId, storeIds);
            }
        }
        if (start != null) {
            wrapper.ge(RoomOrder::getCreateTime, start);
        }
        if (end != null) {
            wrapper.le(RoomOrder::getCreateTime, end.plusDays(1));
        }
        return roomOrderMapper.selectList(wrapper);
    }

    private long memberCount(Long storeId) {
        LambdaQueryWrapper<RoomOrder> wrapper = new LambdaQueryWrapper<RoomOrder>()
                .eq(RoomOrder::getPaid, true);
        if (storeId != null) {
            wrapper.eq(RoomOrder::getStoreId, storeId);
        }
        return roomOrderMapper.selectList(wrapper).stream().map(RoomOrder::getUserId).distinct().count();
    }

    private long roomCount(Long storeId) {
        LambdaQueryWrapper<com.qipaishi.entity.Room> wrapper = new LambdaQueryWrapper<>();
        if (storeId != null) {
            wrapper.eq(com.qipaishi.entity.Room::getStoreId, storeId);
        } else {
            List<Long> storeIds = permissionService.myStoreIds();
            if (storeIds != null) {
                wrapper.in(com.qipaishi.entity.Room::getStoreId, storeIds);
            }
        }
        return roomMapper.selectCount(wrapper);
    }

    private long platformMoney(List<RoomOrder> orders, int platform) {
        long sum = 0;
        for (RoomOrder o : orders) {
            if (o.getPayType() != null && o.getPayType() == Constants.PayType.GROUP && o.getGroupPayNo() != null) {
                GroupPay gp = groupPayMapper.selectOne(new LambdaQueryWrapper<GroupPay>()
                        .eq(GroupPay::getTicketNo, o.getGroupPayNo()));
                if (gp != null && gp.getPlatform() != null && gp.getPlatform() == platform) {
                    sum += o.getRealPayPrice() == null ? 0 : o.getRealPayPrice();
                }
            }
        }
        return sum;
    }

    private LocalDateTime parseStart(String time) {
        return DateUtil.parse(time);
    }

    private LocalDateTime parseEnd(String time) {
        return DateUtil.parse(time);
    }

    private String dayKey(LocalDateTime time) {
        if (time == null) {
            return "";
        }
        return time.format(KEY_FMT);
    }

    private Map<String, Object> kv(String key, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("value", value);
        return m;
    }
}
