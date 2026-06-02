package com.huice.test.service;

import com.huice.test.entity.User;

import java.util.List;

public interface UserService {
    User getById(Long id);

    List<User> listAll(int page, int size);

    User create(String username, String email, String password);

    void delete(Long id);
}
