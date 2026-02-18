package com.example.messenger.repository;

import com.example.messenger.model.Organization;
import com.example.messenger.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    List<Organization> findByName(String name);
    List<Organization> findByOwner(User owner);
}
