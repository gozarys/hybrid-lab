package com.hybrid.persistence.repository;

import com.hybrid.persistence.entity.Sport;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SportRepository implements PanacheRepository<Sport> {
}
