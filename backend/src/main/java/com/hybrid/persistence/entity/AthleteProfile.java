package com.hybrid.persistence.entity;


import com.hybrid.domain.enums.ExperienceLevel;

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
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

/**
 * Athlete-specific preferences and training availability for one application user.
 */
@Entity
@Table(name = "athlete_profiles")
public class AthleteProfile extends PanacheEntityBase {

    @Id
    @Column(name = "user_id", nullable = false)
    public Long id;

    @NotNull
    @MapsId
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    public AppUser user;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", nullable = false, length = 20)
    public ExperienceLevel experienceLevel;

    @Size(max = 50)
    @Column(name = "primary_goal", length = 50)
    public String primaryGoal;

    @NotNull
    @Min(0)
    @Max(127)
    @Column(name = "available_days_mask", nullable = false)
    public Short availableDaysMask;

    protected AthleteProfile() {
    }

    public AthleteProfile(
            AppUser user,
            ExperienceLevel experienceLevel,
            String primaryGoal,
            Short availableDaysMask) {
        this.user = user;
        this.experienceLevel = experienceLevel;
        this.primaryGoal = primaryGoal;
        this.availableDaysMask = availableDaysMask;
    }

}
