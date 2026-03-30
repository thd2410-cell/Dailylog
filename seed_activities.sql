-- ============================================================
-- 활동 카탈로그 확장: 기존 36개 설명 개선 + 신규 76개 추가
-- 총 112개 (축당 18~20개)
-- ============================================================

-- ── 기존 활동 설명/시간 개선 ─────────────────────────────────
UPDATE activity_catalog SET description = '목, 어깨, 허리를 천천히 풀어주기', duration_min = 5 WHERE activity_id = 1;
UPDATE activity_catalog SET description = '이어폰 끼고 동네 한 바퀴 걷기', duration_min = 15 WHERE activity_id = 2;
UPDATE activity_catalog SET description = '따뜻한 물이나 시원한 물로 수분 보충', duration_min = 3 WHERE activity_id = 3;
UPDATE activity_catalog SET description = '코로 들이쉬고 입으로 내쉬기 반복', duration_min = 3 WHERE activity_id = 4;
UPDATE activity_catalog SET description = '스쿼트, 플랭크, 팔굽혀펴기 10분', duration_min = 10 WHERE activity_id = 5;
UPDATE activity_catalog SET description = '정해진 시간에 눕기, 폰 내려놓기', duration_min = 10 WHERE activity_id = 6;
UPDATE activity_catalog SET description = '오늘 감사한 일 3가지 적기', duration_min = 10 WHERE activity_id = 7;
UPDATE activity_catalog SET description = '기분 전환되는 플레이리스트 재생', duration_min = 10 WHERE activity_id = 8;
UPDATE activity_catalog SET description = '앱이나 유튜브로 가이드 명상 따라하기', duration_min = 5 WHERE activity_id = 9;
UPDATE activity_catalog SET title = '하늘 바라보기', description = '잠깐 밖에 나가 하늘 올려다보기', duration_min = 5 WHERE activity_id = 10;
UPDATE activity_catalog SET description = '지금 느끼는 감정을 글로 표현하기', duration_min = 10 WHERE activity_id = 11;
UPDATE activity_catalog SET title = '따뜻한 음료 마시기', description = '좋아하는 차나 코코아 천천히 음미', duration_min = 10 WHERE activity_id = 12;
UPDATE activity_catalog SET title = '가족에게 전화하기', description = '부모님이나 형제에게 안부 전화', duration_min = 10 WHERE activity_id = 13;
UPDATE activity_catalog SET title = '친구에게 연락하기', description = '카톡이나 전화로 근황 나누기', duration_min = 10 WHERE activity_id = 14;
UPDATE activity_catalog SET title = '칭찬 한마디 건네기', description = '주변 사람에게 진심 어린 칭찬 한마디', duration_min = 5 WHERE activity_id = 15;
UPDATE activity_catalog SET title = '봉사활동 참여하기', description = '지역 봉사센터에서 반나절 활동', duration_min = 120 WHERE activity_id = 16;
UPDATE activity_catalog SET title = '같이 밥 먹기', description = '혼밥 대신 누군가와 함께 식사', duration_min = 30 WHERE activity_id = 17;
UPDATE activity_catalog SET title = '고마움 표현하기', description = '감사한 사람에게 메시지 보내기', duration_min = 5 WHERE activity_id = 18;
UPDATE activity_catalog SET title = '책 10페이지 읽기', description = '관심 분야 책 조금씩 읽기', duration_min = 15 WHERE activity_id = 19;
UPDATE activity_catalog SET description = '온라인 강의, 유튜브 튜토리얼 시청', duration_min = 20 WHERE activity_id = 20;
UPDATE activity_catalog SET title = '퍼즐이나 퀴즈 풀기', description = '스도쿠, 워들, 뇌 트레이닝 앱', duration_min = 15 WHERE activity_id = 21;
UPDATE activity_catalog SET title = '일기 돌아보기', description = '과거 일기 읽으며 성장 확인하기', duration_min = 15 WHERE activity_id = 22;
UPDATE activity_catalog SET description = '떠오르는 생각을 바로 기록하기', duration_min = 10 WHERE activity_id = 23;
UPDATE activity_catalog SET description = '넷플릭스나 유튜브 다큐 한 편 시청', duration_min = 30 WHERE activity_id = 24;
UPDATE activity_catalog SET title = '조용한 시간 10분', description = '혼자만의 고요한 시간 갖기', duration_min = 10 WHERE activity_id = 25;
UPDATE activity_catalog SET description = '걸으며 발바닥 감각에 집중하기', duration_min = 15 WHERE activity_id = 26;
UPDATE activity_catalog SET description = '나에게 중요한 것 3가지 떠올리기', duration_min = 10 WHERE activity_id = 27;
UPDATE activity_catalog SET description = '마음속 앙금을 내려놓는 연습', duration_min = 10 WHERE activity_id = 28;
UPDATE activity_catalog SET title = '일출이나 일몰 보기', description = '하늘 변화를 바라보며 여유 갖기', duration_min = 15 WHERE activity_id = 29;
UPDATE activity_catalog SET title = '디지털 디톡스 30분', description = '스마트폰 내려놓고 아날로그 시간 보내기', duration_min = 30 WHERE activity_id = 30;
UPDATE activity_catalog SET title = '오늘 할 일 3개 적기', description = '우선순위대로 오늘 할 일 정리', duration_min = 5 WHERE activity_id = 31;
UPDATE activity_catalog SET title = '작은 성취 기록하기', description = '오늘 완료한 일을 체크하고 기록', duration_min = 10 WHERE activity_id = 32;
UPDATE activity_catalog SET description = '업무 개선을 위한 의견 구하기', duration_min = 15 WHERE activity_id = 33;
UPDATE activity_catalog SET title = '업무 관련 공부 30분', description = '새 기술이나 트렌드 30분 학습', duration_min = 30 WHERE activity_id = 34;
UPDATE activity_catalog SET description = '일과 생활 균형 되돌아보기', duration_min = 15 WHERE activity_id = 35;
UPDATE activity_catalog SET title = '커리어 목표 정리', description = '단기/장기 목표 점검하기', duration_min = 15 WHERE activity_id = 36;


