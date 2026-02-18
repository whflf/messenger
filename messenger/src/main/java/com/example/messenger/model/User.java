package com.example.messenger.model;


import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.*;
import lombok.*;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "users")
public class User implements UserDetails {
    private enum Status { OFFLINE, ONLINE }
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String firstName;

    @Column(nullable = false, updatable = false)
    private String lastName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    @Column(name = "registered_at", nullable = false, updatable = false)
    private Instant registeredAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(name = "last_seen", nullable = false)
    private Instant lastSeen;

    @Column(name = "avatar_path")
    private String avatarPath;

    @ManyToOne
    private Organization organization;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @OneToMany(mappedBy = "user", cascade = { CascadeType.PERSIST, CascadeType.MERGE }, orphanRemoval = true)
    @ToString.Exclude
    private Set<UserChat> userChats = new LinkedHashSet<>();

    @PrePersist
    protected void onCreate() {
        registeredAt = Instant.now();
    }

    @Transient
    public Set<Chat> getChats() {
        return userChats.stream()
                .map(UserChat::getChat)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public void addChat(Chat chat) {
        UserChat uc = new UserChat(this, chat);
        userChats.add(uc);
        chat.getUserChats().add(uc);
    }

    public void removeChat(Chat chat) {
        userChats.removeIf(uc -> uc.getChat().equals(chat));
        chat.getUserChats().removeIf(uc -> uc.getUser().equals(this));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
