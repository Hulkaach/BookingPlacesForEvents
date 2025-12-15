package com.eventify.controller;

import com.eventify.dto.user.NotificationPreferences;
import com.eventify.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user/notifications")
@RequiredArgsConstructor
@Tag(name = "User", description = "User notification settings")
@SecurityRequirement(name = "bearerAuth")
public class UserNotificationsController {
    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Get notification preferences", description = "Returns user's notification preferences")
    public ResponseEntity<NotificationPreferences> getPreferences(
            @AuthenticationPrincipal UserDetails userDetails) {
        NotificationPreferences preferences = notificationService.getPreferences(userDetails.getUsername());
        return ResponseEntity.ok(preferences);
    }

    @PutMapping
    @Operation(summary = "Update notification preferences", description = "Updates user's notification preferences")
    public ResponseEntity<NotificationPreferences> updatePreferences(
            @Valid @RequestBody NotificationPreferences request,
            @AuthenticationPrincipal UserDetails userDetails) {
        NotificationPreferences preferences = notificationService.updatePreferences(
                userDetails.getUsername(), request);
        return ResponseEntity.ok(preferences);
    }

    @DeleteMapping
    @Operation(summary = "Reset notification preferences", description = "Resets notification preferences to defaults")
    public ResponseEntity<Void> deletePreferences(
            @AuthenticationPrincipal UserDetails userDetails) {
        notificationService.deletePreferences(userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
