package com.gabriel.service;

import com.gabriel.entity.User;

public interface AuthService {
    User login(String email, String password);
    User register(User user);
}
