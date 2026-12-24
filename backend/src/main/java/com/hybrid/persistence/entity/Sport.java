package com.hybrid.persistence.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Configurable sport catalog entry used to describe training sessions and slots.
 */
@Entity
@Table(name = "sports")
public class Sport extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    public Long id;

    @NotBlank
    @Size(max = 30)
    @Column(name = "code", nullable = false, unique = true, length = 30)
    public String code;

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    public String name;

    @NotNull
    @Min(1)
    @Max(10)
    @Column(name = "typical_rpe", nullable = false)
    public Short typicalRpe;

    @NotNull
    @Min(0)
    @Max(3)
    @Column(name = "cardio_load", nullable = false)
    public Short cardioLoad;

    @NotNull
    @Min(0)
    @Max(3)
    @Column(name = "lower_body_load", nullable = false)
    public Short lowerBodyLoad;

    @NotNull
    @Min(0)
    @Max(3)
    @Column(name = "upper_body_load", nullable = false)
    public Short upperBodyLoad;

    @NotNull
    @Min(0)
    @Max(3)
    @Column(name = "core_load", nullable = false)
    public Short coreLoad;

    @NotNull
    @Min(0)
    @Max(3)
    @Column(name = "neuromuscular_load", nullable = false)
    public Short neuromuscularLoad;

    protected Sport() {
    }

    public Sport(String code, String name) {
        this(code, name, (short) 5, (short) 0, (short) 0, (short) 0, (short) 0, (short) 0);
    }

    public Sport(
            String code,
            String name,
            Short typicalRpe,
            Short cardioLoad,
            Short lowerBodyLoad,
            Short upperBodyLoad,
            Short coreLoad,
            Short neuromuscularLoad) {
        this.code = code;
        this.name = name;
        this.typicalRpe = typicalRpe;
        this.cardioLoad = cardioLoad;
        this.lowerBodyLoad = lowerBodyLoad;
        this.upperBodyLoad = upperBodyLoad;
        this.coreLoad = coreLoad;
        this.neuromuscularLoad = neuromuscularLoad;
    }

}
