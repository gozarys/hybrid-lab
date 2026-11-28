package org.acme;

import java.time.LocalDate;
import java.util.UUID;

import org.acme.enums.SessionSource;
import org.acme.enums.SessionStatus;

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

@Entity
@Table(name = "training_sessions")
public class TrainingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "weekly_plan_id", nullable = false)
    private WeeklyPlan weeklyPlan;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sport_id", nullable = false)
    private Sport sport;

    @NotNull
    @Column(name = "scheduled_date", nullable = false)
    private LocalDate scheduledDate;

    @Size(max = 40)
    @Column(name = "session_type", length = 40)
    private String sessionType;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false, length = 20)
    private SessionSource source;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SessionStatus status;

    @NotNull
    @Min(1)
    @Column(name = "planned_duration_min", nullable = false)
    private Short plannedDurationMin;

    @NotNull
    @Min(1)
    @Max(10)
    @Column(name = "planned_rpe", nullable = false)
    private Short plannedRpe;

    @Min(1)
    @Column(name = "actual_duration_min")
    private Short actualDurationMin;

    @Min(1)
    @Max(10)
    @Column(name = "actual_rpe")
    private Short actualRpe;

    protected TrainingSession() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public WeeklyPlan getWeeklyPlan() {
        return weeklyPlan;
    }

    public void setWeeklyPlan(WeeklyPlan weeklyPlan) {
        this.weeklyPlan = weeklyPlan;
    }

    public Sport getSport() {
        return sport;
    }

    public void setSport(Sport sport) {
        this.sport = sport;
    }

    public LocalDate getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public String getSessionType() {
        return sessionType;
    }

    public void setSessionType(String sessionType) {
        this.sessionType = sessionType;
    }

    public SessionSource getSource() {
        return source;
    }

    public void setSource(SessionSource source) {
        this.source = source;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public Short getPlannedDurationMin() {
        return plannedDurationMin;
    }

    public void setPlannedDurationMin(Short plannedDurationMin) {
        this.plannedDurationMin = plannedDurationMin;
    }

    public Short getPlannedRpe() {
        return plannedRpe;
    }

    public void setPlannedRpe(Short plannedRpe) {
        this.plannedRpe = plannedRpe;
    }

    public Short getActualDurationMin() {
        return actualDurationMin;
    }

    public void setActualDurationMin(Short actualDurationMin) {
        this.actualDurationMin = actualDurationMin;
    }

    public Short getActualRpe() {
        return actualRpe;
    }

    public void setActualRpe(Short actualRpe) {
        this.actualRpe = actualRpe;
    }
}