-- ── 신규 활동 추가 ───────────────────────────────────────────

-- AXIS_PHYSICAL (신체 건강) +14개
INSERT INTO activity_catalog (target_axis, title, description, duration_min, place_type, social_type, intensity, category) VALUES
('AXIS_PHYSICAL', '계단 오르기', '엘리베이터 대신 계단으로 이동하기', 5, 'indoor', 'solo', 'medium', 'physical'),
('AXIS_PHYSICAL', '점심 후 산책', '밥 먹고 10분만 밖에 나가 걷기', 10, 'outdoor', 'solo', 'low', 'physical'),
('AXIS_PHYSICAL', '홈트 한 세트', '유튜브 홈트 영상 하나 따라하기', 15, 'indoor', 'solo', 'medium', 'physical'),
('AXIS_PHYSICAL', '자전거 타기', '동네 자전거 도로 한 바퀴 돌기', 20, 'outdoor', 'solo', 'medium', 'physical'),
('AXIS_PHYSICAL', '요가 한 세트', '유튜브 초보 요가 따라하기', 15, 'indoor', 'solo', 'low', 'physical'),
('AXIS_PHYSICAL', '플로깅', '산책하면서 쓰레기 줍기', 20, 'outdoor', 'solo', 'medium', 'physical'),
('AXIS_PHYSICAL', '러닝 20분', '가볍게 동네 한 바퀴 뛰기', 20, 'outdoor', 'solo', 'high', 'physical'),
('AXIS_PHYSICAL', '폼롤러 마사지', '등, 허벅지 뭉친 근육 풀기', 10, 'indoor', 'solo', 'low', 'physical'),
('AXIS_PHYSICAL', '눈 운동하기', '20-20-20 규칙으로 눈 피로 풀기', 3, 'indoor', 'solo', 'low', 'physical'),
('AXIS_PHYSICAL', '아침 햇빛 쬐기', '창가에서 5분간 햇빛 받기', 5, 'indoor', 'solo', 'low', 'physical'),
('AXIS_PHYSICAL', '한강 산책', '한강공원에서 여유롭게 걷기', 30, 'outdoor', 'solo', 'medium', 'physical'),
('AXIS_PHYSICAL', '아침에 창문 열기', '신선한 공기로 하루 시작하기', 3, 'indoor', 'solo', 'low', 'physical'),
('AXIS_PHYSICAL', '춤추기', '좋아하는 노래에 맞춰 자유롭게 움직이기', 10, 'indoor', 'solo', 'medium', 'physical'),
('AXIS_PHYSICAL', '간단한 청소', '책상 위나 방 한 곳 정리하기', 15, 'indoor', 'solo', 'low', 'physical');

