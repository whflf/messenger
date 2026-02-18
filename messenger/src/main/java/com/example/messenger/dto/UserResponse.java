package com.example.messenger.dto;


import lombok.Data;

import java.util.Date;

@Data
public class UserResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private Date registeredAt;
    private Date lastSeen;
    private String avatarPath;
    private Long organization;
    private String role;
}
