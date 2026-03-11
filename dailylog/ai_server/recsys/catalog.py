"""아이템 카탈로그 — Backend DB와 동일한 20개 아이템 (in-memory mirror)"""
from dataclasses import dataclass

@dataclass
class Item:
    item_id: str; title: str; desc: str; category: str
    duration_bucket: int; place: str; social: str
    intensity: str; mood_target: str; is_active: bool = True

CATALOG = [
    Item("breathing-5min",       "4-7-8 호흡법",           "4초 들숨·7초 정지·8초 날숨 5세트.",        "명상", 5,  "indoor",  "solo",     "low",  "stability"),
    Item("journaling-reflect",   "감사일기 3줄 쓰기",       "감사한 것 3가지를 천천히 적기.",             "독서", 10, "indoor",  "solo",     "low",  "stability"),
    Item("stretching-desk",      "책상 스트레칭 루틴",       "어깨·목·허리 위주 10분.",                   "운동", 10, "indoor",  "solo",     "low",  "stability"),
    Item("walk-slow-15",         "15분 천천히 걷기",         "스마트폰 없이 주변 소리에 집중.",            "산책", 15, "outdoor", "solo",     "low",  "stability"),
    Item("meditation-body-scan", "바디스캔 명상",            "발끝부터 머리까지 신체 감각 집중 20분.",     "명상", 20, "indoor",  "solo",     "low",  "stability"),
    Item("room-tidy-15",         "방 정리 15분",             "책상·침대 주변 빠른 정리.",                  "정리", 15, "indoor",  "solo",     "low",  "stability"),
    Item("soccer-15min-routine", "축구 드리블 15분 루틴",    "드리블·슈팅 루틴.",                          "운동", 15, "outdoor", "solo",     "high", "vitality"),
    Item("hiit-10min",           "10분 HIIT",               "버피·점프스쿼트·마운틴클라이머.",             "운동", 10, "indoor",  "solo",     "high", "vitality"),
    Item("dance-playlist",       "댄스 플레이리스트 챌린지", "노래 3곡에 맞춰 자유롭게.",                  "운동", 15, "indoor",  "solo",     "med",  "vitality"),
    Item("cycling-30",           "자전거 30분 라이딩",       "동네 한 바퀴.",                              "운동", 30, "outdoor", "solo",     "med",  "vitality"),
    Item("reading-novel-20",     "소설 20페이지 읽기",       "장르 무관.",                                 "독서", 20, "indoor",  "solo",     "low",  "vitality"),
    Item("new-recipe-cook",      "새 레시피 도전",           "북마크 레시피 하나 실제로 만들기.",           "공부", 30, "indoor",  "any",      "med",  "vitality"),
    Item("call-friend",          "친구에게 전화하기",        "오랫동안 연락 못한 친구 10분 전화.",          "대화", 15, "any",     "together", "low",  "satisfaction"),
    Item("movie-short-doc",      "단편 다큐 시청",           "30분 이내 단편 다큐.",                        "영화", 30, "indoor",  "any",      "low",  "satisfaction"),
    Item("letter-to-future-me",  "미래의 나에게 편지",       "1년 후 나에게 하고 싶은 말.",                 "독서", 15, "indoor",  "solo",     "low",  "satisfaction"),
    Item("playlist-memory",      "추억의 플레이리스트",      "학창시절 노래 모아 재생.",                    "영화", 10, "indoor",  "solo",     "low",  "satisfaction"),
    Item("volunteer-micro",      "마이크로 자원봉사",        "동네 SNS 10분짜리 도움 응답.",                "대화", 10, "any",     "together", "low",  "satisfaction"),
    Item("photo-walk",           "포토 산책",                "오늘의 색 테마로 사진 찍으며 걷기.",           "산책", 20, "outdoor", "solo",     "low",  "satisfaction"),
    Item("study-10min-flashcard","플래시카드 10분 복습",     "Anki로 빠른 복습.",                           "공부", 10, "indoor",  "solo",     "low",  "satisfaction"),
    Item("gratitude-share",      "감사 메시지 보내기",       "고마웠던 사람 1명에게 짧은 메시지.",           "대화", 5,  "any",     "together", "low",  "satisfaction"),
]
CATALOG_MAP = {i.item_id: i for i in CATALOG}
