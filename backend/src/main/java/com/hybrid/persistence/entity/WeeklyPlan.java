package com.hybrid.persistence.entity;

import java.time.LocalDate;

import com.hybrid.domain.enums.WeeklyPlanStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

/**
 * Training plan for one user and the week beginning on {@code weekStartDate}.
 */
@Entity
@Table(
        name = "weekly_plans",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_weekly_plans_user_week",
                columnNames = {"user_id", "week_start_date"}))
public class WeeklyPlan extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    public Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public AppUser user;

    @NotNull
    @Column(name = "week_start_date", nullable = false)
    public LocalDate weekStartDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    public WeeklyPlanStatus status;

    @Min(1)
    @Max(5)
    @Column(name = "fatigue_level")
    public Short fatigueLevel;

    @Column(name = "adaptation_note", columnDefinition = "TEXT")
    public String adaptationNote;

    protected WeeklyPlan() {
    }

    public WeeklyPlan(
            AppUser user,
            LocalDate weekStartDate,
            WeeklyPlanStatus status,
            Short fatigueLevel,
            String adaptationNote) {
        this.user = user;
        this.weekStartDate = weekStartDate;
        this.status = status;
        this.fatigueLevel = fatigueLevel;
        this.adaptationNote = adaptationNote;
    }

}