-- AXIS_EMOTIONAL (정서 안정) +14개
INSERT INTO activity_catalog (target_axis, title, description, duration_min, place_type, social_type, intensity, category) VALUES
('AXIS_EMOTIONAL', '좋아하는 향 맡기', '향초, 디퓨저, 입욕제로 기분 전환', 10, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '셀프 칭찬 3줄', '오늘 잘한 것 3가지 스스로에게 말하기', 5, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '좋아하는 영상 보기', '힐링 유튜브, 고양이 영상 등 감상', 15, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', 'ASMR 듣기', '편안한 소리로 긴장 풀기', 10, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '소소한 간식 즐기기', '편의점 디저트 하나 사서 천천히 먹기', 10, 'any', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '추억 사진 보기', '갤러리에서 좋았던 순간들 돌아보기', 10, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '좋아하는 카페 가기', '나만의 힐링 공간에서 여유 즐기기', 30, 'outdoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '좋아하는 웹툰 보기', '연재 중인 웹툰 한 편 읽기', 10, 'any', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '나한테 편지 쓰기', '미래의 나에게 응원 메시지 쓰기', 15, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '감정 이모티콘 고르기', '지금 기분을 이모티콘으로 표현해보기', 3, 'any', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '좋아하는 향수 뿌리기', '향기로 기분 전환하며 하루 시작하기', 3, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '반려동물과 시간 보내기', '산책시키거나 같이 놀아주기', 15, 'any', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '창밖 구경하기', '카페나 집에서 멍하니 밖 바라보기', 10, 'indoor', 'solo', 'low', 'emotional'),
('AXIS_EMOTIONAL', '좋아하는 짤 모으기', '웃긴 밈이나 귀여운 사진 저장하기', 10, 'any', 'solo', 'low', 'emotional');

-- AXIS_SOCIAL (사회적 연결) +12개
INSERT INTO activity_catalog (target_axis, title, description, duration_min, place_type, social_type, intensity, category) VALUES
('AXIS_SOCIAL', '댓글로 응원 남기기', 'SNS에서 누군가에게 따뜻한 댓글 달기', 5, 'any', 'solo', 'low', 'social'),
('AXIS_SOCIAL', '동료에게 커피 사주기', '옆 자리 사람에게 음료 한 잔 건네기', 10, 'indoor', 'group', 'low', 'social'),
('AXIS_SOCIAL', '소모임 참여하기', '독서모임, 러닝크루, 취미반 등 참여', 30, 'any', 'group', 'medium', 'social'),
('AXIS_SOCIAL', '손편지 쓰기', '소중한 사람에게 짧은 편지 한 장', 15, 'indoor', 'solo', 'low', 'social'),
('AXIS_SOCIAL', '같이 산책하기', '친구나 동료와 함께 나란히 걷기', 20, 'outdoor', 'group', 'low', 'social'),
('AXIS_SOCIAL', '카페에서 수다 떨기', '친한 사람과 카페에서 편하게 이야기', 30, 'outdoor', 'group', 'low', 'social'),
('AXIS_SOCIAL', '온라인 안부 돌리기', '오랜 친구에게 잘 지내? 한마디 보내기', 5, 'any', 'solo', 'low', 'social'),
('AXIS_SOCIAL', '같이 운동하기', '친구와 함께 운동이나 러닝', 30, 'outdoor', 'group', 'medium', 'social'),
('AXIS_SOCIAL', '맛집 같이 가기', '가고 싶던 맛집에 누군가와 함께', 30, 'outdoor', 'group', 'low', 'social'),
('AXIS_SOCIAL', '사진 찍어주기', '거리에서 누군가의 사진을 찍어주기', 5, 'outdoor', 'group', 'low', 'social'),
('AXIS_SOCIAL', '고민 들어주기', '주변 사람의 이야기에 귀 기울이기', 20, 'any', 'group', 'low', 'social'),
('AXIS_SOCIAL', '집들이나 홈파티', '가까운 사람 초대해서 집에서 시간 보내기', 60, 'indoor', 'group', 'low', 'social');

