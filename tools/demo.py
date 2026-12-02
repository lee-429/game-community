"""Publish three optional example posts through the running local community API."""
import json
import os
from pathlib import Path
import sys
from urllib.error import HTTPError, URLError
from urllib.request import build_opener, HTTPRedirectHandler, ProxyHandler, Request

ROOT = Path(__file__).resolve().parents[1]
POSTS = {
    "league-of-legends": {
        "category": "GUIDE",
        "title": "용 싸움 전, 서포터와 함께 시야를 잡는 순서",
        "body": "용이 나오기 전에 먼저 미니맵을 보고 우리 팀이 강 쪽으로 움직일 수 있는지 확인하세요. "
                "바텀 미니언이 우리 포탑에 몰려 있다면 라인을 먼저 정리하고 합류 시점을 핑으로 알립니다.\n\n"
                "강 입구에서는 혼자 수풀로 들어가지 말고 가까운 아군과 같은 방향으로 이동하세요. "
                "용 둥지만 밝히면 상대가 어느 쪽에서 오는지 놓칠 수 있으니 진입로도 확인해 보세요. "
                "연습이 끝나면 리플레이에서 상대 정글러가 처음 보인 위치와 그때 우리 팀 위치를 비교해 보세요.",
    },
    "maplestory": {
        "category": "INFO",
        "title": "내 캐릭터에 맞는 사냥터 두 곳을 비교하는 기록법",
        "body": "후보 사냥터 두 곳에서 같은 캐릭터와 장비로 각각 5분씩 사냥해 보세요. "
                "시작과 끝의 경험치를 적고, 경험치 버프와 이벤트 효과도 같은 조건으로 맞춥니다.\n\n"
                "경험치 차이와 함께 복층을 오가는 횟수, 스킬이 닿지 않는 발판, 한 바퀴 돌고 기다린 시간을 적어 두세요. "
                "두 번째 사냥에서는 첫 번째와 순서를 바꿔 비교하면 동선에 익숙해진 영향을 살펴볼 수 있습니다. "
                "결과를 공유할 때는 직업과 이동기 사용 여부를 함께 적어 주세요.",
    },
    "valorant": {
        "category": "GUIDE",
        "title": "두 명이 함께 사이트를 되찾는 재진입 연습",
        "body": "사용자 설정 게임에서 한 명은 사이트 입구를 먼저 통과하고 다른 한 명은 곧바로 뒤를 따라가 보세요. "
                "진입 전에 첫 번째 사람이 확인할 모서리와 두 번째 사람이 확인할 반대편을 말로 나눕니다.\n\n"
                "앞사람이 멈췄을 때 두 사람의 조준선이 같은 벽에 겹친다면 뒷사람의 위치를 조금 바꿔 보세요. "
                "섬광이나 연막을 사용할 때는 아군이 진입할 순간을 먼저 맞춥니다. "
                "한 번은 역할을 바꾸고, 어디에서 서로를 지원하기 어려웠는지 짧게 기록하세요.",
    },
}


class StayLocal(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def publish(base_url, email, password):
    opener = build_opener(ProxyHandler({}), StayLocal())
    token = None

    def api(path, body=None):
        headers = {"Accept": "application/json"}
        if token:
            headers["Authorization"] = "Bearer " + token
        data = None
        if body is not None:
            data = json.dumps(body, ensure_ascii=False).encode("utf-8")
            headers["Content-Type"] = "application/json"
        with opener.open(Request(base_url + path, data=data, headers=headers), timeout=15) as response:
            return json.load(response)

    session = api("/auth/login", {"email": email, "password": password})
    if session["user"]["role"] != "ADMIN":
        raise ValueError("관리자 계정으로 로그인해야 합니다.")
    token = session["token"]
    games = {game["slug"]: game for game in api("/games")}
    if not POSTS.keys() <= games.keys():
        raise ValueError("기본 게임 게시판 세 개가 준비되어 있는지 확인하세요.")

    published = set()
    page_number = 0
    while True:
        page = api(f"/me/posts?page={page_number}")
        published.update((post["gameId"], post["title"]) for post in page["items"])
        page_number += 1
        if page_number >= page["totalPages"]:
            break

    for slug, post in POSTS.items():
        game = games[slug]
        if (game["id"], post["title"]) in published:
            print(f"이미 등록됨 · {game['name']} · {post['title']}")
            continue
        api(f"/games/{game['id']}/posts", post)
        print(f"등록 완료 · {game['name']} · {post['title']}")


def main():
    settings_file = ROOT / ".env"
    if not settings_file.is_file():
        sys.exit("먼저 프로젝트 루트에서 start.py를 실행해 주세요.")
    settings = {}
    for line in settings_file.read_text(encoding="utf-8-sig").splitlines():
        key, separator, value = line.partition("=")
        if separator and not key.lstrip().startswith("#"):
            settings[key.strip()] = value.strip()
    settings.update(os.environ)
    try:
        port = int(settings.get("WEB_PORT", "3000"))
        if not 1 <= port <= 65535:
            raise ValueError("WEB_PORT에는 1부터 65535 사이의 포트 번호를 입력하세요.")
        if not settings.get("ADMIN_EMAIL") or not settings.get("ADMIN_PASSWORD"):
            raise ValueError(".env 파일의 ADMIN_EMAIL과 ADMIN_PASSWORD를 확인하세요.")
        publish(f"http://127.0.0.1:{port}/api", settings["ADMIN_EMAIL"], settings["ADMIN_PASSWORD"])
    except HTTPError as error:
        sys.exit(f"API 요청 실패 (HTTP {error.code}). 관리자 로그인 정보와 서버 상태를 확인하세요.")
    except (URLError, TimeoutError):
        sys.exit("로컬 서버에 연결할 수 없습니다. start.py 실행 후 다시 시도하세요.")
    except ValueError as error:
        sys.exit(str(error))


if __name__ == "__main__":
    main()
