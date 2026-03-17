"""activity_catalog — DB와 동일한 36개 활동 (in-memory mirror)
activity_id는 V7 마이그레이션 INSERT 순서 기준 (1-based)
"""
from dataclasses import dataclass, field


@dataclass
class Activity:
    activity_id: int
    target_axis: str
    title: str
    description: str = ""
    # pipeline 호환 필드
    duration_bucket: int = 15   # 분 단위 소요 시간
    place: str = "any"          # "indoor" | "outdoor" | "any"
    social: str = "solo"        # "solo" | "group" | "any"
    is_active: bool = True

    @property
    def mood_target(self) -> str:
        """pipeline 호환: target_axis 별칭"""
        return self.target_axis

    @property
    def category(self) -> str:
        """pipeline 호환: target_axis 별칭"""
        return self.target_axis

    @property
    def item_id(self) -> str:
        """pipeline 호환: str 형 activity_id"""
        return str(self.activity_id)


# pipeline.py 가 import 하는 Item 별칭
Item = Activity


CATALOG: list[Activity] = [
    # 안정감 (stability) — ID 1~6
    Activity(1,  "stability",   "4-7-8 호흡법",       "4초 들숨·7초 정지·8초 날숨 5세트. 긴장 해소에 즉효.",        duration_bucket=5,  place="indoor",  social="solo"),
    Activity(2,  "stability",   "바디스캔 명상",       "발끝부터 머리까지 신체 감각에 집중하는 20분 명상.",            duration_bucket=20, place="indoor",  social="solo"),
    Activity(3,  "stability",   "2분 냉수 샤워",       "따뜻한 물로 시작해 마지막 30초 냉수. 신경계 안정.",            duration_bucket=5,  place="indoor",  social="solo"),
    Activity(4,  "stability",   "취침 준비 루틴",      "조명 낮추기→핸드폰 끄기→10분 스트레칭→취침.",                 duration_bucket=25, place="indoor",  social="solo"),
    Activity(5,  "stability",   "촛불 집중 명상",      "촛불 하나 켜고 5분간 불꽃만 바라보기. 잡념 차단.",             duration_bucket=10, place="indoor",  social="solo"),
    Activity(6,  "stability",   "15분 천천히 걷기",    "스마트폰 없이 주변 소리에 집중하며 걷기.",                     duration_bucket=15, place="outdoor", social="solo"),
    # 성취감 (achievement) — ID 7~12
    Activity(7,  "achievement", "감사일기 3줄 쓰기",   "오늘 감사한 것 3가지를 천천히 적기.",                          duration_bucket=10, place="indoor",  social="solo"),
    Activity(8,  "achievement", "방 정리 15분",        "책상·침대 주변 빠른 정리.",                                    duration_bucket=15, place="indoor",  social="solo"),
    Activity(9,  "achievement", "30분 딥워크 세션",    "타이머 30분, 알림 끄고 중요한 작업 하나에 집중.",              duration_bucket=30, place="indoor",  social="solo"),
    Activity(10, "achievement", "15분 스킬 연습",      "배우고 싶은 것(악기·그림·코딩) 15분 집중 연습.",               duration_bucket=15, place="any",     social="solo"),
    Activity(11, "achievement", "이메일 받은함 정리",  "읽지 않은 메일 분류·답장·삭제. 완료 후 뿌듯함.",               duration_bucket=15, place="indoor",  social="solo"),
    Activity(12, "achievement", "플래시카드 10분 복습","Anki로 외우고 싶은 것 빠른 복습.",                              duration_bucket=10, place="indoor",  social="solo"),
    # 활력 (energy) — ID 13~18
    Activity(13, "energy",      "10분 HIIT",           "버피·점프스쿼트·마운틴클라이머 인터벌.",                       duration_bucket=10, place="any",     social="solo"),
    Activity(14, "energy",      "축구 드리블 루틴",    "공 하나로 할 수 있는 드리블·슈팅 루틴 15분.",                  duration_bucket=15, place="outdoor", social="solo"),
    Activity(15, "energy",      "자전거 30분 라이딩",  "동네 한 바퀴. 경로는 매번 조금씩 바꿔보기.",                   duration_bucket=30, place="outdoor", social="solo"),
    Activity(16, "energy",      "줄넘기 5분",          "리듬에 맞춰 5분 줄넘기. 없으면 제자리 뛰기 대체.",             duration_bucket=5,  place="outdoor", social="solo"),
    Activity(17, "energy",      "햇빛 산책 10분",      "오전에 10분 햇빛 아래 걷기. 세로토닌 분비 촉진.",              duration_bucket=10, place="outdoor", social="solo"),
    Activity(18, "energy",      "냉수 세안 + 기지개",  "냉수로 세안하고 전신 기지개 3세트. 즉각적 활성화.",             duration_bucket=5,  place="indoor",  social="solo"),
    # 유대감 (connection) — ID 19~24
    Activity(19, "connection",  "친구에게 전화하기",   "오랫동안 연락 못한 친구 1명에게 10분 전화.",                   duration_bucket=10, place="any",     social="group"),
    Activity(20, "connection",  "마이크로 자원봉사",   "동네 SNS에서 10분짜리 도움 요청 찾아 응답.",                   duration_bucket=10, place="outdoor", social="group"),
    Activity(21, "connection",  "감사 메시지 보내기",  "오늘 고마웠던 사람 1명에게 짧은 메시지 전송.",                 duration_bucket=5,  place="any",     social="group"),
    Activity(22, "connection",  "친구에게 음성 메시지","텍스트 대신 30초 음성 메시지로 안부 전하기.",                  duration_bucket=5,  place="any",     social="group"),
    Activity(23, "connection",  "온라인 보드게임",     "친구 또는 가족과 30분 온라인 보드게임.",                        duration_bucket=30, place="indoor",  social="group"),
    Activity(24, "connection",  "주변인 3명 칭찬하기", "오늘 만난 사람들에게 진심 어린 칭찬 한 마디씩.",               duration_bucket=5,  place="any",     social="group"),
    # 즐거움 (joy) — ID 25~30
    Activity(25, "joy",         "댄스 플레이리스트 챌린지", "좋아하는 노래 3곡에 맞춰 자유롭게 몸 흔들기.",            duration_bucket=15, place="indoor",  social="solo"),
    Activity(26, "joy",         "추억의 플레이리스트", "학창시절에 듣던 노래 모아 재생.",                               duration_bucket=15, place="indoor",  social="solo"),
    Activity(27, "joy",         "포토 산책",           "오늘의 색을 테마로 사진 찍으며 걷기.",                          duration_bucket=20, place="outdoor", social="solo"),
    Activity(28, "joy",         "웹툰 1화 읽기",       "즐기던 웹툰 1화. 가벼운 즐거움으로 기분 환기.",                duration_bucket=10, place="indoor",  social="solo"),
    Activity(29, "joy",         "좋아하는 간식 음미하기","좋아하는 간식을 천천히, 핸드폰 없이 오감으로 즐기기.",       duration_bucket=10, place="indoor",  social="solo"),
    Activity(30, "joy",         "재미있는 영상 10분",  "좋아하는 예능·코미디 클립 10분 시청.",                          duration_bucket=10, place="indoor",  social="solo"),
    # 여유 (ease) — ID 31~36
    Activity(31, "ease",        "책상 스트레칭 루틴",  "어깨·목·허리 위주 10분 스트레칭.",                             duration_bucket=10, place="indoor",  social="solo"),
    Activity(32, "ease",        "소설 20페이지 읽기",  "장르 무관. 판타지·추리·로맨스 중 지금 끌리는 것으로.",          duration_bucket=20, place="indoor",  social="solo"),
    Activity(33, "ease",        "단편 다큐 시청",      "30분 이내 단편 다큐.",                                          duration_bucket=30, place="indoor",  social="solo"),
    Activity(34, "ease",        "반신욕 20분",         "38~40도 물에 20분 반신욕. 전신 이완과 수면 질 개선.",           duration_bucket=25, place="indoor",  social="solo"),
    Activity(35, "ease",        "클래식/재즈 음악 감상","좋아하는 악기 음악을 눈 감고 15분. 머릿속 소음 차단.",        duration_bucket=15, place="indoor",  social="solo"),
    Activity(36, "ease",        "자연 소리 휴식",      "빗소리·파도 소리·숲 소리 틀고 10분 아무것도 안 하기.",         duration_bucket=10, place="indoor",  social="solo"),
]

CATALOG_MAP: dict[int, Activity] = {a.activity_id: a for a in CATALOG}
# 문자열 item_id 기반 맵 (pipeline.py 호환)
CATALOG_MAP_STR: dict[str, Activity] = {str(a.activity_id): a for a in CATALOG}
# 하위 호환 별칭
CATALOG_MAP_BY_ITEM_ID: dict[str, Activity] = CATALOG_MAP_STR

AXIS_MAP: dict[str, list[Activity]] = {}
for _a in CATALOG:
    AXIS_MAP.setdefault(_a.target_axis, []).append(_a)
