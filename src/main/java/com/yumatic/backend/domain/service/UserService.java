package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.model.User;

public interface UserService {

    User register(User user);

    String login(User user); // TODO check if return type is correct.

}
