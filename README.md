# 길드로그 · 게임 커뮤니티 웹사이트

React, Spring Boot, MySQL로 게임별 공략·정보를 나누는 풀스택 수업 프로젝트다. 메인에서 게임을 고르면 게시글을 검색할 수 있다. 로그인한 회원은 글과 댓글을 쓰고 좋아요를 남긴다.

## Windows에서 처음 실행하기

**준비물** · Python 3과 Docker Desktop(Docker Compose v2 포함). Docker Desktop에서 Linux 컨테이너 엔진을 시작한다. 첫 실행은 이미지와 라이브러리를 내려받으므로 인터넷 연결이 필요하다.

1. ZIP을 압축 해제한다. `start.py`와 `compose.yaml`이 함께 보이는 폴더에서 터미널을 연다.
2. 아래 명령으로 초기 설정을 만들고 MySQL·Spring Boot·React 웹 서버를 시작한다.

   ```powershell
   py start.py
   ```

   Windows에서 Python 명령이 `python`으로 등록되어 있으면 `python start.py`를 사용한다. macOS와 Linux에서는 `python3 start.py`를 사용한다.
3. 모든 서비스가 준비되면 브라우저에서 **http://localhost:3000** 을 연다. 처음에는 게임 세 개가 등록되어 있다. 게시글은 직접 작성하거나 아래의 예시 글을 넣을 수 있다.
4. 일반 회원은 화면에서 직접 가입한다. 관리자 이메일과 첫 비밀번호는 자동 생성된 `.env` 파일의 `ADMIN_EMAIL`과 `ADMIN_PASSWORD`에서 확인한다. 관리자 로그인 후 상단의 **관리** 메뉴를 연다. `.env`에는 개인별 로컬 자격 정보가 들어 있고 Git 제외 목록에 등록되어 있다.

**선택 · 예시 글 세 편 등록**

```powershell
py tools/demo.py
```

실행 중인 로컬 서버의 실제 API로 게임별 예시 글을 등록한다. 같은 관리자가 이미 등록한 같은 제목의 글은 건너뛴다.

## 실행 관리

| 작업 | 명령 또는 조치 |
|---|---|
| 중지 | `docker compose down` |
| 같은 데이터로 다시 실행 | `py start.py` |
| 상태 확인 | `docker compose ps` |
| 원인 확인 | `docker compose logs --tail=80 db backend frontend` |
| 기본 포트가 사용 중일 때 | `.env`에서 `WEB_PORT=3001`로 바꾼 뒤 다시 실행하고 터미널에 나온 주소를 연다. |

일반 종료 시 MySQL의 이름 있는 볼륨에 데이터가 유지된다. `start.py`는 기존 `.env`를 보존한다. 수업용 개발 단계에서 테이블은 JPA 엔티티로부터 생성·갱신된다.

## 오늘 따라 할 시연

일반 회원 A로 가입하고 **리그 오브 레전드 → 글쓰기 → 공략**에서 글을 등록한다. 마이페이지에서 제목을 바꾼다. 시크릿 창에서 회원 B로 가입해 같은 글을 본문 단어로 검색하고 댓글과 좋아요를 남긴다. 관리자 계정으로 해당 댓글을 삭제한다. 시연할 때 두 회원을 다른 브라우저 창이나 세션에 둔다.

## 폴더 안내

| 파일·폴더 | 용도 |
|---|---|
| [docs/개발계획.md](docs/개발계획.md) | 4주 운영안, 첫날 과업, 벤치마킹, 역할, 인수 기준. Notion에 Markdown으로 가져올 수 있다. |
| [docs/설계.md](docs/설계.md) | 시스템 아키텍처, ERD, 주요 기능 구조도, REST API 목록. GitHub에서 Mermaid 도식이 표시된다. |
| [docs/검증.md](docs/검증.md) | 실행 환경, 통과한 시나리오, 팀원 PC에서 확인할 항목 |
| frontend/src | pages(페이지), components(공통 UI), api(서버 통신), hooks(공통 훅), routes(화면 이동), styles·assets·utils |
| backend/src/main/java/com/gamecommunity | member, game, board, post, comment, like, admin 도메인과 config, security, common 패키지 |
| backend/src/test | 가입·권한, 콘텐츠 동작과 정렬에 대한 자동화된 통합 테스트 |
| compose.yaml · start.py | MySQL·API·웹 서비스 연결과 로컬 환경 초기화 |

## 원하는 기능의 코드는 어디에 있나요?

| 수정하고 싶은 기능 | React에서 시작할 파일 | Spring Boot에서 시작할 파일 |
|---|---|---|
| 회원가입·로그인 | pages/SignupPage.jsx, pages/LoginPage.jsx | member/controller/AuthController.java |
| 게임 선택·게시판 목록 | pages/GamePage.jsx, pages/BoardPage.jsx | game/controller/GameController.java, board/controller/BoardController.java |
| 글 작성·수정·상세 | pages/PostWritePage.jsx, pages/PostDetailPage.jsx | post/controller/PostController.java |
| 댓글·좋아요 | components/CommentSection.jsx, pages/PostDetailPage.jsx | comment/controller/CommentController.java, like/controller/LikeController.java |
| 내 글·인기글 | pages/MyPage.jsx, pages/PopularPage.jsx | post/service/PostService.java |
| 운영자 관리 | pages/AdminPage.jsx | admin/controller/AdminController.java, admin/service/AdminService.java |

위의 상대 경로는 각각 `frontend/src/`와 `backend/src/main/java/com/gamecommunity/` 기준이다. 게시판 목록의 검색 조건은 `board/repository/BoardPostQueries.java`에서, 주간 인기글 정렬은 `post/repository/PostRepository.java`에서 확인한다. 게임당 게시판 한 개이므로 두 도메인이 같은 Game 엔티티를 사용한다. 좋아요 등록과 취소는 요청 경로와 로그인 정보만 필요하며 별도의 입력 DTO를 두지 않는다.

## 코드를 수정하고 확인하기

- 백엔드는 JDK 17을 사용한다. `backend` 폴더에서 Windows PowerShell은 `.\gradlew.bat test bootJar`, macOS·Linux는 `./gradlew test bootJar`를 실행한다. Gradle은 Wrapper가 내려받으며 실행 JAR는 `backend/build/libs/`에 생성된다. 자동 테스트에 쓰는 H2와 앱이 글을 저장하는 MySQL을 각각 검증할 수 있다.
- 프론트엔드는 Node.js 22.12 이상에서 `frontend` 폴더로 이동해 `npm ci`, `npm run build`를 차례로 실행한다. `npm run dev`는 로컬 개발 서버를 띄우고 API 요청을 localhost:8080으로 전달한다. 기본 Compose 구성은 웹 앞단만 외부에 노출하므로, 전체 기능을 빠르게 확인할 때는 `py start.py`로 다시 빌드한다.
- 회의록에는 결정한 규칙과 담당자를 적고, GitHub PR에는 재현 순서와 확인 화면을 붙인다. 교수자 열람용 Notion에는 제출 커밋과 시연 자료를 정리한다.
