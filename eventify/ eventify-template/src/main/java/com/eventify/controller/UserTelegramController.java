package com.eventify.controller;

import com.eventify.service.TelegramLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Контроллер для привязки Telegram аккаунта
 */
@Slf4j
@RestController
@RequestMapping("/api/user/telegram")
@RequiredArgsConstructor
@Tag(name = "User", description = "Настройки уведомлений пользователя")
@SecurityRequirement(name = "bearerAuth")
public class UserTelegramController {

    private final TelegramLinkService telegramLinkService;

    @PostMapping("/link")
    @Operation(
            summary = "Инициировать привязку Telegram",
            description = "Генерирует уникальный код для привязки Telegram аккаунта. " +
                    "Код нужно отправить боту в Telegram командой /start"
    )
    public ResponseEntity<String> generateTelegramLink(
            @AuthenticationPrincipal UserDetails userDetails) {

        String userEmail = userDetails.getUsername();
        log.info("Generating Telegram link code for user: {}", userEmail);

        String code = telegramLinkService.generateLinkCode(userEmail);

        return ResponseEntity.ok(code);
    }
}
