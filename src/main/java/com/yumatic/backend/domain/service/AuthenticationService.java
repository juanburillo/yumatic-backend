package com.yumatic.backend.domain.service;

public interface AuthenticationService {

    void authenticate(String email, String password);

}
