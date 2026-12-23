package com.hybrid.persistence.repository;

import java.util.List;
import java.util.Optional;

import com.hybrid.persistence.entity.FixedScheduleSlot;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FixedScheduleSlotRepository implements PanacheRepository<FixedScheduleSlot> {

    public List<FixedScheduleSlot> listByUserId(Long userId) {
        return list("user.id = ?1 order by dayOfWeek, id", userId);
    }

    public List<FixedScheduleSlot> listActiveByUserId(Long userId) {
        return find(
                "select slot from FixedScheduleSlot slot join fetch slot.sport "
                        + "where slot.user.id = ?1 and slot.isActive = true order by slot.dayOfWeek, slot.id",
                userId).list();
    }

    public Optional<FixedScheduleSlot> findByIdAndUserId(Long slotId, Long userId) {
        return find("id = ?1 and user.id = ?2", slotId, userId).firstResultOptional();
    }
}
