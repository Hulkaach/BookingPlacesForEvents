package com.eventify.scheduler;

import com.eventify.entity.Event;
import com.eventify.entity.TelegramLink;
import com.eventify.repository.EventRepository;
import com.eventify.repository.TelegramLinkRepository;
import com.eventify.service.TelegramNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationScheduler {

    private final EventRepository eventRepository;
    private final TelegramLinkRepository telegramLinkRepository;
    private final TelegramNotificationService telegramNotificationService;

    @Value("${app.notifications.telegram.event-reminder-hours:24}")
    private int reminderHours;

    /**
     * Отправляет уведомления о новых мероприятиях
     * Выполняется каждый час
     */
    @Scheduled(cron = "0 0 * * * *") // Каждый час
    @Transactional(readOnly = true)
    public void sendNewEventNotifications() {
        // Находим мероприятия, созданные за последний час
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<Event> newEvents = eventRepository.findByDateTimeBetween(oneHourAgo, LocalDateTime.now());

        if (newEvents.isEmpty()) {
            return;
        }

        // Находим всех пользователей с привязанным Telegram и подпиской на новые мероприятия
        List<TelegramLink> activeLinks = telegramLinkRepository.findAll().stream()
                .filter(TelegramLink::getIsActive)
                .filter(link -> link.getTelegramChatId() != null)
                .toList();

        for (Event event : newEvents) {
            String eventDate = event.getDateTime()
                    .format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));

            for (TelegramLink link : activeLinks) {
                // Проверяем настройки уведомлений пользователя
                // Здесь нужно добавить логику проверки notification_preferences

                telegramNotificationService.sendNewEventNotification(
                        link.getTelegramChatId(),
                        event.getTitle(),
                        eventDate
                );
            }
        }

        log.info("Sent new event notifications for {} events to {} users",
                newEvents.size(), activeLinks.size());
    }

    /**
     * Отправляет напоминания о предстоящих мероприятиях
     * Выполняется каждый час
     */
    @Scheduled(cron = "0 0 * * * *") // Каждый час
    @Transactional(readOnly = true)
    public void sendEventReminders() {
        LocalDateTime reminderTime = LocalDateTime.now().plusHours(reminderHours);

        // Находим мероприятия, которые начнутся через reminderHours
        List<Event> upcomingEvents = eventRepository.findByDateTimeBetween(
                reminderTime.minusHours(1),
                reminderTime
        );

        if (upcomingEvents.isEmpty()) {
            return;
        }

        // Здесь нужно найти пользователей с бронированиями на эти мероприятия
        // и отправить им напоминания

        log.info("Found {} events starting in {} hours", upcomingEvents.size(), reminderHours);
    }
}
