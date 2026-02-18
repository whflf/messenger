package com.example.messenger.repository;

import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByChatOrderBySentAtDesc(Chat chat);
    List<Message> findBySenderAndChat(User sender, Chat chat);

    Page<Message> findByChat(Chat chat, Pageable pageable);

    // Сложный JPQL
    @Query("SELECT m FROM Message m WHERE m.chat = :chat AND " +
            "m.sentAt > :since ORDER BY m.sentAt DESC")
    List<Message> findRecentMessagesInChat(@Param("chatId") Chat chat,
                                           @Param("since") Instant since);

    // Агрегатные функции
    @Query("SELECT COUNT(m) FROM Message m WHERE m.chat = :chat")
    Long countMessagesInChat(@Param("chat") Chat chat);

    // Обновление через @Modifying
    @Transactional
    @Modifying
    @Query("UPDATE Message m SET m.content = :content WHERE m.id = :id")
    Message updateMessageContent(@Param("id") Long id, @Param("content") String content);

    // Удаление
    @Transactional
    @Modifying
    @Query("DELETE FROM Message m WHERE m.chat = :chat AND m.sentAt < :before")
    void deleteOldMessages(@Param("chatId") Chat chat, @Param("before") Instant before);
}
