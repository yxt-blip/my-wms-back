package com.itluna.tile.mywmsback.tools;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BcryptGen {
    public static void main(String[] args) {
        BCryptPasswordEncoder enc = new BCryptPasswordEncoder();
        String pwd = args.length > 0 ? args[0] : "admin123";
        String hash = enc.encode(pwd);
        System.out.println(hash);
    }
}
