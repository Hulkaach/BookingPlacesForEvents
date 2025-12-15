package com.eventify.service;

import com.eventify.dto.user.NotificationPreferences;
import com.eventify.entity.NotificationPreferencesEntity;
import com.eventify.entity.User;
import com.eventify.exception.ResourceNotFoundException;
import com.eventify.mapper.NotificationPreferencesMapper;
import com.eventify.repository.NotificationPreferencesRepository;
import com.eventify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationPreferencesRepository preferencesRepository;
    private final UserRepository userRepository;
    private final NotificationPreferencesMapper preferencesMapper;

    @Transactional(readOnly = true)
    public NotificationPreferences getPreferences(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        NotificationPreferencesEntity entity = preferencesRepository.findByUserId(user.getId())
                .orElseGet(() -> createDefaultPreferences(user));

        return preferencesMapper.toDto(entity);
    }

    @Transactional
    public NotificationPreferences updatePreferences(String userEmail, NotificationPreferences request) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        NotificationPreferencesEntity entity = preferencesRepository.findByUserId(user.getId())
                .orElseGet(() -> NotificationPreferencesEntity.builder()
                        .user(user)
                        .build());

        preferencesMapper.updateEntity(request, entity);
        NotificationPreferencesEntity saved = preferencesRepository.save(entity);

        log.info("Notification preferences updated for user: {}", userEmail);
        return preferencesMapper.toDto(saved);
    }

    @Transactional
    public void deletePreferences(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        preferencesRepository.deleteByUserId(user.getId());
        log.info("Notification preferences reset to defaults for user: {}", userEmail);
    }

    private NotificationPreferencesEntity createDefaultPreferences(User user) {
        NotificationPreferencesEntity entity = NotificationPreferencesEntity.builder()
                .user(user)
                .notifyNewEvents(true)
                .notifyUpcoming(true)
                .notifyBeforeHours(24)
                .build();

        return preferencesRepository.save(entity);
    }
}
