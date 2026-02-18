package com.example.messenger.model;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;


@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "chats")
public class Chat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chat_name", nullable = false)
    private String name;

    @Column(nullable = false, updatable = false)
    private Type type;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne
    private Organization organization;

    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("joinedAt DESC") // можно упорядочить userChats по joinedAt
    @ToString.Exclude
    private Set<UserChat> userChats = new LinkedHashSet<>();

    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<Message> messages = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    @Transient
    public Set<User> getParticipants() {
        // можно сортировать по lastSeen: .sorted(Comparator.comparing(u -> u.getLastSeen()).reversed())
        return userChats.stream()
                .map(UserChat::getUser)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public void setParticipants(Set<User> users) {
        userChats.clear();

        for (User user : users) {
            UserChat uc = new UserChat(user, this);
            userChats.add(uc);
            user.getUserChats().add(uc);
        }
    }
}
