package com.qipaishi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.qipaishi.common.BizException;
import com.qipaishi.common.LoginUser;
import com.qipaishi.common.UserContext;
import com.qipaishi.entity.StoreAdmin;
import com.qipaishi.entity.StoreCleaner;
import com.qipaishi.mapper.StoreAdminMapper;
import com.qipaishi.mapper.StoreCleanerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminPermissionService {

    private final StoreAdminMapper storeAdminMapper;
    private final StoreCleanerMapper storeCleanerMapper;

    public LoginUser current() {
        LoginUser user = UserContext.get();
        if (user == null) {
            throw new BizException(401, "未登录");
        }
        return user;
    }

    public void requireAdmin() {
        LoginUser user = current();
        if (user.getUserType() != LoginUser.USER_TYPE_ADMIN
                && user.getUserType() != LoginUser.USER_TYPE_SUPER_ADMIN) {
            throw new BizException(403, "无权限");
        }
    }

    public void requireSuperAdmin() {
        LoginUser user = current();
        if (user.getUserType() != LoginUser.USER_TYPE_SUPER_ADMIN) {
            throw new BizException(403, "仅超级管理员可操作");
        }
    }

    public void requireCleaner() {
        LoginUser user = current();
        if (user.getUserType() != LoginUser.USER_TYPE_CLEANER
                && user.getUserType() != LoginUser.USER_TYPE_SUPER_ADMIN
                && user.getUserType() != LoginUser.USER_TYPE_ADMIN) {
            throw new BizException(403, "无权限");
        }
    }

    public List<Long> myStoreIds() {
        LoginUser user = current();
        if (user.getUserType() == LoginUser.USER_TYPE_SUPER_ADMIN) {
            return null;
        }
        if (user.getUserType() == LoginUser.USER_TYPE_ADMIN) {
            return storeAdminMapper.selectList(new LambdaQueryWrapper<StoreAdmin>()
                            .eq(StoreAdmin::getUserId, user.getUserId()))
                    .stream().map(StoreAdmin::getStoreId).distinct().collect(Collectors.toList());
        }
        if (user.getUserType() == LoginUser.USER_TYPE_CLEANER) {
            return storeCleanerMapper.selectList(new LambdaQueryWrapper<StoreCleaner>()
                            .eq(StoreCleaner::getUserId, user.getUserId()))
                    .stream().map(StoreCleaner::getStoreId).distinct().collect(Collectors.toList());
        }
        return List.of(-1L);
    }

    public void checkStoreAccess(Long storeId) {
        List<Long> storeIds = myStoreIds();
        if (storeIds != null && !storeIds.contains(storeId)) {
            throw new BizException(403, "无该门店权限");
        }
    }
}
