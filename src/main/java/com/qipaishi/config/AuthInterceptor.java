package com.qipaishi.config;

import com.qipaishi.common.JwtUtil;
import com.qipaishi.common.LoginUser;
import com.qipaishi.common.TenantContext;
import com.qipaishi.common.UnauthorizedException;
import com.qipaishi.common.UserContext;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    public static final String DEMO_TOKEN = "test1";

    private static final Set<String> WHITE_LIST = Set.of(
            "/member/auth/login",
            "/member/auth/weixin-mini-app-login",
            "/member/index/getSysInfo",
            "/mock/",
            "/upload/",
            "/error"
    );

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {
            return true;
        }

        String tenantIdHeader = request.getHeader("tenant-id");
        Long tenantId = null;
        if (StringUtils.hasText(tenantIdHeader)) {
            try {
                tenantId = Long.parseLong(tenantIdHeader.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        if (tenantId == null) {
            tenantId = 1L;
        }
        TenantContext.set(tenantId);

        String uri = request.getRequestURI();
        for (String white : WHITE_LIST) {
            if (uri.contains(white)) {
                return true;
            }
        }

        String auth = request.getHeader("Authorization");
        if (!StringUtils.hasText(auth) || !auth.startsWith("Bearer ")) {
            throw new UnauthorizedException("未登录");
        }
        String token = auth.substring(7).trim();

        if (DEMO_TOKEN.equals(token)) {
            UserContext.set(new LoginUser(1L, tenantId, LoginUser.USER_TYPE_SUPER_ADMIN));
            return true;
        }

        try {
            Claims claims = jwtUtil.parse(token);
            Long userId = Long.parseLong(claims.getSubject());
            Long tokenTenantId = claims.get("tenantId", Long.class);
            Integer userType = claims.get("userType", Integer.class);
            if (userType == null) {
                userType = LoginUser.USER_TYPE_NORMAL;
            }
            UserContext.set(new LoginUser(userId, tokenTenantId == null ? tenantId : tokenTenantId, userType));
            return true;
        } catch (Exception e) {
            throw new UnauthorizedException("登录已过期，请重新登录");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
        TenantContext.clear();
    }
}
