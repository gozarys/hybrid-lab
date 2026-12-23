package com.hybrid.application;

import java.util.Optional;

import com.hybrid.application.exception.DuplicateEmailException;
import com.hybrid.persistence.entity.AppUser;
import com.hybrid.persistence.repository.AppUserRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class AppUserService {

    private static final String EMAIL_UNIQUE_CONSTRAINT = "users_email_key";

    private final AppUserRepository appUserRepository;
    private final EntityManager entityManager;

    public AppUserService(AppUserRepository appUserRepository, EntityManager entityManager) {
        this.appUserRepository = appUserRepository;
        this.entityManager = entityManager;
    }

    @Transactional
    public AppUser create(String email, String displayName) {
        AppUser user = new AppUser(email, displayName);
        try {
            appUserRepository.persist(user);
            entityManager.flush();
        } catch (RuntimeException exception) {
            translateUniqueConstraintViolation(exception);
        }
        return user;
    }

    @Transactional
    public Optional<AppUser> update(Long id, String email, String displayName) {
        return appUserRepository.findByIdOptional(id)
                .map(user -> {
                    user.email = email;
                    user.displayName = displayName;
                    flushOrTranslateDuplicateEmail();
                    return user;
                });
    }

    private void flushOrTranslateDuplicateEmail() {
        try {
            entityManager.flush();
        } catch (RuntimeException exception) {
            translateUniqueConstraintViolation(exception);
        }
    }

    private static void translateUniqueConstraintViolation(RuntimeException exception) {
        if (isUniqueConstraintViolation(exception)) {
            throw new DuplicateEmailException(exception);
        }
        throw exception;
    }

    private static boolean isUniqueConstraintViolation(Throwable throwable) {
        for (Throwable cause = throwable; cause != null; cause = cause.getCause()) {
            if (cause instanceof org.hibernate.exception.ConstraintViolationException violation
                    && "23505".equals(violation.getSQLState())
                    && EMAIL_UNIQUE_CONSTRAINT.equals(violation.getConstraintName())) {
                return true;
            }
        }
        return false;
    }
}
