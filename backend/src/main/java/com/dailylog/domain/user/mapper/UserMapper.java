package com.dailylog.domain.user.mapper;

import java.util.Optional;

import com.dailylog.domain.user.model.User;

public interface UserMapper {
    Optional<User> findByEmail(String email);
    
} 