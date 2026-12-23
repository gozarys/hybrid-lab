package com.hybrid.api.dto;

import com.hybrid.domain.enums.ExperienceLevel;
import com.hybrid.persistence.entity.AthleteProfile;

public record AthleteProfileResponse(
        Long userId,
        ExperienceLevel experienceLevel,
        String primaryGoal,
        Short availableDaysMask) {

    public static AthleteProfileResponse from(AthleteProfile profile) {
        return new AthleteProfileResponse(
                profile.user.id,
                profile.experienceLevel,
                profile.primaryGoal,
                profile.availableDaysMask);
    }
}
