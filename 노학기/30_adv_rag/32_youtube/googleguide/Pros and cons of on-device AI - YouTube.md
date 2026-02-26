---
title: Pros and cons of on-device AI - YouTube
description: >-
  Introducing hybrid on device inference using Firebase AI logic →
  https://goo.gle/4qU3KmzBuild hybrid experiences with on device and cloud
  hosted models → htt...
author: device AI - YouTube
source: >-
  https://www.youtube.com/watch?v=-mbmImVarhE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=3
created: "2026-02-26"
tags:
  - hover-notes
  - youtube
---

![00:00:17](hover-notes-images/screenshot-01KJD9SDTTYE0DDQ7JNR7EPRW1.png)
[00:00:17](https://www.youtube.com/watch?v=-mbmImVarhE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=3&t=17.111074s)

![00:01:04](hover-notes-images/screenshot-01KJD9TW38JZZS1TT7PX4DKQQ8.png)
[00:01:04](https://www.youtube.com/watch?v=-mbmImVarhE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=3&t=64.48695s)

![00:01:52](hover-notes-images/screenshot-01KJD9WAZV5B1EWQYY9VK639XX.png)
[00:01:52](https://www.youtube.com/watch?v=-mbmImVarhE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=3&t=112.501535s)

![00:04:39](hover-notes-images/screenshot-01KJDA0MMKQ83EEY5TYTFG19TJ.png)
[00:04:39](https://www.youtube.com/watch?v=-mbmImVarhE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=3&t=279.912469s)

![00:04:01](hover-notes-images/screenshot-01KJD9ZNRFKHWADKZ8THXEVYEV.png)
[00:04:01](https://www.youtube.com/watch?v=-mbmImVarhE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=3&t=241.962345s)

![00:04:42](hover-notes-images/screenshot-01KJDA0Q3YD8WVBY3GY3DXCNK3.png)
[00:04:42](https://www.youtube.com/watch?v=-mbmImVarhE&list=PLIivdWyY5sqLvGdVLJZh2EMax97_T-OIB&index=3&t=282.953481s)
- **On-device AI (Edge AI)**: 서버에 매번 요청하지 않고 AI 애플리케이션 실행.
- 기존 시리즈: 대부분의 코드가 서버에서 실행되는 애플리케이션 위주로 다룸. (모델 호출, AI 사용 포함)
- 예시: 웹사이트, 백엔드 데이터 파이프라인.
- **On-device AI** 정의: AI 에이전트/앱과 모델이 *동일한 디바이스*에서 실행됨. 웹 엔드포인트, 폰 앱, 임베디드 장치(로봇) 등에서 사용 가능. AI 모델이 디바이스 내에서 직접 돌아가는 형태.
- **On-device AI**: 애플리케이션과 모델이 *같은 디바이스*에서 실행.
- 서버에 있는 모델을 호출하는 대신, 디바이스에 있는 모델을 사용.
### On-device 모델의 장점
- 명백한 장점: **개인 정보 보호** (데이터가 디바이스를 벗어나지 않음).
- **Latency (지연 시간)** 감소: 서버와의 통신 불필요.
- **개인 정보 보호**: 데이터가 디바이스 내에 보관.
- **보안**: 데이터 유출 위험 감소.
- **비용**: 원격 모델 호출 시 토큰 비용 발생 가능. 자체 엔드포인트 사용 시에도 데이터 송수신 비용 발생.
### On-device 모델의 제약 사항
- 주요 제약 사항 2가지: 모델 크기, 컨텍스트 크기 (서로 연관됨).
- 현재 On-device에서 실행 가능한 모델:
- 컨텍스트 크기 작음.
- 파라미터 수 적음.
- 파라미터와 컨텍스트 제한:
- 사용 가능한 프롬프트 종류 제한.
- 모델이 성공적인 작업 종류 제한.
- 모델별 제한:
- 작은 이미지 처리 가능.
- 제한된 컨텍스트 윈도우: 특정 요약 작업에 덜 유용.
### On-device 모델의 제약 사항 (계속)
- 추가적인 제약 사항: **패키지/다운로드 크기**, 필요한 **연산 능력**.
- On-device 모델 데모는 작고, 특정 작업을 위해 설계되었음.
- 일반적인 사용 사례에 적합하지 않을 수 있음.
### On-device 모델의 제약 사항 (추가) (계속)
- On-device 모델은 애플리케이션 번들의 일부로 포함될 수 있음 (웹 페이지 다운로드, 모바일 앱 다운로드).
- 열악한 네트워크 환경 (캠핑, 실내)에서는 다운로드 시간이 문제가 될 수 있으며, 원격 모델 호출이 선호될 수 있음.
- 최신 버전의 디바이스/소프트웨어만 내장 모델을 지원할 수 있음.
- 모든 사용자가 AI 경험을 활용하거나 앱을 실행할 수 있는 것은 아님.
- On-device 모델은 특정 파라미터 내에서만 사용 가능.
- On-device AI 툴의 성능은 디바이스에 따라, 그리고 빠르게 변화함.
- 개발자는 앱이 실행될 환경에서 지원되는 사항을 확인해야 함.
- 로컬 모델은 일부 사용 사례에서만 활용 가능. 모든 경우에 사용 가능한 것은 아님.
- 로컬 모델 사용의 또 다른 과제는, 모델이 특정 디바이스에 종속적이라는 점.
### 하이브리드 AI 접근 방식
- On-device 모델과 원격 모델(API를 통해)을 *함께* 사용하는 방식.
- 필요에 따라 로컬 모델과 원격 모델 간 전환 용이.
- 단일 애플리케이션 내에서 두 모델 동시 사용 가능.
- Firebase AI Logic 등의 도구를 사용하여 더 쉽게 구현 가능.

> 프롬프트 및 애플리케이션의 특정 부분에 따라 모델 선택.description 박스에 추가 정보 링크.
- On-device 모델은 속도, 개인 정보 보호, 비용 이점 때문에 일부 사용 사례에 적합.
- 사용 사례를 확인하여 적합한지 검토해야 함.
- On-device AI는 빠르게 변화하는 신기술.