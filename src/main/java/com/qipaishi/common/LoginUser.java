package com.qipaishi.common;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginUser {

    public static final int USER_TYPE_NORMAL = 11;
    public static final int USER_TYPE_ADMIN = 12;
    public static final int USER_TYPE_SUPER_ADMIN = 13;
    public static final int USER_TYPE_CLEANER = 14;

    private Long userId;
    private Long tenantId;
    private Integer userType;
}
