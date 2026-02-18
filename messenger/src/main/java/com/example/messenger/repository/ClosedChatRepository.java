package com.example.messenger.repository;

import com.example.messenger.model.Chat;
import com.example.messenger.model.ClosedChat;
import com.example.messenger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClosedChatRepository extends JpaRepository<ClosedChat, Long> {
    Optional<ClosedChat> findByChat(Chat chat);
    Optional<ClosedChat> findByChatAndClosedBy(Chat chat, User closedBy);
}
