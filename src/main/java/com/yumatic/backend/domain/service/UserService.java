package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.model.User;

public interface UserService {

    User register(User user);

    String login(User user);

    User getCurrentUser();

    void deleteCurrentUser(String password);

}
