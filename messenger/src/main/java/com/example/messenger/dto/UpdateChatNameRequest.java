package com.example.messenger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateChatNameRequest {
    private final int MAX_NAME_LENGTH = 30;

    @NotBlank
    @Size(max = MAX_NAME_LENGTH)
    private String newName;
}
