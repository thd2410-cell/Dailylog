package com.dailylog.api.domains.auth.application.port.out;

import com.dailylog.api.domains.auth.domain.model.UserPurpose;

import java.util.List;
import java.util.UUID;

public interface UserPurposePort {
    List<UserPurpose> findByUserId(UUID userId);
    List<String> findCodeNamesByUserId(UUID userId);
    void insert(UserPurpose userPurpose);
    void deleteByUserId(UUID userId);
}
