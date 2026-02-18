package com.example.messenger.service;

import com.example.messenger.model.Chat;
import com.example.messenger.model.Organization;
import com.example.messenger.model.User;
import com.example.messenger.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.ObjectNotFoundException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }

    public User create(User user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }

        return create(user.getFirstName(), user.getLastName(), user.getPassword(), user.getEmail(), user.getOrganization());
    }

    @Transactional
    public User create(String name, String surname, String password, String email, Organization organization) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Пользователь с таким email уже существует");
        }

        User user = new User();
        user.setFirstName(name);
        user.setLastName(surname);
        user.setPassword(password);
        user.setEmail(email);
        user.setOrganization(organization);
        
        return save(user);
    }

    @Transactional
    public void changeFirstName(Long id, String firstName) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(id, "User"));

        user.setFirstName(firstName);

        userRepository.save(user);
    }

    @Transactional
    public void changeLastName(Long id, String lastName) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ObjectNotFoundException(id, "User"));

        user.setLastName(lastName);

        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<User> findByFirstNameAndLastName(String firstName, String lastName) {
        return userRepository.findByFirstNameAndLastName(firstName, lastName);
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    @Transactional(readOnly = true)
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }

    @Transactional(readOnly = true)
    public List<Chat> getChats(User user) {
        return getChats(user.getId());
    }

    @Transactional(readOnly = true)
    public List<Chat> getChats(Long userId) {
        User user = getById(userId);
        return new ArrayList<>(user.getChats());
    }

    public UserDetailsService userDetailsService() {
        return this::getByEmail;
    }
}
