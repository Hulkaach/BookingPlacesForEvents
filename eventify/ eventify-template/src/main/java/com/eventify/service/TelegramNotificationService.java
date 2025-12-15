package com.eventify.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramNotificationService {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${telegram.bot.token}")
    private String botToken;

    /**
     * Отправляет сообщение в Telegram
     */
    public void sendMessage(Long chatId, String text) {
        try {
            String url = String.format("https://api.telegram.org/bot%s/sendMessage", botToken);

            Map<String, Object> request = new HashMap<>();
            request.put("chat_id", chatId);
            request.put("text", text);
            request.put("parse_mode", "HTML");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                log.error("Failed to send Telegram message: {}", response.getBody());
            }

        } catch (Exception e) {
            log.error("Error sending Telegram message to chatId {}: {}", chatId, e.getMessage());
        }
    }

    /**
     * Отправляет уведомление о новом мероприятии
     */
    public void sendNewEventNotification(Long chatId, String eventTitle, String eventDate) {
        String message = String.format(
                "🎉 <b>Новое мероприятие!</b>\n\n" +
                        "<b>%s</b>\n" +
                        "📅 %s\n\n" +
                        "Забронируйте билеты прямо сейчас!",
                eventTitle, eventDate
        );

        sendMessage(chatId, message);
    }

    /**
     * Отправляет напоминание о мероприятии
     */
    public void sendEventReminder(Long chatId, String eventTitle, String eventDate, int hoursBefore) {
        String message = String.format(
                "⏰ <b>Напоминание</b>\n\n" +
                        "<b>%s</b>\n" +
                        "📅 %s\n" +
                        "⏳ До начала осталось %d часов\n\n" +
                        "Не забудьте посетить мероприятие!",
                eventTitle, eventDate, hoursBefore
        );

        sendMessage(chatId, message);
    }

    /**
     * Отправляет подтверждение бронирования
     */
    public void sendBookingConfirmation(Long chatId, String eventTitle, int ticketCount) {
        String message = String.format(
                "✅ <b>Бронирование подтверждено!</b>\n\n" +
                        "<b>%s</b>\n" +
                        "🎫 Количество билетов: %d\n\n" +
                        "Ждем вас на мероприятии!",
                eventTitle, ticketCount
        );

        sendMessage(chatId, message);
    }
}
