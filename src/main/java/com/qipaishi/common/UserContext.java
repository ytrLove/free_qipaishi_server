package com.qipaishi.common;

public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long userId() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "未登录");
        }
        return user.getUserId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
