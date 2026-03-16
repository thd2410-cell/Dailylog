package com.dailylog.api.domains.auth.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UserInterest {
    private Long userInterestId;
    private UUID userId;
    private Long codeId;
}
