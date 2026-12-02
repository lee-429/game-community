import { useEffect, useState } from 'react';
import { api, saveToken, token } from './api/client.js';
import { useResource } from './hooks/useResource.js';
import { go, routeInfo } from './routes/navigation.js';
import { Empty } from './components/Feedback.jsx';
import Layout from './components/Layout.jsx';
import AppRoutes from './routes/AppRoutes.jsx';

export default function App() {
  const [route, setRoute] = useState(routeInfo);
  const [user, setUser] = useState(null);
  const [loadingUser, setLoadingUser] = useState(Boolean(token()));
  const [sessionError, setSessionError] = useState('');
  const [attempt, setAttempt] = useState(0);
  const games = useResource('/games');
  useEffect(() => {
    const change = () => setRoute(routeInfo());
    const expired = () => {
      setUser(null);
      setLoadingUser(false);
      setSessionError('');
    };
    window.addEventListener('hashchange', change);
    window.addEventListener('guildlog:expired', expired);
    return () => {
      window.removeEventListener('hashchange', change);
      window.removeEventListener('guildlog:expired', expired);
    };
  }, []);
  useEffect(() => {
    let active = true;
    if (token()) {
      setLoadingUser(true);
      setSessionError('');
      api('/auth/me')
        .then((data) => {
          if (active) setUser(data);
        })
        .catch((e) => {
          if (active && e.status !== 401) setSessionError(e.message);
        })
        .finally(() => {
          if (active) setLoadingUser(false);
        });
    }
    return () => {
      active = false;
    };
  }, [attempt]);
  useEffect(() => {
    window.scrollTo(0, 0);
  }, [route.path]);
  function onLogin(session) {
    saveToken(session.token);
    setUser(session.user);
    setSessionError('');
    games.reload();
  }
  function logout() {
    saveToken(null);
    setSessionError('');
    setUser(null);
    games.reload();
    go('/');
  }
  let content;
  if (loadingUser) content = <Empty>로그인 상태 확인 중…</Empty>;
  else if (sessionError)
    content = (
      <Empty>
        <p role="alert">{sessionError}</p>
        <button className="button ghost" onClick={() => setAttempt((n) => n + 1)}>
          다시 시도
        </button>{' '}
        <button className="button ghost" onClick={logout}>
          로그아웃
        </button>
      </Empty>
    );
  else content = <AppRoutes route={route} user={user} games={games} onLogin={onLogin} />;
  return (
    <Layout path={route.path} user={user} logout={logout}>
      {content}
    </Layout>
  );
}
