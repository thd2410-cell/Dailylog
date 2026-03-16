package com.dailylog.domain.user.model;

import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    // 이미지 명세의 UUID 대응
    private UUID userId;
    
    private String email;
    private String username;      // 로그인ID
    private String password;  // 비밀번호
    private String nickname;
    private String name;          // 실명
    private LocalDate birthDate;  // 생년월일
    private String gender;
    private String job;
    private String region;
    private UserRole role;
    
    // 생성 및 수정 일시 (MyBatis 사용 시 DB의 DEFAULT/ON UPDATE 설정을 주로 활용함)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 활동상태 (기본값 TRUE)
    private boolean isActive;
}