package com.example.books.batch.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class CleanupService {

    @PersistenceContext private EntityManager entityManager;

    @Transactional
    public void cleanupDatabase() {
        log.info("Disabling foreign key checks...");
        entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 0").executeUpdate();

        log.info("Truncating ratings...");
        entityManager.createNativeQuery("TRUNCATE TABLE ratings").executeUpdate();

        log.info("Truncating author_books...");
        entityManager.createNativeQuery("TRUNCATE TABLE author_books").executeUpdate();

        log.info("Truncating user_location_tags...");
        entityManager.createNativeQuery("TRUNCATE TABLE user_location_tags").executeUpdate();

        log.info("Truncating books...");
        entityManager.createNativeQuery("TRUNCATE TABLE books").executeUpdate();

        log.info("Truncating users...");
        entityManager.createNativeQuery("TRUNCATE TABLE users").executeUpdate();

        log.info("Truncating authors...");
        entityManager.createNativeQuery("TRUNCATE TABLE authors").executeUpdate();

        log.info("Truncating publishers...");
        entityManager.createNativeQuery("TRUNCATE TABLE publishers").executeUpdate();

        log.info("Truncating locations...");
        entityManager.createNativeQuery("TRUNCATE TABLE locations").executeUpdate();

        log.info("Enabling foreign key checks...");
        entityManager.createNativeQuery("SET FOREIGN_KEY_CHECKS = 1").executeUpdate();

        log.info("Database cleanup completed");
    }
}
