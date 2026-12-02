import MainPage from '../pages/MainPage.jsx';
import GamePage from '../pages/GamePage.jsx';
import BoardPage from '../pages/BoardPage.jsx';
import PostDetailPage from '../pages/PostDetailPage.jsx';
import PostWritePage from '../pages/PostWritePage.jsx';
import PopularPage from '../pages/PopularPage.jsx';
import MyPage from '../pages/MyPage.jsx';
import AdminPage from '../pages/AdminPage.jsx';
import SignupPage from '../pages/SignupPage.jsx';
import LoginPage from '../pages/LoginPage.jsx';
import { Empty } from '../components/Feedback.jsx';
import { href } from './navigation.js';

function MembersOnly({ user, next, children }) {
  if (user) return children;
  return (
    <Empty>
      <p>로그인 후 이용할 수 있습니다.</p>
      <a className="button primary" href={href('/login?next=' + encodeURIComponent(next))}>
        로그인
      </a>
    </Empty>
  );
}

export default function AppRoutes({ route, user, games, onLogin }) {
  const { path, query } = route;
  const current = path.split('/').filter(Boolean);
  const [screen, id, action] = current;
  const isId = /^\d+$/.test(id || '');
  const gate = (children) => (
    <MembersOnly user={user} next={path}>
      {children}
    </MembersOnly>
  );
  if (path === '/') return <MainPage games={games} />;
  if (path === '/boards') return <GamePage games={games} />;
  if (screen === 'boards' && isId && current.length === 2)
    return (
      <BoardPage key={id + '|' + (query.get('q') || '')} games={games} id={id} query={query} />
    );
  if (screen === 'boards' && isId && current.length === 3 && action === 'new')
    return gate(<PostWritePage gameId={id} games={games} user={user} />);
  if (screen === 'posts' && isId && current.length === 2)
    return <PostDetailPage key={id} id={id} user={user} />;
  if (screen === 'posts' && isId && current.length === 3 && action === 'edit')
    return gate(<PostWritePage key={id} postId={id} user={user} />);
  if (path === '/popular') return <PopularPage query={query} />;
  if (path === '/me') return gate(<MyPage query={query} user={user} />);
  if (path === '/admin') return gate(<AdminPage user={user} query={query} games={games} />);
  if (path === '/login') return <LoginPage query={query} onLogin={onLogin} />;
  if (path === '/register') return <SignupPage query={query} />;
  return (
    <Empty>
      페이지를 찾을 수 없습니다. <a href="#/">홈으로</a>
    </Empty>
  );
}
