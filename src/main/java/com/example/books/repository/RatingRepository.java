package com.example.books.repository;

import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.RatingEntity;
import com.example.books.model.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RatingRepository extends JpaRepository<RatingEntity, Long> {
    boolean existsByUserAndBook(UserEntity user, BookEntity book);
}
