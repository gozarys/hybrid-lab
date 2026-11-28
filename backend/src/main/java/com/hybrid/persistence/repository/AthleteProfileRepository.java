package com.hybrid.persistence.repository;

import com.hybrid.persistence.entity.AthleteProfile;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AthleteProfileRepository implements PanacheRepository<AthleteProfile> {
}
