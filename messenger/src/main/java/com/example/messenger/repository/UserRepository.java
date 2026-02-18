package com.example.messenger.repository;

import com.example.messenger.model.Chat;
import com.example.messenger.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    List<User> findByFirstNameAndLastName(String firstName, String lastName);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT u.userChats FROM User u WHERE u.email = :email")
    List<Chat> getChatsByEmail(@Param("email") String email);
}
