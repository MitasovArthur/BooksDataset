package com.example.books.batch.processor;

import com.example.books.batch.dto.UserCsvDto;
import com.example.books.batch.service.CacheService;
import com.example.books.batch.util.BatchStringUtil;
import com.example.books.model.entity.LocationEntity;
import com.example.books.model.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserWithLocationProcessor implements ItemProcessor<UserCsvDto, UserEntity> {

    private final CacheService cacheService;

    @Override
    public UserEntity process(UserCsvDto item) {
        UserEntity user = new UserEntity();
        try {
            user.setUserId(Long.parseLong(BatchStringUtil.clean(item.getUserId())));
        } catch (Exception e) {
            return null;
        }

        try {
            String age = BatchStringUtil.clean(item.getAge());
            user.setUserAge(age.isEmpty() ? null : Long.parseLong(age));
        } catch (Exception e) {
            user.setUserAge(null);
        }

        String locRaw = BatchStringUtil.clean(item.getLocation());
        if (!locRaw.isEmpty()) {
            String[] parts = locRaw.split(",");
            for (String part : parts) {
                String cleanPart = part.trim().toLowerCase();
                if (cleanPart.length() < 3) continue;
                if (cleanPart.length() > 255) cleanPart = cleanPart.substring(0, 255);

                LocationEntity loc = cacheService.getLocation(cleanPart);
                if (loc != null) {
                    user.getLocationTags().add(loc);
                }
            }
        }
        return user;
    }
}
