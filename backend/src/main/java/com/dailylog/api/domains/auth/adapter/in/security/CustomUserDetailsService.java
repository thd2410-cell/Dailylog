package com.dailylog.api.domains.auth.adapter.in.security;

import com.dailylog.api.domains.auth.application.port.in.LoadUserQuery;
import com.dailylog.api.domains.auth.domain.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final LoadUserQuery loadUserQuery;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("유저 정보 로딩 시도: {}", username);
        User user = loadUserQuery.loadByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        String.format("해당 사용자가 존재하지 않음: %s", username)));
        return new CustomUserDetails(user);
    }
}

