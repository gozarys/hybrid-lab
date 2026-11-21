package org.acme;

import java.util.UUID;

import org.acme.enums.ExperienceLevel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "athlete_profiles")
public class AthleteProfile {

    @Id
    @Column(name = "user_id", nullable = false)
    private UUID id;

    @NotNull
    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", nullable = false, length = 20)
    private ExperienceLevel experienceLevel;

    @Size(max = 50)
    @Column(name = "primary_goal", length = 50)
    private String primaryGoal;

    @NotNull
    @Min(0)
    @Max(127)
    @Column(name = "available_days_mask", nullable = false)
    private Short availableDaysMask;

    protected AthleteProfile() {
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

    public ExperienceLevel getExperienceLevel() {
        return experienceLevel;
    }

    public void setExperienceLevel(ExperienceLevel experienceLevel) {
        this.experienceLevel = experienceLevel;
    }

    public String getPrimaryGoal() {
        return primaryGoal;
    }

    public void setPrimaryGoal(String primaryGoal) {
        this.primaryGoal = primaryGoal;
    }

    public Short getAvailableDaysMask() {
        return availableDaysMask;
    }

    public void setAvailableDaysMask(Short availableDaysMask) {
        this.availableDaysMask = availableDaysMask;
    }
}
