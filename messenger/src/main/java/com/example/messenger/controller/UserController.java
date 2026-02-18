package com.example.messenger.controller;

import com.example.messenger.dto.ChatResponse;
import com.example.messenger.dto.ResponseBuilder;
import com.example.messenger.dto.UserResponse;
import com.example.messenger.model.Chat;
import com.example.messenger.service.SecurityService;
import com.example.messenger.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/user")
@RequiredArgsConstructor
@Tag(name = "Действия над пользователем")
public class UserController {
    private final UserService userService;
    private final SecurityService securityService;

    @Operation(summary = "Общая информация")
    @GetMapping("/{id}/info")
    @PreAuthorize("@securityService.canAccessUser(#id)")
    public ResponseEntity<UserResponse> getUserInfo(@PathVariable Long id) {
        return ResponseEntity.ok().body(ResponseBuilder.toUserResponse(userService.getById(id)));
    }

    @Operation(summary = "Получение чатов")
    @GetMapping("/chats")
    public ResponseEntity<List<ChatResponse>> getChats() {
        List<Chat> chats = userService.getChats(securityService.getCurrentUser());
        List<ChatResponse> dtos = chats.stream()
                .map(ResponseBuilder::toChatResponse)
                .toList();

        return ResponseEntity.ok(dtos);
    }
}
