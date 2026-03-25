package com.dailylog.api.domains.auth.application.port.out;

import com.dailylog.api.domains.auth.domain.model.User;

import java.util.Optional;
import java.util.UUID;

public interface LoadUserPort {
    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findById(UUID userId);
    void save(User user);
    void update(User user);
    void deactivate(UUID userId);
    void updateProfile(User user);
    void updatePassword(User user);
    void updateNotificationSettings(User user);
}
