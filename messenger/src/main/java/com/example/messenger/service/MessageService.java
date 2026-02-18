package com.example.messenger.service;

import com.example.messenger.model.Chat;
import com.example.messenger.model.Message;
import com.example.messenger.model.User;
import com.example.messenger.repository.MessageRepository;

import lombok.RequiredArgsConstructor;

import org.hibernate.ObjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageRepository messageRepository;

    @Transactional
    public Message save(Message message) {
        return messageRepository.save(message);
    }

    @Transactional
    public void delete(Message message) {
        message.getChat().getMessages().remove(message);
        messageRepository.delete(message);
    }

    @Transactional
    public Message create(Message message) {
        return create(message.getChat(), message.getSender(), message.getContent());
    }

    @Transactional
    public Message create(Chat chat, User sender, String content) {
        Message message = new Message();
        message.setChat(chat);
        message.setSender(sender);
        message.setContent(content);

        chat.getMessages().add(message);

        return save(message);
    }

    @Transactional
    public Message updateMessageContent(Long id, String content) {
        return messageRepository.updateMessageContent(id, content);
    }

    @Transactional(readOnly = true)
    public Message getById(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(id, "Message"));
    }
}
