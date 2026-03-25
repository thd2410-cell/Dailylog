package com.dailylog.api.domains.auth.adapter.out.persistence;

import com.dailylog.api.domains.auth.application.port.out.LoadUserPort;
import com.dailylog.api.domains.auth.domain.model.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.Optional;
import java.util.UUID;

@Mapper
public interface UserMapper extends LoadUserPort {
    @Override
    Optional<User> findByEmail(String email);

    @Override
    Optional<User> findByUsername(String username);

    @Override
    Optional<User> findById(UUID userId);

    @Override
    void save(User user);

    @Override
    void update(User user);

    @Override
    void deactivate(UUID userId);

    @Override
    void updateProfile(User user);

    @Override
    void updatePassword(User user);

    @Override
    void updateNotificationSettings(User user);
}
