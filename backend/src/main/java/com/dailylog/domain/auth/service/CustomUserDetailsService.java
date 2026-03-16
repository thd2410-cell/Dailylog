package com.dailylog.domain.auth.service;
import com.dailylog.domain.auth.model.CustomUserDetails;
import com.dailylog.domain.user.mapper.UserMapper;
import com.dailylog.domain.user.model.User;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserMapper userMapper;

    public CustomUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("유저 정보 로딩 시도: {}", email);
        User user = userMapper.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(String.format("해당 사용자가 존재하지 않음: %s", email)));

        return new CustomUserDetails(user);
    }

}
