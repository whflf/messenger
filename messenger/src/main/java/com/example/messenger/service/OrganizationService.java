package com.example.messenger.service;


import com.example.messenger.model.Chat;
import com.example.messenger.model.InvitationCode;
import com.example.messenger.model.Organization;
import com.example.messenger.repository.ChatRepository;
import com.example.messenger.repository.InvitationCodeRepository;
import com.example.messenger.repository.OrganizationRepository;

import lombok.RequiredArgsConstructor;
import org.hibernate.ObjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrganizationService {
    private final ChatRepository chatRepository;
    private final InvitationCodeRepository codeRepository;
    private final OrganizationRepository organizationRepository;

    private static final SecureRandom random = new SecureRandom();

    private static final int CODE_LENGTH = 6;
    private static final String LATIN_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    @Transactional
    public List<Chat> addChat(Long orgId, Long chatId) {
        var organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ObjectNotFoundException(orgId, "Organization"));

        var chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ObjectNotFoundException(chatId, "Chat"));

        Set<Chat> chats = organization.getChats();
        chats.add(chat);
        organizationRepository.save(organization);

        return new ArrayList<>(chats);
    }

    @Transactional
    public List<Chat> removeChat(Long orgId, Long chatId) {
        var organization = organizationRepository.findById(orgId)
                .orElseThrow(() -> new ObjectNotFoundException(orgId, "Organization"));

        var chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ObjectNotFoundException(chatId, "Chat"));

        Set<Chat> chats = organization.getChats();
        chats.remove(chat);
        organizationRepository.save(organization);

        return new ArrayList<>(chats);
    }

    @Transactional
    public void createInvitationCode(Organization organization) {
        var sb = new StringBuilder(CODE_LENGTH);

        for (int i = 0; i < CODE_LENGTH; ++i) {
            int randomIndex = random.nextInt(LATIN_CHARS.length());
            sb.append(LATIN_CHARS.charAt(randomIndex));
        }

        var code = new InvitationCode();
        code.setCode(sb.toString());
        code.setOrganization(organization);

        codeRepository.save(code);
    }

    @Transactional(readOnly = true)
    public Organization getById(Long id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(id, "Chat"));
    }
}
