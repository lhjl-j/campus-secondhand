package com.example.campussecondhand.security;

import com.example.campussecondhand.common.ApiException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 鉴权上下文：从 SecurityContext 读取当前登录用户，作为各 Controller 的统一守卫入口。
 * 未登录抛 401，非管理员抛 403，替代散落在各 Controller 里的手动令牌解析与判断。
 */
public final class AuthContext {

    private AuthContext() {
    }

    /** 当前登录用户；匿名 / 令牌非法时返回 null。 */
    public static LoginUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof LoginUser)) {
            return null;
        }
        return (LoginUser) auth.getPrincipal();
    }

    /** 要求已登录，否则抛 401。 */
    public static LoginUser requireLogin() {
        LoginUser user = currentUser();
        if (user == null) {
            throw new ApiException(401, "未登录或登录已过期");
        }
        return user;
    }

    /** 要求管理员（role=1），否则抛 403。 */
    public static LoginUser requireAdmin() {
        LoginUser user = requireLogin();
        if (!user.isAdmin()) {
            throw new ApiException(403, "权限不足");
        }
        return user;
    }
}
