package com.dailylog.api.domains.auth.domain.model;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommonCode {
    private Long codeId;
    private String groupCode;
    private String codeName;
    private Integer sortOrder;
    private Boolean isUse;
}
