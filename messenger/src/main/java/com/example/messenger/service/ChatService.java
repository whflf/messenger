package com.example.messenger.service;

import com.example.messenger.model.*;
import com.example.messenger.repository.ChatRepository;

import com.example.messenger.repository.ClosedChatRepository;
import com.example.messenger.repository.MessageRepository;
import com.example.messenger.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.hibernate.ObjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chatRepository;
    private final ClosedChatRepository closedChatRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;

    private final SecurityService securityService;

    @Transactional
    public Chat save(Chat chat) {
        return chatRepository.save(chat);
    }

    @Transactional
    public void delete(Chat chat) {
        if (chat.getType() == Type.PRIVATE) {
            Optional<ClosedChat> closedChat = closedChatRepository.findByChat(chat);

            if (closedChat.isEmpty()) {
                var newClosedChat = new ClosedChat();
                newClosedChat.setChat(chat);
                newClosedChat.setClosedBy(securityService.getCurrentUser());

                closedChatRepository.save(newClosedChat);
            }
            else {
                var updatedClosedChat = closedChat.get();
                var currentUser = securityService.getCurrentUser();
                var closedBy = updatedClosedChat.getClosedBy();

                if (!currentUser.equals(closedBy)) {
                    messageRepository.deleteOldMessages(chat, updatedClosedChat.getClosedAt());
                }

                updatedClosedChat.setClosedBy(currentUser);
                closedChatRepository.save(updatedClosedChat);
            }
        }
        else {
            chatRepository.delete(chat);
        }
    }

    public Chat create(Chat chat) {
        return create(chat.getName(), chat.getType(), chat.getOrganization(), chat.getParticipants());
    }

    @Transactional
    public Chat create(String name, Type type, Organization organization, Set<User> participants) {
        if ((type == Type.PRIVATE && participants.size() > 2) ||
                (participants.size() <= 2 && !participants.contains(securityService.getCurrentUser()))) {
            throw new UnsupportedOperationException(
                    "Private chat must contain you and one another user from your organization"
            );
        }

        if (name == null) {
            var sb = new StringBuilder();
            for (User p : participants) {
                sb.append(String.format("%s %s, ", p.getFirstName(), p.getLastName()));
            }

            name = sb.substring(0, sb.length() - 2);
        }

        var chat = new Chat();
        chat.setName(name);
        chat.setType(type);
        chat.setOrganization(organization);
        participants.add(securityService.getCurrentUser());
        chat.setParticipants(participants);

        return save(chat);
    }

    @Transactional
    public List<User> addUser(Long chatId, Long userId) {
        var chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ObjectNotFoundException(chatId, "Chat"));

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException(userId, "User"));

        Set<User> participants = chat.getParticipants();
        user.addChat(chat);
        save(chat);

        return new ArrayList<>(participants);
    }

    @Transactional
    public List<User> removeUser(Long chatId, Long userId) {
        var chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ObjectNotFoundException(chatId, "Chat"));

        var user = userRepository.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException(userId, "User"));

        Set<User> participants = chat.getParticipants();
        user.removeChat(chat);
        save(chat);

        return new ArrayList<>(participants);
    }

    @Transactional
    public Chat updateName(Long id, String name) {
        var chat = chatRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(id, "Chat"));

        if (chat.getType() == Type.PRIVATE) {
            throw new UnsupportedOperationException("Private chat name cannot be changed");
        }

        chat.setName(name);

        return save(chat);
    }

    @Transactional(readOnly = true)
    public Chat getById(Long id) {
        return chatRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(id, "Chat"));
    }

    @Transactional(readOnly = true)
    public List<User> getParticipants(Long chatId) {
        Chat chat = getById(chatId);
        return new ArrayList<>(chat.getParticipants());
    }

    @Transactional(readOnly = true)
    public List<Message> getMessages(Long chatId) {
        Chat chat = getById(chatId);

        List<Message> messages = chat.getMessages();
        messages.sort(Comparator.comparing(Message::getSentAt));
        return messages;
    }
}
