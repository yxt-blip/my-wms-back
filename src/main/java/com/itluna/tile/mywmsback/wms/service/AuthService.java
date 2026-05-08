package com.itluna.tile.mywmsback.wms.service;

import com.itluna.tile.mywmsback.wms.model.User;

public interface AuthService {
    String login(String username, String password);
    void logout(String token);
    User validateTokenAndGetUser(String token);
}
