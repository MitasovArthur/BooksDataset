package com.example.books.batch.service;

import com.example.books.model.entity.LocationEntity;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class CacheService {
    private final Map<String, Long> authorCache = new ConcurrentHashMap<>();
    private final Map<String, Long> publisherCache = new ConcurrentHashMap<>();
    private final Map<String, LocationEntity> locationCache = new ConcurrentHashMap<>();

    private final Set<String> existingIsbns = ConcurrentHashMap.newKeySet();
    private final Set<Long> existingUserIds = ConcurrentHashMap.newKeySet();

    public void putAuthor(String name, Long id) {
        authorCache.put(name, id);
    }

    public Long getAuthorId(String name) {
        return authorCache.get(name);
    }

    public void clearAuthors() {
        authorCache.clear();
    }

    public void putPublisher(String name, Long id) {
        publisherCache.put(name, id);
    }

    public Long getPublisherId(String name) {
        return publisherCache.get(name);
    }

    public void clearPublishers() {
        publisherCache.clear();
    }

    public void putLocation(String val, LocationEntity entity) {
        locationCache.put(val, entity);
    }

    public LocationEntity getLocation(String val) {
        return locationCache.get(val);
    }

    public void clearLocations() {
        locationCache.clear();
    }

    public void addIsbn(String isbn) {
        existingIsbns.add(isbn);
    }

    public boolean isbnExists(String isbn) {
        return existingIsbns.contains(isbn);
    }

    public void clearIsbns() {
        existingIsbns.clear();
    }

    public void addUserId(Long id) {
        existingUserIds.add(id);
    }

    public boolean userIdExists(Long id) {
        return existingUserIds.contains(id);
    }

    public void clearUserIds() {
        existingUserIds.clear();
    }

    public void clearAll() {
        clearAuthors();
        clearPublishers();
        clearLocations();
        clearIsbns();
        clearUserIds();
    }
}
