package com.itluna.tile.mywmsback.wms.service.impl;

import com.itluna.tile.mywmsback.wms.model.User;
import com.itluna.tile.mywmsback.wms.repo.UserMapper;
import com.itluna.tile.mywmsback.wms.service.AuthService;
import com.itluna.tile.mywmsback.wms.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;

    // token 有效期（秒）
    private static final long TOKEN_EXPIRE_SECONDS = 60 * 60 * 8; // 8 hours

    // BCrypt encoder
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public String login(String username, String password) {
        User u = userMapper.findByUsername(username);
        if (u == null) return null;
        if (u.getEnabled() == null || !u.getEnabled()) return null;

        String stored = u.getPasswordHash();
        boolean ok = false;
        try {
            if (stored != null && stored.startsWith("$2")) {
                // stored is bcrypt hash
                ok = passwordEncoder.matches(password, stored);
            } else {
                // stored is plaintext (dev) - compare directly
                if (stored != null && stored.equals(password)) {
                    ok = true;
                    // rehash and persist
                    String newHash = passwordEncoder.encode(password);
                    u.setPasswordHash(newHash);
                    userMapper.updateById(u);
                }
            }
        } catch (Throwable ex) {
            // as a fallback, try direct equals
            ok = password.equals(stored);
        }
        if (!ok) return null;

        String jwt = JwtUtil.generateToken(u.getId(), u.getUsername(), TOKEN_EXPIRE_SECONDS);
        return jwt;
    }

    @Override
    public void logout(String token) {
        // JWT 无状态，不做处理（可扩展黑名单）
    }

    @Override
    public User validateTokenAndGetUser(String token) {
        if (token == null || token.isBlank()) return null;
        var dec = JwtUtil.verifyToken(token);
        if (dec == null) return null;
        Long uid = dec.getClaim("uid").asLong();
        if (uid == null) return null;
        return userMapper.selectById(uid);
    }
}
