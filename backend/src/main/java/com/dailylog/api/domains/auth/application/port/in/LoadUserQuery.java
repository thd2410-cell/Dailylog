package com.dailylog.api.domains.auth.application.port.in;

import com.dailylog.api.domains.auth.domain.model.User;

import java.util.Optional;

public interface LoadUserQuery {
    Optional<User> loadByUsername(String username);
}

