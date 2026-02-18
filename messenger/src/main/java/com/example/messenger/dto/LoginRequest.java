package com.example.messenger.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Запрос на аутентификацию")
public class LoginRequest {

    @Schema(description = "Адрес электронной почты", example = "ivan_ivanov@gmail.com")
    @Size(min = 5, max = 255, message = "Имя пользователя должно содержать от 5 до 255 символов")
    @NotBlank(message = "Адрес электронной почты не может быть пустыми")
    private String email;

    @Schema(description = "Пароль", example = "my_1secret1_password")
    @Size(min = 6, max = 100, message = "Длина пароля должна быть от 8 до 100 символов")
    @NotBlank(message = "Пароль не может быть пустыми")
    private String password;
}
