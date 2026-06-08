package com.devaid.demo.service;

import com.devaid.demo.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final List<User> users = new ArrayList<>();

    public User createUser(String username, String email) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario no puede estar vacío");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email inválido");
        }
        if (findByUsername(username).isPresent()) {
            throw new IllegalStateException("El usuario ya existe: " + username);
        }

        User user = new User(username, email);
        users.add(user);
        logger.info("Usuario creado: {}", username);
        return user;
    }

    public Optional<User> findById(String id) {
        return users.stream()
                .filter(u -> u.getId().equals(id))
                .findFirst();
    }

    public Optional<User> findByUsername(String username) {
        return users.stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    public List<User> findAll() {
        return new ArrayList<>(users);
    }

    public List<User> findActive() {
        return users.stream()
                .filter(User::isActive)
                .collect(java.util.stream.Collectors.toList());
    }

    public User updateEmail(String userId, String newEmail) {
        User user = findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + userId));

        if (newEmail == null || !newEmail.contains("@")) {
            throw new IllegalArgumentException("Email inválido");
        }

        user.setEmail(newEmail);
        logger.info("Email actualizado para usuario: {}", userId);
        return user;
    }

    public void deactivateUser(String userId) {
        User user = findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + userId));
        user.setActive(false);
        logger.info("Usuario desactivado: {}", userId);
    }

    public void promoteToAdmin(String userId) {
        User user = findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado: " + userId));
        user.setRole("ADMIN");
        logger.info("Usuario promovido a ADMIN: {}", userId);
    }

    public int count() {
        return users.size();
    }
}