-- AXIS_INTELLECTUAL (지적 성장) +12개
INSERT INTO activity_catalog (target_axis, title, description, duration_min, place_type, social_type, intensity, category) VALUES
('AXIS_INTELLECTUAL', '팟캐스트 듣기', '출퇴근길에 관심 분야 팟캐스트 청취', 20, 'any', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', 'TED 한 편 보기', '영감을 주는 TED 강연 시청', 15, 'indoor', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '뉴스레터 읽기', '관심 분야 뉴스레터 한 편 정독', 10, 'any', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '외국어 단어 5개 외우기', '영어, 일본어 등 하루 5단어 암기', 10, 'any', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '블로그 글 쓰기', '오늘 배운 것 짧게 정리해서 포스팅', 20, 'indoor', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '관심 분야 뉴스 읽기', 'IT, 경제, 문화 등 기사 2~3개 읽기', 10, 'any', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '새 앱 써보기', '요즘 인기 있는 앱 하나 설치해보기', 15, 'any', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '보드게임 하기', '친구나 가족과 함께 두뇌 게임', 30, 'indoor', 'group', 'low', 'growth'),
('AXIS_INTELLECTUAL', '위키피디아 서핑', '궁금한 주제 하나 깊이 읽어보기', 15, 'any', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '강연 듣기', '오프라인이나 온라인 강연 참석', 30, 'any', 'solo', 'low', 'growth'),
('AXIS_INTELLECTUAL', '코딩 문제 하나 풀기', '알고리즘이나 코딩 챌린지 도전', 20, 'indoor', 'solo', 'medium', 'growth'),
('AXIS_INTELLECTUAL', '마인드맵 그리기', '관심 주제를 마인드맵으로 정리', 15, 'indoor', 'solo', 'low', 'growth');

-- AXIS_SPIRITUAL (내면 평화) +12개
INSERT INTO activity_catalog (target_axis, title, description, duration_min, place_type, social_type, intensity, category) VALUES
('AXIS_SPIRITUAL', '하늘 사진 찍기', '오늘의 하늘을 스마트폰으로 한 장 남기기', 5, 'outdoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '좋아하는 문구 필사', '마음에 드는 글귀를 손으로 천천히 쓰기', 15, 'indoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '자연 소리 듣기', '빗소리, 새소리, 파도소리 틀어놓기', 10, 'indoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '5분 눈감고 쉬기', '아무 생각 없이 눈 감고 가만히 있기', 5, 'indoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '촛불 명상', '촛불 켜고 불꽃 바라보며 명상하기', 10, 'indoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '조용한 공간 방문', '절, 성당, 도서관 등 고요한 곳 가보기', 30, 'outdoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '좋아하는 곳에서 멍때리기', '공원 벤치, 카페 창가에서 가만히 앉기', 15, 'any', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '별 보기', '밤에 잠깐 밖에 나가 별 올려다보기', 10, 'outdoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '숨 고르기 운동', '4초 들이쉬고 7초 참고 8초 내쉬기', 5, 'indoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '아날로그 활동 하기', '종이에 그림 그리기, 색칠하기', 20, 'indoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '오늘의 한 줄 쓰기', '오늘 하루를 한 문장으로 정리해보기', 5, 'indoor', 'solo', 'low', 'mindful'),
('AXIS_SPIRITUAL', '감사 목록 작성', '감사한 사람이나 일 목록 만들기', 10, 'indoor', 'solo', 'low', 'mindful');

-- AXIS_OCCUPATIONAL (직업 만족) +12개
INSERT INTO activity_catalog (target_axis, title, description, duration_min, place_type, social_type, intensity, category) VALUES
('AXIS_OCCUPATIONAL', '이메일 정리 10분', '안 읽은 메일 정리하고 불필요한 것 삭제', 10, 'indoor', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '내일 할 일 미리 적기', '퇴근 전 내일 계획 세우기', 5, 'indoor', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '업무 환경 정리', '책상 위, 모니터, 파일 깔끔하게 정리', 15, 'indoor', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '새 툴 써보기', '업무 효율 높이는 새 도구 탐색해보기', 20, 'indoor', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '포트폴리오 업데이트', '최근 작업물이나 성과 추가하기', 20, 'indoor', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '네트워킹 한 건', '링크드인 연결이나 커피챗 신청하기', 15, 'any', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '회고 5분', '이번 주 잘한 것, 개선할 것 짧게 정리', 5, 'indoor', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '점심시간 제대로 쓰기', '일 생각 말고 점심시간에 제대로 쉬기', 30, 'any', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '업무 자동화 하나', '반복 작업 하나를 자동화해보기', 20, 'indoor', 'solo', 'medium', 'work'),
('AXIS_OCCUPATIONAL', '동료와 커피챗', '업무 외 편한 이야기 나누기', 15, 'any', 'group', 'low', 'work'),
('AXIS_OCCUPATIONAL', '성장 일기 쓰기', '이번 주 배운 것 한 줄로 정리', 5, 'indoor', 'solo', 'low', 'work'),
('AXIS_OCCUPATIONAL', '퇴근 후 루틴 만들기', '일과 생활 전환을 위한 루틴 설정', 10, 'indoor', 'solo', 'low', 'work');


-- ── 확인 쿼리 ────────────────────────────────────────────────
SELECT target_axis, count(*) as cnt FROM activity_catalog GROUP BY target_axis ORDER BY target_axis;
