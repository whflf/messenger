package com.example.messenger.repository;

import com.example.messenger.model.InvitationCode;
import com.example.messenger.model.Organization;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvitationCodeRepository extends JpaRepository<InvitationCode, Long> {
    boolean existsByOrganization(Organization organization);
}
