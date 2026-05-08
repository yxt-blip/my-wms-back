package com.itluna.tile.mywmsback.wms.util;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;

import java.time.Instant;
import java.util.Date;

public class JwtUtil {

    // TODO: 把 secret 和过期时间放到 application.properties
    private static final String SECRET = "change_this_secret_for_prod";
    private static final Algorithm ALG = Algorithm.HMAC256(SECRET);
    private static final JWTVerifier VERIFIER = JWT.require(ALG).build();

    public static String generateToken(Long userId, String username, long expireSeconds) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(expireSeconds)))
                .withClaim("uid", userId)
                .withClaim("uname", username)
                .sign(ALG);
    }

    public static DecodedJWT verifyToken(String token) {
        try {
            return VERIFIER.verify(token);
        } catch (JWTVerificationException ex) {
            return null;
        }
    }
}
