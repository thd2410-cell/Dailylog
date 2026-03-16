package com.dailylog.api.global.common.domain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommonCode {
    private String codeId;
    private String groupCode;
    private String codeName;
    private Integer sortOrder;
    private Boolean isUse;
}
