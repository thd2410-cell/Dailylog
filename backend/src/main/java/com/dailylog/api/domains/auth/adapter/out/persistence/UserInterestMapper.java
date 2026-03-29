package com.dailylog.api.domains.auth.adapter.out.persistence;

import com.dailylog.api.domains.auth.application.port.out.UserInterestPort;
import com.dailylog.api.domains.auth.domain.model.UserInterest;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper
public interface UserInterestMapper extends UserInterestPort {
    @Override
    List<UserInterest> findByUserId(UUID userId);

    @Override
    List<String> findCodeNamesByUserId(UUID userId);

    @Override
    void insert(UserInterest userInterest);

    @Override
    void deleteByUserId(UUID userId);
}
