package com.dailylog.api.domains.auth.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UserPurpose {
    private Integer userPurposeId;
    private UUID userId;
    private String codeId;
}
