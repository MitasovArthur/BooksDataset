package com.example.books.repository;

import com.example.books.model.entity.LocationEntity;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends JpaRepository<LocationEntity, Long> {
    Optional<LocationEntity> findByValue(String value);

    boolean existsByValue(String value);

    List<LocationEntity> findAllByValueIn(Set<String> values);
}
