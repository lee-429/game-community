export default function Layout({ path, user, logout, children }) {
  const screen = path.split('/')[1];
  const nav = (to, title, selected) => (
    <a
      href={'#' + to}
      className={selected ? 'active' : ''}
      aria-current={selected ? 'page' : undefined}
    >
      {title}
    </a>
  );
  return (
    <>
      <a
        className="skip"
        href="#main-content"
        onClick={(e) => {
          e.preventDefault();
          document.querySelector('main').focus();
        }}
      >
        본문 바로가기
      </a>
      <header>
        <div className="header-inner">
          <a className="brand" href="#/" aria-label="길드로그 홈">
            <span className="brand-mark" aria-hidden="true" />
            <span>길드로그</span>
          </a>
          <nav className="main-nav" aria-label="주 메뉴">
            {nav('/', '홈', path === '/')}
            {nav('/boards', '게임 게시판', screen === 'boards')}
            {nav('/popular', '인기글', screen === 'popular')}
          </nav>
          <div className="account">
            {user ? (
              <>
                {user.role === 'ADMIN' && <a href="#/admin">관리</a>}
                <a href="#/me">마이페이지</a>
                <button onClick={logout}>로그아웃</button>
              </>
            ) : (
              <>
                <a href="#/login">로그인</a>
                <a className="join" href="#/register">
                  회원가입
                </a>
              </>
            )}
          </div>
        </div>
      </header>
      <main tabIndex={-1} id="main-content">
        {children}
      </main>
      <footer>
        <span className="brand small">
          <span className="brand-mark" aria-hidden="true" />
          길드로그
        </span>
        <span>게임 커뮤니티</span>
      </footer>
    </>
  );
}
