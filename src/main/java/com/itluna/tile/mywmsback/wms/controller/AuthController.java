package com.itluna.tile.mywmsback.wms.controller;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.itluna.tile.mywmsback.wms.dto.ApiResponse;
import com.itluna.tile.mywmsback.wms.model.User;
import com.itluna.tile.mywmsback.wms.service.AuthService;
import com.itluna.tile.mywmsback.wms.util.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> req) {
        String username = req.get("username");
        String password = req.get("password");
        if (username == null || password == null) {
            return ApiResponse.error(400, "username and password required");
        }
        String jwt = authService.login(username, password);
//        if (jwt == null) return ApiResponse.error(401, "invalid credentials");
        DecodedJWT dec = JwtUtil.verifyToken(jwt);
        LocalDateTime exp = null;
        if (dec != null && dec.getExpiresAt() != null) {
            exp = LocalDateTime.ofInstant(Instant.ofEpochMilli(dec.getExpiresAt().getTime()), ZoneId.systemDefault());
        }
        User u = authService.validateTokenAndGetUser(jwt);
        Map<String,Object> data = new HashMap<>();
        data.put("token", jwt);
        data.put("expiresAt", exp);
        data.put("user", u);
        return ApiResponse.ok(data);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader(value = "Authorization", required = false) String auth,
                                    @RequestHeader(value = "X-Auth-Token", required = false) String alt) {
        String token = null;
        if (auth != null && auth.startsWith("Bearer ")) token = auth.substring(7);
        if ((token == null || token.isBlank()) && alt != null) token = alt;
        if (token == null) return ApiResponse.error(400, "token required");
        authService.logout(token);
        return ApiResponse.ok(null);
    }
}
