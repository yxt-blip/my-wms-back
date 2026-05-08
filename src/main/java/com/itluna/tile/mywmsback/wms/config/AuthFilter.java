package com.itluna.tile.mywmsback.wms.config;

import com.itluna.tile.mywmsback.wms.model.User;
import com.itluna.tile.mywmsback.wms.service.AuthService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class AuthFilter implements Filter {

    private final AuthService authService;

    public AuthFilter(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException { }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse res = (HttpServletResponse) servletResponse;
        String auth = req.getHeader("Authorization");
        String alt = req.getHeader("X-Auth-Token");
        String token = null;
        if (auth != null && auth.startsWith("Bearer ")) token = auth.substring(7);
        if ((token == null || token.isBlank()) && alt != null) token = alt;
        if (token != null && !token.isBlank()) {
            User u = authService.validateTokenAndGetUser(token);
            if (u != null) {
                req.setAttribute("currentUserId", u.getId());
                req.setAttribute("currentUsername", u.getUsername());
            }
        }
        filterChain.doFilter(servletRequest, servletResponse);
    }

    @Override
    public void destroy() { }
}
