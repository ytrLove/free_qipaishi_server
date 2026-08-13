package com.qipaishi.common;

public class TenantContext {

    private static final ThreadLocal<Long> HOLDER = new ThreadLocal<>();

    public static void set(Long tenantId) {
        HOLDER.set(tenantId);
    }

    public static Long get() {
        Long tenantId = HOLDER.get();
        return tenantId == null ? 1L : tenantId;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
