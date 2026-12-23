package com.hybrid.api.dto;

import com.hybrid.domain.enums.SessionStatus;

import jakarta.validation.constraints.NotNull;

public record SessionStatusRequest(@NotNull SessionStatus status) {
}
