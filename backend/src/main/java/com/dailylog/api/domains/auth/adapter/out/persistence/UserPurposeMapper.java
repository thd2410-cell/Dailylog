package com.dailylog.api.domains.auth.adapter.out.persistence;

import com.dailylog.api.domains.auth.application.port.out.UserPurposePort;
import com.dailylog.api.domains.auth.domain.model.UserPurpose;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface UserPurposeMapper extends UserPurposePort {
    @Override
    List<UserPurpose> findByUserId(UUID userId);

    @Override
    List<String> findCodeNamesByUserId(UUID userId);

    @Override
    void insert(UserPurpose userPurpose);

    @Override
    void deleteByUserId(UUID userId);
}
