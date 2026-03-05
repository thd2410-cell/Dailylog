---
title: "Course: 【한글자막】 Docker & Kubernetes : 실전 가이드 | Udemy"
description: >-
  Docker, Docker Compose, 다중 컨테이너 프로젝트, Deployment 및 Kubernetes에 대한 모든 것을 기초부터
  배워보세요!
author: Udemy
source: >-
  https://www.udemy.com/course/docker-kubernetes-2022/learn/lecture/30289508#overview
created: "2026-02-26"
tags:
  - hover-notes
  - udemy
---

![00:03:51](hover-notes-images/screenshot-01KJBME6J3R7FYPH6GXVAHR0NF.png)
[00:03:51](https://www.udemy.com/course/docker-kubernetes-2022/learn/lecture/30289508#overview)
## Docker 핵심 사항
- 도커는 **이미지**와 **컨테이너**가 핵심.
- **이미지**는 컨테이너를 만들기 위한 **템플릿** 또는 **블루프린트**.
- 하나의 이미지를 기반으로 여러 개의 컨테이너를 만들 수 있음.
- 다양한 컨테이너를 위해 여러 이미지를 사용할 수도 있음.
- 컨테이너는 이미지 위에 **읽기/쓰기 레이어**를 추가하여 실행됨.
- **이미지**는 여러 **읽기 전용(read-only) 레이어**로 구성되며, 애플리케이션 코드와 환경을 저장.
- **컨테이너**는 이 이미지 레이어들 위에 **읽기/쓰기(read-write) 레이어**가 더해진 형태로 동작.
- 이미지와 컨테이너는 역할을 분담하여 작업 효율성을 높임.
- 동일한 애플리케이션을 실행하는 여러 컨테이너도 시스템 자원을 적게 사용하며, 서로 **격리된 환경**에서 실행 가능.
- 이미지는 `docker pull`로 다운로드하거나, `Dockerfile`과 `docker build` 명령으로 생성 가능.
- `Dockerfile`은 새 이미지를 빌드하는 데 사용됨.
- `Dockerfile` 구조:
- 베이스 이미지 사용 (예: `FROM node:14`).
- 이미지를 구성하는 명령들 포함:
    - 이미지에 복사할 내용 지정.
    - 환경 설정 방법 제어.
- `CMD` (command) : 컨테이너 실행 시 실행할 명령 지정.
## Dockerfile 추가 설명
- `Dockerfile` 내의 모든 명령어는 **레이어**를 생성.
- **이미지**는 여러 **레이어**로 구성.
- 레이어 구조는 빌드 속도 최적화 (캐싱) 및 재사용성 향상에 기여.
- Docker는 레이어를 캐싱하므로, 변경 사항이 없으면 레이어를 다시 실행할 필요가 없음.
- Node 기반 이미지를 공유하는 경우, Docker는 해당 Node 이미지가 이미 존재하는지 확인하고 효율적으로 연결 가능.
- `docker run` 명령으로 이미지를 기반으로 컨테이너 실행.
- `docker run` 명령어에 다양한 옵션과 플래그 설정 가능.
- `--it`: 컨테이너를 인터랙티브하게 만듦 (애플리케이션에 입력 가능).
- `--name`: 컨테이너 이름 지정.
- `--rm`: 컨테이너가 중지되면 자동으로 제거.
- `docker run --help`로 사용 가능한 모든 옵션 확인 가능.
- 자주 사용되는 옵션과 거의 사용되지 않는 옵션이 있음.
- 교육 과정에서 더 많은 옵션들을 살펴볼 예정.
### 컨테이너 관리
- 컨테이너 관련 명령:
    - `docker ps`: 컨테이너 **목록** 확인.
    - `docker rm`: 컨테이너 **제거**.
    - `docker stop/start`: 컨테이너 **중지/시작**.
### 이미지 관리
- 이미지 관련 명령:
    - `docker images`: 이미지 **목록** 확인.
    - `docker rmi`: 이미지 **제거**.
    - `docker image prune`: 사용하지 않는 이미지 정리.
    - `docker push/pull`: 이미지 **공유** (예: Docker Hub).
- Docker의 핵심 개념들을 명확히 이해해야 함.
    - 이해가 부족하면 관련 강의 다시 시청.
### 컨테이너 관리 (추가)
- `docker ps`: 컨테이너 **목록** 확인.
- `docker rm`: 컨테이너 **제거**.
- `docker stop/start`: 컨테이너 **중지/시작**.
### 이미지 관리 (추가)
- `docker images`: 이미지 **목록** 확인.
- `docker rmi`: 이미지 **제거**.
- `docker image prune`: 사용하지 않는 이미지 정리.
- `docker push/pull`: 이미지 **공유** (Docker Hub).
- 컨테이너는 다양한 옵션/플래그로 구성 가능.
- 이미지는 `docker pull` 또는 `Dockerfile`과 `docker build`로 생성.
- 이미지는 여러 레이어로 구성되어 빌드 속도 및 재사용성 최적화.
### 컨테이너 관리 (추가)
- 이 모듈에서 논의된 핵심 개념들을 명확히 이해해야 함.
- 이해가 안 되면 관련 강의 다시 시청.
- Docker Hub 사용.
- 이 모듈에서 찾을 수 있는 과제(assignment)를 살펴볼 것. 좋은 연습이 될 것임.
- 이 모듈의 마지막 강의에 첨부된 파일에 핵심 명령어와 개념이 포함된 치트 시트 ZIP 파일이 있을 것임.