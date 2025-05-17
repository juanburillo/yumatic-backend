package com.yumatic.backend.domain.repository;

import com.yumatic.backend.domain.model.User;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findByEmail(String email);

    User save(User user);

}
