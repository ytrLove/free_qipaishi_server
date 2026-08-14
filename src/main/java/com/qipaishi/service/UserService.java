package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qipaishi.common.BizException;
import com.qipaishi.common.Constants;
import com.qipaishi.common.DateUtil;
import com.qipaishi.common.MoneyUtil;
import com.qipaishi.common.TenantContext;
import com.qipaishi.common.UserContext;
import com.qipaishi.dto.BalanceDTO;
import com.qipaishi.dto.BillDTO;
import com.qipaishi.dto.CouponDTO;
import com.qipaishi.dto.PageDTO;
import com.qipaishi.dto.PayResultDTO;
import com.qipaishi.entity.Balance;
import com.qipaishi.entity.Coupon;
import com.qipaishi.entity.DiscountRule;
import com.qipaishi.entity.Member;
import com.qipaishi.entity.MoneyBill;
import com.qipaishi.entity.RechargeOrder;
import com.qipaishi.entity.Store;
import com.qipaishi.mapper.BalanceMapper;
import com.qipaishi.mapper.CouponMapper;
import com.qipaishi.mapper.DiscountRuleMapper;
import com.qipaishi.mapper.MemberMapper;
import com.qipaishi.mapper.MoneyBillMapper;
import com.qipaishi.mapper.RechargeOrderMapper;
import com.qipaishi.mapper.StoreMapper;
import com.qipaishi.mapper.UserCouponMapper;
import com.qipaishi.vo.BillPageVO;
import com.qipaishi.vo.CouponPageVO;
import com.qipaishi.vo.RechargeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final MemberMapper memberMapper;
    private final BalanceMapper balanceMapper;
    private final MoneyBillMapper moneyBillMapper;
    private final StoreMapper storeMapper;
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final DiscountRuleMapper discountRuleMapper;
    private final RechargeOrderMapper rechargeOrderMapper;
    private final OrderService orderService;

    @org.springframework.beans.factory.annotation.Value("${qipaishi.wechat.mock:true}")
    private boolean wechatMock;

    public Member getCurrentUser() {
        Member member = memberMapper.selectById(UserContext.userId());
        if (member != null) {
            member.setPassword(null);
        }
        return member;
    }

    public PageDTO<CouponDTO> getCouponPage(CouponPageVO vo) {
        List<CouponDTO> all = orderService.getCouponList(vo.getStoreId(), vo.getStatus(), vo.getRoomId());
        int from = (vo.getPageNo() - 1) * vo.getPageSize();
        int to = Math.min(all.size(), from + vo.getPageSize());
        List<CouponDTO> list = from >= all.size() ? List.of() : all.subList(from, to);
        return new PageDTO<>(list, (long) all.size());
    }

    public List<BillDTO> getGiftBalanceList() {
        return moneyBillMapper.selectList(new LambdaQueryWrapper<MoneyBill>()
                        .eq(MoneyBill::getUserId, UserContext.userId())
                        .eq(MoneyBill::getType, Constants.BillType.GIFT)
                        .orderByDesc(MoneyBill::getId))
                .stream().map(this::toBillDTO).collect(Collectors.toList());
    }

    public PageDTO<BillDTO> getMoneyBillPage(BillPageVO vo) {
        LambdaQueryWrapper<MoneyBill> wrapper = new LambdaQueryWrapper<MoneyBill>()
                .eq(MoneyBill::getUserId, UserContext.userId())
                .orderByDesc(MoneyBill::getId);
        if (vo.getStartTime() != null && !vo.getStartTime().isBlank()) {
            wrapper.ge(MoneyBill::getCreateTime, DateUtil.parse(vo.getStartTime()));
        }
        if (vo.getEndTime() != null && !vo.getEndTime().isBlank()) {
            wrapper.le(MoneyBill::getCreateTime, DateUtil.parse(vo.getEndTime()));
        }
        Page<MoneyBill> page = moneyBillMapper.selectPage(new Page<>(vo.getPageNo(), vo.getPageSize()), wrapper);
        List<BillDTO> list = page.getRecords().stream().map(this::toBillDTO).collect(Collectors.toList());
        return new PageDTO<>(list, page.getTotal());
    }

    public BalanceDTO getStoreBalance(Long storeId) {
        Balance balance = balanceMapper.selectOne(new LambdaQueryWrapper<Balance>()
                .eq(Balance::getUserId, UserContext.userId())
                .eq(Balance::getStoreId, storeId));
        if (balance == null) {
            return new BalanceDTO(MoneyUtil.fenToYuan(0L), MoneyUtil.fenToYuan(0L));
        }
        return new BalanceDTO(
                MoneyUtil.fenToYuan(balance.getBalance()),
                MoneyUtil.fenToYuan(balance.getGiftBalance()));
    }

    public void updateAvatar(String avatarUrl) {
        Member member = memberMapper.selectById(UserContext.userId());
        member.setAvatar(avatarUrl);
        memberMapper.updateById(member);
    }

    public void updateNickname(String nickname) {
        Member member = memberMapper.selectById(UserContext.userId());
        member.setNickname(nickname);
        memberMapper.updateById(member);
    }

    public void updateMobile(String mobile) {
        Long count = memberMapper.selectCount(new LambdaQueryWrapper<Member>()
                .eq(Member::getMobile, mobile)
                .ne(Member::getId, UserContext.userId()));
        if (count != null && count > 0) {
            throw new BizException("该手机号已被注册");
        }
        Member member = memberMapper.selectById(UserContext.userId());
        member.setMobile(mobile);
        memberMapper.updateById(member);
    }

    public PayResultDTO preRechargeBalance(RechargeVO vo) {
        Long userId = vo.getUserId() == null ? UserContext.userId() : vo.getUserId();
        if (vo.getStoreId() == null || vo.getPrice() == null || vo.getPrice() <= 0) {
            throw new BizException("充值参数错误");
        }
        RechargeOrder order = new RechargeOrder();
        order.setTenantId(TenantContext.get());
        order.setOrderNo(genOrderNo());
        order.setUserId(userId);
        order.setStoreId(vo.getStoreId());
        order.setPrice(vo.getPrice());
        order.setStatus(0);
        rechargeOrderMapper.insert(order);
        if (wechatMock) {
            creditRecharge(order);
        }
        PayResultDTO result = new PayResultDTO();
        result.setOrderNo(order.getOrderNo());
        result.setPayPrice(MoneyUtil.fenToYuan(vo.getPrice()));
        fillMockPayParams(result, order.getOrderNo());
        return result;
    }

    @Transactional
    public void rechargeBalance(RechargeVO vo) {
        if (vo.getOrderNo() == null || vo.getOrderNo().isBlank()) {
            throw new BizException("订单号不能为空");
        }
        RechargeOrder order = rechargeOrderMapper.selectOne(new LambdaQueryWrapper<RechargeOrder>()
                .eq(RechargeOrder::getOrderNo, vo.getOrderNo()));
        if (order == null) {
            throw new BizException("充值订单不存在");
        }
        creditRecharge(order);
    }

    @Transactional
    public void mockRechargePaySuccess(String orderNo) {
        RechargeOrder order = rechargeOrderMapper.selectOne(new LambdaQueryWrapper<RechargeOrder>()
                .eq(RechargeOrder::getOrderNo, orderNo));
        if (order == null) {
            throw new BizException("充值订单不存在");
        }
        creditRecharge(order);
    }

    private void creditRecharge(RechargeOrder order) {
        if (order.getStatus() == 1) {
            return;
        }
        order.setStatus(1);
        rechargeOrderMapper.updateById(order);

        Balance balance = balanceMapper.selectOne(new LambdaQueryWrapper<Balance>()
                .eq(Balance::getUserId, order.getUserId())
                .eq(Balance::getStoreId, order.getStoreId()));
        if (balance == null) {
            balance = new Balance();
            balance.setTenantId(TenantContext.get());
            balance.setUserId(order.getUserId());
            balance.setStoreId(order.getStoreId());
            balance.setBalance(0L);
            balance.setGiftBalance(0L);
            balanceMapper.insert(balance);
        }
        balance.setBalance((balance.getBalance() == null ? 0 : balance.getBalance()) + order.getPrice());
        balanceMapper.updateById(balance);

        Long gift = 0L;
        DiscountRule rule = discountRuleMapper.selectOne(new LambdaQueryWrapper<DiscountRule>()
                .eq(DiscountRule::getStoreId, order.getStoreId())
                .eq(DiscountRule::getPayMoney, order.getPrice())
                .eq(DiscountRule::getStatus, 1));
        if (rule != null && rule.getGiftMoney() != null && rule.getGiftMoney() > 0) {
            gift = rule.getGiftMoney();
            balance.setGiftBalance((balance.getGiftBalance() == null ? 0 : balance.getGiftBalance()) + gift);
            balanceMapper.updateById(balance);
        }

        insertBill(order.getUserId(), order.getStoreId(), Constants.BillType.RECHARGE, order.getPrice(), "充值");
        if (gift > 0) {
            insertBill(order.getUserId(), order.getStoreId(), Constants.BillType.GIFT, gift, "充值赠送");
        }
    }

    private BillDTO toBillDTO(MoneyBill bill) {
        BillDTO dto = new BillDTO();
        dto.setId(bill.getId());
        dto.setType(bill.getType());
        dto.setMoney(MoneyUtil.fenToYuan(bill.getMoney()));
        dto.setRemark(bill.getRemark());
        dto.setStoreId(bill.getStoreId());
        dto.setCreateTime(bill.getCreateTime());
        Store store = bill.getStoreId() == null ? null : storeMapper.selectById(bill.getStoreId());
        dto.setStoreName(store == null ? null : store.getStoreName());
        return dto;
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
        return "CZ" + time + (1000 + ThreadLocalRandom.current().nextInt(9000));
    }

    private void fillMockPayParams(PayResultDTO result, String orderNo) {
        result.setTimeStamp(String.valueOf(System.currentTimeMillis() / 1000));
        result.setNonceStr(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        result.setPkg("prepay_id=mock_" + orderNo);
        result.setSignType("MD5");
        result.setPaySign("MOCK_PAY_SIGN");
    }
}
