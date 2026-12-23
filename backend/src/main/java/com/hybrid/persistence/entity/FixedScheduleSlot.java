package com.hybrid.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

/**
 * Recurring weekly training commitment that takes precedence during planning.
 */
@Entity
@Table(name = "fixed_schedule_slots")
public class FixedScheduleSlot extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    public Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public AppUser user;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sport_id", nullable = false)
    public Sport sport;

    @NotNull
    @Min(1)
    @Max(7)
    @Column(name = "day_of_week", nullable = false)
    public Short dayOfWeek;

    @NotNull
    @Min(1)
    @Column(name = "default_duration_min", nullable = false)
    public Short defaultDurationMin;

    @NotNull
    @Min(1)
    @Max(10)
    @Column(name = "default_rpe", nullable = false)
    public Short defaultRpe;

    @NotNull
    @Column(name = "is_active", nullable = false)
    public Boolean isActive;

    protected FixedScheduleSlot() {
    }

    public FixedScheduleSlot(
            AppUser user,
            Sport sport,
            Short dayOfWeek,
            Short defaultDurationMin,
            Short defaultRpe,
            Boolean isActive) {
        this.user = user;
        this.sport = sport;
        this.dayOfWeek = dayOfWeek;
        this.defaultDurationMin = defaultDurationMin;
        this.defaultRpe = defaultRpe;
        this.isActive = isActive;
    }

}
