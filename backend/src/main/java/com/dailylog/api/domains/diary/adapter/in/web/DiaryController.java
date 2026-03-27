package com.dailylog.api.domains.diary.adapter.in.web;

import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryRequest;
import com.dailylog.api.domains.diary.adapter.in.web.dto.DiaryResponse;
import com.dailylog.api.domains.diary.application.port.in.DiaryUseCase;
import com.dailylog.api.global.common.dto.ApiResponse;
import com.dailylog.api.global.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Tag(name = "Diary", description = "일기 API")
@RestController
@RequestMapping("/diary")
@RequiredArgsConstructor
public class DiaryController {

    private final DiaryUseCase diaryUseCase;

    @Operation(summary = "오늘 일기 조회")
    @GetMapping("/entry/today")
    public ResponseEntity<ApiResponse<DiaryResponse.Detail>> getToday() {
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.Detail result = diaryUseCase.getToday(userId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "일기 상세 조회")
    @GetMapping("/entries/{entry_id}")
    public ResponseEntity<ApiResponse<DiaryResponse.Detail>> getById(@PathVariable("entry_id") Integer entryId) {
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.Detail result = diaryUseCase.getById(userId, entryId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "일기 수정")
    @PutMapping("/entries/{entry_id}")
    public ResponseEntity<ApiResponse<DiaryResponse.Detail>> update(
            @PathVariable("entry_id") Integer entryId,
            @RequestBody DiaryRequest.Update request) {
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.Detail result = diaryUseCase.update(userId, entryId, request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "사진 목록 조회")
    @GetMapping("/entries/{entry_id}/photos")
    public ResponseEntity<ApiResponse<List<DiaryResponse.PhotoInfo>>> getPhotos(
            @PathVariable("entry_id") Integer entryId) {
        List<DiaryResponse.PhotoInfo> result = diaryUseCase.getPhotos(entryId);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "사진 업로드")
    @PostMapping(value = "/entries/{entry_id}/photos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DiaryResponse.PhotoInfo>> uploadPhoto(
            @PathVariable("entry_id") Integer entryId,
            @RequestPart("file") MultipartFile file) {
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.PhotoInfo result = diaryUseCase.uploadPhoto(userId, entryId, file);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "사진 수정")
    @PutMapping(value = "/entries/{entry_id}/photos/{photo_id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DiaryResponse.PhotoInfo>> updatePhoto(
            @PathVariable("entry_id") Integer entryId,
            @PathVariable("photo_id") Integer photoId,
            @RequestPart("file") MultipartFile file) {
        UUID userId = SecurityUtils.currentUserId();
        DiaryResponse.PhotoInfo result = diaryUseCase.updatePhoto(userId, entryId, photoId, file);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @Operation(summary = "사진 삭제")
    @DeleteMapping("/entries/{entry_id}/photos/{photo_id}")
    public ResponseEntity<ApiResponse<Map<String, Boolean>>> deletePhoto(
            @PathVariable("entry_id") Integer entryId,
            @PathVariable("photo_id") Integer photoId) {
        UUID userId = SecurityUtils.currentUserId();
        diaryUseCase.deletePhoto(userId, entryId, photoId);
        return ResponseEntity.ok(ApiResponse.ok(Map.of("ok", true)));
    }
}
