package com.hybrid.persistence.repository;

import com.hybrid.persistence.entity.FixedScheduleSlot;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FixedScheduleSlotRepository implements PanacheRepository<FixedScheduleSlot> {
}
