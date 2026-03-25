package com.dailylog.api.global.common.domain;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface CommonCodeMapper extends CommonCodePort {
    @Override
    List<CommonCode> findByGroupCode(String groupCode);

    @Override
    CommonCode findByCodeId(String codeId);
}
