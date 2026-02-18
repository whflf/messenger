package com.example.messenger.dto;

import lombok.Data;

import java.util.Date;

@Data
public class ChatResponse {
    private Long id;
    private String name;
    private String type;
    private Date createdAt;
    private Long organization;
}
