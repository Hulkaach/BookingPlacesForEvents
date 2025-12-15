package com.eventify.repository;

import com.eventify.entity.TelegramLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TelegramLinkRepository extends JpaRepository<TelegramLink, Long> {

    Optional<TelegramLink> findByCode(String code);

    Optional<TelegramLink> findByUserId(Long userId);

    Optional<TelegramLink> findByTelegramChatId(Long telegramChatId);

    @Query("SELECT tl FROM TelegramLink tl WHERE tl.user.id = :userId AND tl.isActive = true")
    Optional<TelegramLink> findActiveByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE TelegramLink tl SET tl.isActive = false WHERE tl.expiresAt < :now AND tl.isActive = true")
    void deactivateExpiredLinks(@Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE TelegramLink tl SET tl.isActive = false WHERE tl.user.id = :userId")
    void deactivateAllUserLinks(@Param("userId") Long userId);
}
