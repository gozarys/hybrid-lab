package com.hybrid.api.dto;

import com.hybrid.persistence.entity.FixedScheduleSlot;

public record FixedScheduleSlotResponse(
        Long id,
        Long userId,
        Long sportId,
        Short dayOfWeek,
        Short defaultDurationMin,
        Short defaultRpe,
        Boolean isActive) {

    public static FixedScheduleSlotResponse from(FixedScheduleSlot slot) {
        return new FixedScheduleSlotResponse(
                slot.id,
                slot.user.id,
                slot.sport.id,
                slot.dayOfWeek,
                slot.defaultDurationMin,
                slot.defaultRpe,
                slot.isActive);
    }
}
