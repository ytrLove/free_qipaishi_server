package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qipaishi.common.BizException;
import com.qipaishi.common.TenantContext;
import com.qipaishi.entity.ReserveRule;
import com.qipaishi.mapper.ReserveRuleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ReserveRuleService {

    private final ReserveRuleMapper reserveRuleMapper;
    private final AdminPermissionService permissionService;

    public ReserveRule saveRule(ReserveRule rule) {
        permissionService.requireAdmin();
        if (rule.getStoreId() == null) {
            throw new BizException("请选择门店");
        }
        permissionService.checkStoreAccess(rule.getStoreId());
        ReserveRule exist = reserveRuleMapper.selectOne(new LambdaQueryWrapper<ReserveRule>()
                .eq(ReserveRule::getStoreId, rule.getStoreId()));
        if (exist == null) {
            rule.setTenantId(TenantContext.get());
            reserveRuleMapper.insert(rule);
            return rule;
        }
        rule.setId(exist.getId());
        reserveRuleMapper.updateById(rule);
        return rule;
    }
}
