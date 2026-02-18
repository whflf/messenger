package com.example.messenger.repository;

import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    @Query("SELECT c.messages FROM Chat c WHERE c.id = :id")
    List<Message> getMessagesById(@Param("id") Long id);
}
