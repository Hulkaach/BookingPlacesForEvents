package com.eventify.service;

import com.eventify.entity.TelegramLink;
import com.eventify.entity.User;
import com.eventify.exception.BusinessException;
import com.eventify.exception.ResourceNotFoundException;
import com.eventify.repository.TelegramLinkRepository;
import com.eventify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramLinkService {

    private final TelegramLinkRepository telegramLinkRepository;
    private final UserRepository userRepository;
    private final SecureRandom random = new SecureRandom();

    /**
     * Генерирует код для привязки Telegram
     */
    @Transactional
    public String generateLinkCode(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Деактивируем старые активные ссылки пользователя
        telegramLinkRepository.deactivateAllUserLinks(user.getId());

        // Генерируем новый уникальный код
        String code;
        int attempts = 0;
        final int MAX_ATTEMPTS = 5;

        do {
            code = generateRandomCode();
            attempts++;
            if (attempts >= MAX_ATTEMPTS) {
                throw new BusinessException("Failed to generate unique code after " + MAX_ATTEMPTS + " attempts");
            }
        } while (telegramLinkRepository.findByCode(code).isPresent());

        // Создаем новую ссылку
        TelegramLink telegramLink = TelegramLink.builder()
                .user(user)
                .code(code)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(30)) // 30 минут на привязку
                .build();

        telegramLinkRepository.save(telegramLink);
        log.info("Generated Telegram link code for user {}: {}", userEmail, code);

        return code;
    }

    /**
     * Привязывает Telegram аккаунт по коду
     */
    @Transactional
    public void linkTelegramAccount(String code, Long telegramChatId, String telegramUsername) {
        TelegramLink telegramLink = telegramLinkRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid or expired link code"));

        // Проверяем активность и срок действия
        if (!telegramLink.getIsActive()) {
            throw new BusinessException("Link code is no longer active");
        }

        if (telegramLink.getExpiresAt().isBefore(LocalDateTime.now())) {
            telegramLink.setIsActive(false);
            telegramLinkRepository.save(telegramLink);
            throw new BusinessException("Link code has expired");
        }

        // Проверяем, не привязан ли уже этот Telegram аккаунт
        telegramLinkRepository.findByTelegramChatId(telegramChatId)
                .ifPresent(existingLink -> {
                    if (!existingLink.getId().equals(telegramLink.getId())) {
                        throw new BusinessException("This Telegram account is already linked to another user");
                    }
                });

        // Обновляем ссылку
        telegramLink.setTelegramChatId(telegramChatId);
        telegramLink.setTelegramUsername(telegramUsername);
        telegramLink.setLinkedAt(LocalDateTime.now());
        telegramLink.setIsActive(false); // Деактивируем после успешной привязки

        telegramLinkRepository.save(telegramLink);
        log.info("Linked Telegram account: chatId={}, username={}, userId={}",
                telegramChatId, telegramUsername, telegramLink.getUser().getId());
    }

    /**
     * Получает chatId пользователя по email
     */
    @Transactional(readOnly = true)
    public Long getTelegramChatId(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return telegramLinkRepository.findByUserId(user.getId())
                .filter(TelegramLink::getIsActive)
                .map(TelegramLink::getTelegramChatId)
                .orElse(null);
    }

    /**
     * Отвязывает Telegram аккаунт
     */
    @Transactional
    public void unlinkTelegramAccount(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        telegramLinkRepository.deactivateAllUserLinks(user.getId());
        log.info("Unlinked Telegram account for user: {}", userEmail);
    }

    /**
     * Генерирует случайный код из 8 символов (цифры и буквы)
     */
    private String generateRandomCode() {
        byte[] bytes = new byte[6];
        random.nextBytes(bytes);
        String code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        return code.substring(0, 8).toUpperCase(); // Берем первые 8 символов
    }

    /**
     * Очищает просроченные ссылки
     */
    @Transactional
    public void cleanupExpiredLinks() {
        telegramLinkRepository.deactivateExpiredLinks(LocalDateTime.now());
        log.debug("Cleaned up expired Telegram links");
    }
}
