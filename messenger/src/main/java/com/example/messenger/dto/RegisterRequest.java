package com.example.messenger.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {
    @Schema(description = "Имя", example = "Иван")
    @Size(max = 50, message = "Имя должно содержать до 50 символов")
    @NotBlank(message = "Имя пользователя не может быть пустым")
    private String name;

    @Schema(description = "Фамилия", example = "Иванов")
    @Size(max = 100, message = "Фамилия должна содержать до 100 символов")
    @NotBlank(message = "Фамилия не может быть пустой")
    private String surname;

    @Schema(description = "Адрес электронной почты", example = "ivan_ivanov@gmail.com")
    @Size(min = 5, max = 255, message = "Адрес электронной почты должен содержать от 5 до 255 символов")
    @NotBlank(message = "Адрес электронной почты не может быть пустым")
    @Email(message = "Email адрес должен быть в формате user@example.com")
    private String email;

    @Schema(description = "Пароль", example = "my_1secret1_password")
    @NotBlank(message = "Пароль не может быть пустым")
    @Size(min = 6, max = 100, message = "Пароль должен быть от 6 до 100 символов")
    private String password;
}
