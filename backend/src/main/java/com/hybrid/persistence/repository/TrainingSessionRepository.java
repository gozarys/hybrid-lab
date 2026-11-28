package com.hybrid.persistence.repository;

import com.hybrid.persistence.entity.TrainingSession;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TrainingSessionRepository implements PanacheRepository<TrainingSession> {
}
