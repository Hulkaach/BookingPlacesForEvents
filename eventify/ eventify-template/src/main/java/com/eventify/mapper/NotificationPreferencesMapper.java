package com.eventify.mapper;

import com.eventify.dto.user.NotificationPreferences;
import com.eventify.entity.NotificationPreferencesEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface NotificationPreferencesMapper {

    @Mapping(source = "user.id", target = "userId")
    NotificationPreferences toDto(NotificationPreferencesEntity entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(NotificationPreferences dto, @org.mapstruct.MappingTarget NotificationPreferencesEntity entity);
}
