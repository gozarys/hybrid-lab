package org.acme;

import java.time.LocalDate;
import java.util.UUID;

import org.acme.enums.WeeklyPlanStatus;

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

@Entity
@Table(
        name = "weekly_plans",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_weekly_plans_user_week",
                columnNames = {"user_id", "week_start_date"}))
public class WeeklyPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @NotNull
    @Column(name = "week_start_date", nullable = false)
    private LocalDate weekStartDate;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private WeeklyPlanStatus status;

    @Min(1)
    @Max(5)
    @Column(name = "fatigue_level")
    private Short fatigueLevel;

    @Column(name = "adaptation_note", columnDefinition = "TEXT")
    private String adaptationNote;

    protected WeeklyPlan() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public LocalDate getWeekStartDate() {
        return weekStartDate;
    }

    public void setWeekStartDate(LocalDate weekStartDate) {
        this.weekStartDate = weekStartDate;
    }

    public WeeklyPlanStatus getStatus() {
        return status;
    }

    public void setStatus(WeeklyPlanStatus status) {
        this.status = status;
    }

    public Short getFatigueLevel() {
        return fatigueLevel;
    }

    public void setFatigueLevel(Short fatigueLevel) {
        this.fatigueLevel = fatigueLevel;
    }

    public String getAdaptationNote() {
        return adaptationNote;
    }

    public void setAdaptationNote(String adaptationNote) {
        this.adaptationNote = adaptationNote;
    }
}
