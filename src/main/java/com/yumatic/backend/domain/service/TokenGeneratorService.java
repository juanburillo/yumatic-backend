package com.yumatic.backend.domain.service;

public interface TokenGeneratorService {

    String generateToken(String subject);

}
