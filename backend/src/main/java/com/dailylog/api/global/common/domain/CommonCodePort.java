package com.dailylog.api.global.common.domain;

import java.util.List;

public interface CommonCodePort {
    List<CommonCode> findByGroupCode(String groupCode);
    CommonCode findByCodeId(String codeId);
}
