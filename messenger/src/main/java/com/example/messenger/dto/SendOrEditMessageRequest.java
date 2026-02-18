package com.example.messenger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SendOrEditMessageRequest {
    private final int MAX_LENGTH = 65535;

    @NotBlank
    @Size(max = MAX_LENGTH)
    private String content;
}
