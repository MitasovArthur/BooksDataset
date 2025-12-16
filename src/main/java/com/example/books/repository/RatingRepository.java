package com.example.books.repository;

import com.example.books.model.entity.BookEntity;
import com.example.books.model.entity.RatingEntity;
import com.example.books.model.entity.UserEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RatingRepository extends JpaRepository<RatingEntity, Long> {
    boolean existsByUserAndBook(UserEntity user, BookEntity book);

    boolean existsByUser_UserIdAndBook_Isbn(Long userId, String isbn);

    List<RatingEntity> findAllByBook_Isbn(String isbn);

    List<RatingEntity> findAllByUser_UserId(Long userId);
}
