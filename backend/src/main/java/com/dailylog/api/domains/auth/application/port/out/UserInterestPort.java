package com.dailylog.api.domains.auth.application.port.out;

import com.dailylog.api.domains.auth.domain.model.UserInterest;

import java.util.List;
import java.util.UUID;

public interface UserInterestPort {
    List<UserInterest> findByUserId(UUID userId);
    List<String> findCodeNamesByUserId(UUID userId);
    void insert(UserInterest userInterest);
    void deleteByUserId(UUID userId);
}
