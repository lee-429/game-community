const sessionKey = 'guildlog.session';

export function token() {
  return sessionStorage.getItem(sessionKey);
}

export function saveToken(value) {
  if (value) sessionStorage.setItem(sessionKey, value);
  else sessionStorage.removeItem(sessionKey);
}

export async function api(path, { method = 'GET', body, signal, anonymous = false } = {}) {
  const auth = !anonymous && token();
  const headers = {};
  if (auth) headers.Authorization = 'Bearer ' + auth;
  if (body !== undefined) headers['Content-Type'] = 'application/json';
  let response;
  try {
    response = await fetch('/api' + path, {
      method,
      headers,
      signal,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch (e) {
    if (e.name === 'AbortError') throw e;
    throw new Error('서버에 연결할 수 없습니다. 연결 상태를 확인해 주세요.');
  }
  if (!response.ok) {
    if (response.status === 401 && auth && auth === token()) {
      saveToken(null);
      window.dispatchEvent(new Event('guildlog:expired'));
    }
    const problem = await response.json().catch(() => ({}));
    const message = problem.message || '요청을 처리하지 못했습니다. (' + response.status + ')';
    throw Object.assign(new Error(message), { status: response.status });
  }
  if (response.status === 204) return null;
  return response.json();
}
