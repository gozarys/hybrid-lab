package com.hybrid.api.dto;

import com.hybrid.persistence.entity.Sport;

public record SportResponse(
        Long id,
        String code,
        String name,
        Short typicalRpe,
        Short cardioLoad,
        Short lowerBodyLoad,
        Short upperBodyLoad,
        Short coreLoad,
        Short neuromuscularLoad) {

    public static SportResponse from(Sport sport) {
        return new SportResponse(
                sport.id,
                sport.code,
                sport.name,
                sport.typicalRpe,
                sport.cardioLoad,
                sport.lowerBodyLoad,
                sport.upperBodyLoad,
                sport.coreLoad,
                sport.neuromuscularLoad);
    }
}
