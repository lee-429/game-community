"""Create local credentials once, then start the community with Docker Compose."""
import os
from pathlib import Path
import secrets
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parent
ENV_FILE = ROOT / ".env"


def create_environment():
    settings = {
        "DB_PASSWORD": secrets.token_hex(24),
        "MYSQL_ROOT_PASSWORD": secrets.token_hex(24),
        "JWT_SECRET": secrets.token_hex(32),
        "ADMIN_EMAIL": "admin@community.test",
        "ADMIN_PASSWORD": secrets.token_hex(16),
        "WEB_PORT": "3000",
    }
    try:
        fd = os.open(ENV_FILE, os.O_WRONLY | os.O_CREAT | os.O_EXCL, 0o600)
    except FileExistsError:
        return
    with os.fdopen(fd, "w", encoding="ascii") as out:
        for key, value in settings.items():
            out.write(f"{key}={value}\n")
    print("초기 설정을 만들었습니다. 관리자 로그인 정보는 .env 파일에서 확인하세요.")


def main():
    if not shutil.which("docker"):
        sys.exit("Docker Desktop을 설치하고 실행한 뒤 다시 시도하세요.")
    check = subprocess.run(["docker", "compose", "version"], cwd=ROOT)
    if check.returncode:
        sys.exit("Docker Compose v2가 필요합니다. Docker Desktop 실행 상태를 확인하세요.")
    create_environment()
    result = subprocess.run(["docker", "compose", "up", "--build", "-d", "--wait"], cwd=ROOT)
    if result.returncode:
        print("시작 상태를 확인하려면 docker compose ps 및 docker compose logs --tail=80 을 실행하세요.")
        return result.returncode
    port = subprocess.check_output(["docker", "compose", "port", "frontend", "80"], cwd=ROOT, text=True)
    print(f"브라우저에서 http://localhost:{port.strip().rsplit(':', 1)[-1]} 을 여세요.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
