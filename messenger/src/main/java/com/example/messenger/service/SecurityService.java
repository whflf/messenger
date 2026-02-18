package com.example.messenger.service;

import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.model.Organization;
import com.example.messenger.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
@RequiredArgsConstructor
public class SecurityService {
    private final UserService userService;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return userService.getByEmail(email);
    }

    public Organization getCurrentOrganization() {
        return getCurrentUser().getOrganization();
    }

    public boolean canAccessChat(Chat chat) {
        return chat.getParticipants().contains(getCurrentUser());
    }

    public boolean canAccessUser(User user) {
        return Objects.equals(user.getOrganization().getId(), getCurrentUser().getOrganization().getId());
    }

    public boolean canModifyChat(Chat chat) {
        return Objects.equals(chat.getOrganization().getId(), getCurrentUser().getOrganization().getId());
    }

    public boolean canManageMessage(Message message) {
        return Objects.equals(message.getSender().getId(), getCurrentUser().getId());
    }
}
