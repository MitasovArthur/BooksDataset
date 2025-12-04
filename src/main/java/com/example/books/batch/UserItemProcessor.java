package com.example.books.batch;

import com.example.books.batch.dto.UserCsvDto;
import com.example.books.model.entity.LocationEntity;
import com.example.books.model.entity.UserEntity;
import com.example.books.service.LocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserItemProcessor implements ItemProcessor<UserCsvDto, UserEntity> {

    private final LocationService locationService;

    @Override
    public UserEntity process(UserCsvDto item) throws Exception {
        UserEntity user = new UserEntity();

        try {
            user.setUserId(Long.parseLong(item.getUserId()));
        } catch (NumberFormatException e) {
            return null;
        }

        if (item.getAge() != null && !item.getAge().equals("NULL")) {
            try {
                String ageClean = item.getAge().replace("\"", "");
                user.setUserAge(Long.parseLong(ageClean));
            } catch (NumberFormatException e) {
                user.setUserAge(null);
            }
        }

        if (item.getLocation() != null) {
            String cleanLoc = item.getLocation().replace("\"", "");
            String[] parts = cleanLoc.split(",");

            for (String part : parts) {
                String cleanPart = part.trim().toLowerCase();
                if (cleanPart.length() > 2 && !cleanPart.equals("n/a")) {
                    LocationEntity location = locationService.findOrCreateEntity(cleanPart);
                    user.getLocationTags().add(location);
                }
            }
        }

        return user;
    }
}
