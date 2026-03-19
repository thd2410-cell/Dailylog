 영역 | 백엔드 현재 상태 | 안드로이드가 기대하는 형태 | 백엔드에서 해야 할 수정 |
  |---|---|---|---|
| 공통 응답 | 모든 응답이 ApiResponse<T> 래퍼 | DTO 본문 바로 역직렬화 | ApiResponse를 유지할 거면 안드로이드 수정이 필요함. 안드로이드를 유지하려면 래퍼 없는 응답으로 바꾸거나 별도 모바일 전용 응답 포맷 제공 |
| 체크인 start | sessionId: Integer, sessionDate 포함 | sessionId: String, status, turnCount, turnLimit | sessionId 타입 정합성 맞추기. 안드로이드 기준이면 문자열로 내려주거나 앱과 타입 통일 |
| 체크인 next | question, slot만 반환 | type, slot, question, inputType, choices, scale, reason, modelVersion | 응답 DTO 확장 필요. 최소한 type은 꼭 넣어야 앱 로직이 안전함 |
| 체크인 answer | nextSlot, slotStatus, filledSlots, sessionCompleted | ok, turnCount, status, filledCount | 안드로이드 기준 응답으로 바꾸거나 필드 추가 제공 |
| 체크인 finish | diaryId, title, body, tags, extractedTodo | entryId, diary { title, content, tags, moodVector, dominantEmotion, ekmanEmotions, wellnessMetrics, tomorrowAction, highlights, challenges } | 종료 응답을 앱 화면에
  서 바로 쓸 수 있게 확장해야 함. 지금은 정보가 너무 적음 |
| 체크인 yesterday-todos | 앱 호출은 있음, 서버 구현 확인 필요 | date, todos, tomorrowAction, alreadyRated | 컨트롤러/서비스/DTO를 앱 스펙대로 명확히 구현 |
| 다이어리 오늘/상세 조회 | DiaryResponse.Detail 중심 | DiaryEntryRes 전체 구조 기대 | entryId, content, moodVector, dominantEmotion, ekmanEmotions, wellnessMetrics, selectedAxis, tomorrowAction, isArchived, photos까지 포함하
  도록 응답 확장 |
| 다이어리 수정 | 성공 여부만 반환 | 수정된 다이어리 엔트리 반환 | 수정 후 최신 엔트리 DTO를 반환하도록 변경 |
| 사진 업로드/조회 | imageUrl, displayOrder 등 | url, sortOrder 등 | 필드명 맞추기 또는 호환 필드 같이 내려주기 |
| 캘린더 월 조회 | MonthSummary { days: [...] } | List<CalendarItem> | 안드로이드 기준이면 바로 배열 반환으로 바꾸거나 data.days 구조를 명확히 맞춤 |
| 캘린더 일 조회 | date, diary, photos, wellnessScores, ekmanEmotions | date, diaries, events | 응답 구조 재설계 필요. 특히 events 포함 필요 |
| 캘린더 이벤트 CRUD | 앱에 API 있음 | /calendar/events 전체 지원 기대 | 컨트롤러/서비스/DTO를 실제로 구현해야 함 |
| 피드백 오늘 조회 | 추천 1건 반환 | insight + recommendations[] + recId | 앱 기준이면 추천 리스트 응답으로 확장하거나 최소 1건도 리스트 형태로 감싸기 |
| 피드백 별점 | recId + score 중심 | recId + itemId + rating | 요청 DTO를 앱 스펙에 맞추거나 itemId 무시 가능하게 처리 |
| 피드백 완료 | 앱에는 호출 있음 | /feedback/complete 기대 | 서버 API 추가 필요 |
| 인사이트 그래프 | 비교적 가까움 | range, points, count | 필드명만 최종 검증하면 됨 |