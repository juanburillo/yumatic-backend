package com.yumatic.backend.infrastructure.security.service;

import com.yumatic.backend.domain.service.TokenGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenGeneratorServiceImpl implements TokenGeneratorService {

    private final JwtService jwtService;

    @Override
    public String generateToken(String subject) {
        return jwtService.generateToken(subject);
    }

}
