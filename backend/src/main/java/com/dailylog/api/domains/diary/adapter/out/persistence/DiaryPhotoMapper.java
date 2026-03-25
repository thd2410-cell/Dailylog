package com.dailylog.api.domains.diary.adapter.out.persistence;

import com.dailylog.api.domains.diary.application.port.out.DiaryPhotoPort;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DiaryPhotoMapper extends DiaryPhotoPort {
    @Override
    void updateDisplayOrder(@Param("photoId") Integer photoId, @Param("displayOrder") Integer displayOrder);
}
