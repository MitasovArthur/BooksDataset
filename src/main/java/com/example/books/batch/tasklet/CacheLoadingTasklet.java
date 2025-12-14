package com.example.books.batch.tasklet;

import com.example.books.batch.service.CacheService;
import com.example.books.model.entity.LocationEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.jdbc.core.JdbcTemplate;

@Slf4j
@RequiredArgsConstructor
public class CacheLoadingTasklet implements Tasklet {

    private final JdbcTemplate jdbcTemplate;
    private final CacheService cacheService;
    private final String type;

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) {
        log.info("Loading cache for: {}", type);

        switch (type) {
            case "AUTHORS":
                cacheService.clearAuthors();
                jdbcTemplate.query(
                        "SELECT author_id, author_name FROM authors",
                        rs -> {
                            cacheService.putAuthor(
                                    rs.getString("author_name"), rs.getLong("author_id"));
                        });
                break;
            case "PUBLISHERS":
                cacheService.clearPublishers();
                jdbcTemplate.query(
                        "SELECT publisher_id, publisher_name FROM publishers",
                        rs -> {
                            cacheService.putPublisher(
                                    rs.getString("publisher_name"), rs.getLong("publisher_id"));
                        });
                break;
            case "LOCATIONS":
                cacheService.clearLocations();

                jdbcTemplate.query(
                        "SELECT location_id, val FROM locations",
                        rs -> {
                            LocationEntity loc = new LocationEntity();
                            loc.setLocationId(rs.getLong("location_id"));
                            loc.setValue(rs.getString("val"));
                            cacheService.putLocation(rs.getString("val"), loc);
                        });
                break;
            case "ISBNS":
                cacheService.clearIsbns();
                jdbcTemplate.query(
                        "SELECT isbn FROM books",
                        rs -> {
                            cacheService.addIsbn(rs.getString("isbn"));
                        });
                break;
            case "USERS":
                cacheService.clearUserIds();
                jdbcTemplate.query(
                        "SELECT user_id FROM users",
                        rs -> {
                            cacheService.addUserId(rs.getLong("user_id"));
                        });
                break;
        }
        log.info("Cache loaded for {}.", type);
        return RepeatStatus.FINISHED;
    }
}
