package com.example.messenger.dto;

import lombok.Data;

import java.util.Date;

@Data
public class MessageResponse {
    private Long id;
    private Long chatId;
    private Long senderId;
    private String content;
    private Date createdAt;
    private Date updatedAt;
}
