package com.example.messenger.controller;

import com.example.messenger.dto.*;
import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.model.Type;
import com.example.messenger.model.User;
import com.example.messenger.service.ChatService;

import com.example.messenger.service.SecurityService;
import com.example.messenger.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

@RestController
@RequestMapping("api/chat")
@RequiredArgsConstructor
@Tag(name = "Действия над чатом")
public class ChatController {
    private final ChatService chatService;
    private final UserService userService;
    private final SecurityService securityService;

    @GetMapping("/{id}")
    @PreAuthorize("@securityService.canAccessChat(#id)")
    public ResponseEntity<ChatResponse> getChatInfo(@PathVariable Long id) {
        Chat chat = chatService.getById(id);
        return ResponseEntity.ok(ResponseBuilder.toChatResponse(chat));
    }

    @PostMapping("/{userId}")
    @PreAuthorize("@securityService.canAccessUser(#userId)")
    public ResponseEntity<ChatResponse> createPrivateChat(@PathVariable Long userId) {
        Chat chat = chatService.create(
                null,
                Type.PRIVATE,
                securityService.getCurrentOrganization(),
                new LinkedHashSet<>(Set.of(securityService.getCurrentUser(), userService.getById(userId)))
        );

        return ResponseEntity.ok(ResponseBuilder.toChatResponse(chat));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("@securityService.canAccessChat(#userId)")
    public void closePrivateChat(@PathVariable Long userId) {
        User currentUser = securityService.getCurrentUser();
        User partner = userService.getById(userId);

        try {
            Chat privateChat = currentUser.getChats().stream().filter(
                            chat -> chat.getType() == Type.PRIVATE && chat.getParticipants().contains(partner)
                    )
                    .toList().getFirst();

            chatService.delete(privateChat);
        } catch (NoSuchElementException ignored) {
        }
    }

    @GetMapping("/{id}/participants")
    @PreAuthorize("@securityService.canAccessChat(#id)")
    public ResponseEntity<List<UserResponse>> getParticipants(@PathVariable Long id) {
        List<User> participants = chatService.getParticipants(id);
        List<UserResponse> dtos = participants.stream()
                .map(ResponseBuilder::toUserResponse)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/messages")
    @PreAuthorize("@securityService.canAccessChat(#id)")
    public ResponseEntity<List<MessageResponse>> getMessages(@PathVariable Long id) {
        List<Message> messages = chatService.getMessages(id);
        List<MessageResponse> dtos = messages.stream()
                .map(ResponseBuilder::toMessageResponse)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PatchMapping("/{id}/modify/name")
    @PreAuthorize("@securityService.canModifyChat(#id)")
    public ResponseEntity<ChatResponse> updateName(
            @PathVariable Long id,
            @Valid @RequestBody UpdateChatNameRequest request
    ) {
        Chat updated = chatService.updateName(id, request.getNewName());
        return ResponseEntity.ok(ResponseBuilder.toChatResponse(updated));
    }

    @PatchMapping("/{chatId}/modify/users/add")
    @PreAuthorize("@securityService.canModifyChat(#chatId)")
    public ResponseEntity<List<UserResponse>> addUser(
            @PathVariable Long chatId,
            @RequestParam Long userId
    ) {
        List<User> updatedParticipants = chatService.addUser(chatId, userId);
        List<UserResponse> dtos = updatedParticipants.stream()
                .map(ResponseBuilder::toUserResponse)
                .toList();
        return ResponseEntity.ok(dtos);
    }

    @PatchMapping("/{chatId}/modify/users/remove")
    @PreAuthorize("@securityService.canModifyChat(#chatId)")
    public ResponseEntity<List<UserResponse>> removeUser(
            @PathVariable Long chatId,
            @RequestParam Long userId
    ) {
        List<User> updatedParticipants = chatService.removeUser(chatId, userId);
        List<UserResponse> dtos = updatedParticipants.stream()
                .map(ResponseBuilder::toUserResponse)
                .toList();
        return ResponseEntity.ok(dtos);
    }
}
