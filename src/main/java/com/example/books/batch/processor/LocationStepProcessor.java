package com.example.books.batch.processor;

import com.example.books.batch.dto.UserCsvDto;
import com.example.books.batch.util.BatchStringUtil;
import com.example.books.model.entity.LocationEntity;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class LocationStepProcessor implements ItemProcessor<UserCsvDto, LocationEntity> {

    private final Set<String> seenLocations = ConcurrentHashMap.newKeySet();

    @Override
    public LocationEntity process(UserCsvDto item) {
        String locRaw = BatchStringUtil.clean(item.getLocation());
        if (locRaw.isEmpty()) return null;

        String[] parts = locRaw.split(",");

        for (String part : parts) {
            String cleanPart = part.trim().toLowerCase();

            if (cleanPart.length() < 3) continue;

            if (cleanPart.length() > 255) {
                cleanPart = cleanPart.substring(0, 255);
            }

            if (!seenLocations.add(cleanPart)) {
                continue;
            }

            LocationEntity location = new LocationEntity();
            location.setValue(cleanPart);
            return location;
        }

        return null;
    }
}
