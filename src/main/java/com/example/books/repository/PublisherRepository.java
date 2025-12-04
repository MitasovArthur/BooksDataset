package com.example.books.repository;

import com.example.books.model.entity.PublisherEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PublisherRepository extends JpaRepository<PublisherEntity, Long> {
    Optional<PublisherEntity> findByPublisherName(String publisherName);
}
