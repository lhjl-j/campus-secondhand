package com.example.campussecondhand.security;

/**
 * 当前登录用户主体，由 JwtAuthFilter 解析令牌后写入 SecurityContext，
 * Controller 通过 AuthContext 统一获取，不再各自解析令牌。
 */
public class LoginUser {

    private final Long userId;
    private final String username;
    private final Integer role;

    public LoginUser(Long userId, String username, Integer role) {
        this.userId = userId;
        this.username = username;
        this.role = role == null ? 0 : role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public Integer getRole() {
        return role;
    }

    public boolean isAdmin() {
        return role != null && role == 1;
    }
}
