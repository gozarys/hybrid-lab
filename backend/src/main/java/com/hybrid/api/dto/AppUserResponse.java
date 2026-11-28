package com.hybrid.api.dto;

import java.time.Instant;

import com.hybrid.persistence.entity.AppUser;

public record AppUserResponse(Long id, String email, String displayName, Instant createdAt) {

    public static AppUserResponse from(AppUser user) {
        return new AppUserResponse(user.id, user.email, user.displayName, user.createdAt);
    }
}
