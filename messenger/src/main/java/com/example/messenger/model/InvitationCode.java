package com.example.messenger.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Entity
@Table(name = "invitation_codes")
public class InvitationCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private String code;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Instant issuedAt;

    @ManyToOne
    private Organization organization;

    @OneToOne
    private User usedBy;

    @PrePersist
    protected void onCreate() {
        issuedAt = Instant.now();
    }
}
