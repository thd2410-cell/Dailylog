-- V2__seed_items.sql
-- 아이템 카탈로그 시드 (idempotent)

INSERT INTO items (item_id, title, description, category, duration_bucket, place, social, intensity, mood_target, is_active) VALUES
  ('breathing-5min',       '4-7-8 호흡법',           '4초 들숨·7초 정지·8초 날숨 5세트. 긴장 해소에 즉효.',      '명상', 5,  'indoor',  'solo',     'low',  'stability',    true),
  ('journaling-reflect',   '감사일기 3줄 쓰기',       '오늘 감사한 것 3가지를 천천히 적기.',                      '독서', 10, 'indoor',  'solo',     'low',  'stability',    true),
  ('stretching-desk',      '책상 스트레칭 루틴',       '어깨·목·허리 위주 10분 스트레칭.',                        '운동', 10, 'indoor',  'solo',     'low',  'stability',    true),
  ('walk-slow-15',         '15분 천천히 걷기',         '스마트폰 없이 주변 소리에 집중하며 걷기.',                 '산책', 15, 'outdoor', 'solo',     'low',  'stability',    true),
  ('meditation-body-scan', '바디스캔 명상',            '발끝부터 머리까지 신체 감각에 집중하는 20분 명상.',        '명상', 20, 'indoor',  'solo',     'low',  'stability',    true),
  ('room-tidy-15',         '방 정리 15분',             '책상·침대 주변 빠른 정리.',                                '정리', 15, 'indoor',  'solo',     'low',  'stability',    true),
  ('soccer-15min-routine', '축구 드리블 15분 루틴',    '공 하나로 할 수 있는 드리블·슈팅 루틴.',                  '운동', 15, 'outdoor', 'solo',     'high', 'vitality',     true),
  ('hiit-10min',           '10분 HIIT',               '버피·점프스쿼트·마운틴클라이머 인터벌.',                   '운동', 10, 'indoor',  'solo',     'high', 'vitality',     true),
  ('dance-playlist',       '댄스 플레이리스트 챌린지', '좋아하는 노래 3곡에 맞춰 자유롭게 몸 흔들기.',            '운동', 15, 'indoor',  'solo',     'med',  'vitality',     true),
  ('cycling-30',           '자전거 30분 라이딩',       '동네 한 바퀴. 경로는 매번 조금씩 바꿔보기.',              '운동', 30, 'outdoor', 'solo',     'med',  'vitality',     true),
  ('reading-novel-20',     '소설 20페이지 읽기',       '장르 무관. 판타지·추리·로맨스 중 지금 끌리는 것으로.',    '독서', 20, 'indoor',  'solo',     'low',  'vitality',     true),
  ('new-recipe-cook',      '새 레시피 도전',           '북마크해둔 레시피 하나 오늘 실제로 만들어보기.',           '공부', 30, 'indoor',  'any',      'med',  'vitality',     true),
  ('call-friend',          '친구에게 전화하기',        '오랫동안 연락 못한 친구 1명에게 10분 전화.',              '대화', 15, 'any',     'together', 'low',  'satisfaction', true),
  ('movie-short-doc',      '단편 다큐 시청',           '30분 이내 단편 다큐.',                                    '영화', 30, 'indoor',  'any',      'low',  'satisfaction', true),
  ('letter-to-future-me',  '미래의 나에게 편지',       '1년 후 나에게 하고 싶은 말을 편지 형식으로 쓰기.',        '독서', 15, 'indoor',  'solo',     'low',  'satisfaction', true),
  ('playlist-memory',      '추억의 플레이리스트',      '학창시절에 듣던 노래 모아 재생.',                         '영화', 10, 'indoor',  'solo',     'low',  'satisfaction', true),
  ('volunteer-micro',      '마이크로 자원봉사',        '동네 SNS 그룹에서 10분짜리 도움 요청 찾아 응답.',         '대화', 10, 'any',     'together', 'low',  'satisfaction', true),
  ('photo-walk',           '포토 산책',                '오늘의 색을 테마로 사진 찍으며 걷기.',                    '산책', 20, 'outdoor', 'solo',     'low',  'satisfaction', true),
  ('study-10min-flashcard','플래시카드 10분 복습',     'Anki로 외우고 싶은 것 빠른 복습.',                        '공부', 10, 'indoor',  'solo',     'low',  'satisfaction', true),
  ('gratitude-share',      '감사 메시지 보내기',       '오늘 고마웠던 사람 1명에게 짧은 메시지 전송.',            '대화', 5,  'any',     'together', 'low',  'satisfaction', true)
ON CONFLICT (item_id) DO NOTHING;
