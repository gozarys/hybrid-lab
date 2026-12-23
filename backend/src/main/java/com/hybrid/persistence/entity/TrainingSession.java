package com.hybrid.persistence.entity;

import java.time.LocalDate;

import com.hybrid.domain.enums.SessionSource;
import com.hybrid.domain.enums.SessionStatus;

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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

/**
 * Planned or completed training session within a weekly plan.
 */
@Entity
@Table(name = "training_sessions")
public class TrainingSession extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    public Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "weekly_plan_id", nullable = false)
    public WeeklyPlan weeklyPlan;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sport_id", nullable = false)
    public Sport sport;

    @NotNull
    @Column(name = "scheduled_date", nullable = false)
    public LocalDate scheduledDate;

    @Size(max = 40)
    @Column(name = "session_type", length = 40)
    public String sessionType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    public SessionSource source;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    public SessionStatus status;

    @NotNull
    @Min(1)
    @Column(name = "planned_duration_min", nullable = false)
    public Short plannedDurationMin;

    @NotNull
    @Min(1)
    @Max(10)
    @Column(name = "planned_rpe", nullable = false)
    public Short plannedRpe;

    @Min(1)
    @Column(name = "actual_duration_min")
    public Short actualDurationMin;

    @Min(1)
    @Max(10)
    @Column(name = "actual_rpe")
    public Short actualRpe;

    protected TrainingSession() {
    }

    public TrainingSession(
            WeeklyPlan weeklyPlan,
            Sport sport,
            LocalDate scheduledDate,
            String sessionType,
            SessionSource source,
            SessionStatus status,
            Short plannedDurationMin,
            Short plannedRpe,
            Short actualDurationMin,
            Short actualRpe) {
        this.weeklyPlan = weeklyPlan;
        this.sport = sport;
        this.scheduledDate = scheduledDate;
        this.sessionType = sessionType;
        this.source = source;
        this.status = status;
        this.plannedDurationMin = plannedDurationMin;
        this.plannedRpe = plannedRpe;
        this.actualDurationMin = actualDurationMin;
        this.actualRpe = actualRpe;
    }

}
