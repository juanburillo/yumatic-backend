package com.yumatic.backend.infrastructure.mapper;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.infrastructure.primary.dto.*;
import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;

public class UserMapper {

    private UserMapper() {}

    public static User toDomain(RegisterUserRequest dto) {
        return new User(
                null,
                dto.getEmail(),
                dto.getName(),
                dto.getPassword(),
                (byte) 3,
                null,
                false,
                null,
                null,
                null
        );
    }

    public static User toDomain(LoginUserRequest dto) {
        return new User(
                null,
                dto.getEmail(),
                null,
                dto.getPassword(),
                (byte) 3,
                null,
                false,
                null,
                null,
                null
        );
    }

    public static User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getEmail(),
                entity.getName(),
                entity.getPassword(),
                entity.getGenerationTokens(),
                entity.getLastGenerationDate(),
                entity.isPro(),
                entity.getCustomerId(),
                entity.getVerificationToken(),
                entity.getPasswordResetToken(),
                entity.getVerificationTokenExpiresAt(),
                entity.getPasswordResetTokenExpiresAt()
        );
    }

    public static RegisterUserResponse toRegisterDto(User domain) {
        return new RegisterUserResponse(
                domain.getId(),
                domain.getEmail(),
                domain.getName(),
                domain.getPassword()
        );
    }

    public static GetUserResponse toGetDto(User domain) {
        return new GetUserResponse(
                domain.getId(),
                domain.getEmail(),
                domain.getName(),
                domain.isPro(),
                domain.getVerificationToken()
        );
    }

    public static UpdateUserProfileResponse toUpdateDto(User domain) {
        return new UpdateUserProfileResponse(
                domain.getId(),
                domain.getEmail(),
                domain.getName()
        );
    }

    public static UserEntity toEntity(User domain) {
        return new UserEntity(
                domain.getId(),
                domain.getEmail(),
                domain.getName(),
                domain.getPassword(),
                domain.getGenerationTokens(),
                domain.getLastGenerationDate(),
                domain.isPro(),
                domain.getCustomerId(),
                domain.getVerificationToken(),
                domain.getPasswordResetToken(),
                domain.getVerificationTokenExpiresAt(),
                domain.getPasswordResetTokenExpiresAt()
        );
    }

}
