package com.example.messenger.controller;

import com.example.messenger.dto.MessageResponse;
import com.example.messenger.dto.ResponseBuilder;
import com.example.messenger.dto.SendOrEditMessageRequest;
import com.example.messenger.model.Message;
import com.example.messenger.service.ChatService;
import com.example.messenger.service.MessageService;
import com.example.messenger.service.SecurityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/chat/{chatId}/message")
@RequiredArgsConstructor
@Tag(name = "Отправка, редактирование и удаление сообщений")
public class MessageController {
    private final ChatService chatService;
    private final MessageService messageService;
    private final SecurityService securityService;

    @GetMapping("/{messageId}")
    @PreAuthorize("@securityService.canAccessChat(#chatId)")
    public ResponseEntity<MessageResponse> getMessageInfo(
            @PathVariable Long messageId) {
        Message message = messageService.getById(messageId);
        return ResponseEntity.ok(ResponseBuilder.toMessageResponse(message));
    }

    @PostMapping("/")
    @PreAuthorize("@securityService.canAccessChat(#chatId)")
    public ResponseEntity<MessageResponse> create(
            @PathVariable Long chatId,
            @RequestBody @Valid SendOrEditMessageRequest request) {
        Message message = messageService.create(
                chatService.getById(chatId),
                securityService.getCurrentUser(),
                request.getContent());
        return ResponseEntity.ok(ResponseBuilder.toMessageResponse(message));
    }

    @DeleteMapping("/{messageId}/delete")
    @PreAuthorize("@securityService.canAccessChat(#chatId) and @securityService.canManageMessage(#messageId)")
    public void delete(
            @PathVariable Long messageId) {
        messageService.delete(messageService.getById(messageId));
    }

    @PatchMapping("/{messageId}/edit")
    @PreAuthorize("@securityService.canAccessChat(#chatId) and @securityService.canManageMessage(#messageId)")
    public ResponseEntity<MessageResponse> edit(
            @PathVariable Long messageId,
            @RequestBody @Valid SendOrEditMessageRequest request) {
        Message message = messageService.updateMessageContent(messageId, request.getContent());
        return ResponseEntity.ok(ResponseBuilder.toMessageResponse(message));
    }
}
