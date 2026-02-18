package com.example.messenger.dto;

import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.model.User;

import java.util.Date;

public class ResponseBuilder {

    public static MessageResponse toMessageResponse(Message message) {
        var response = new MessageResponse();

        response.setId(message.getId());
        response.setChatId(message.getChat().getId());
        response.setSenderId(message.getSender().getId());
        response.setContent(message.getContent());
        response.setCreatedAt(Date.from(message.getSentAt()));
        response.setUpdatedAt(Date.from(message.getUpdatedAt()));

        return response;
    }

    public static ChatResponse toChatResponse(Chat chat) {
        var response = new ChatResponse();

        response.setId(chat.getId());
        response.setName(chat.getName());
        response.setType(String.valueOf(chat.getType()));
        response.setCreatedAt(Date.from(chat.getCreatedAt()));
        response.setOrganization(chat.getOrganization().getId());

        return response;
    }

    public static UserResponse toUserResponse(User user) {
        var response = new UserResponse();

        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEmail(user.getEmail());
        response.setRegisteredAt(Date.from(user.getRegisteredAt()));
        response.setAvatarPath(user.getAvatarPath());
        response.setOrganization(user.getOrganization().getId());
        response.setRole(String.valueOf(user.getRole()));

        return response;
    }
}
