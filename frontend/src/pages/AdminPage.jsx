import { useState } from 'react';
import { api } from '../api/client.js';
import { useResource } from '../hooks/useResource.js';
import { useAction } from '../hooks/useAction.js';
import { go, pageNumber } from '../routes/navigation.js';
import { State, Empty, ErrorText } from '../components/Feedback.jsx';
import Section from '../components/Section.jsx';
import Posts from '../components/PostList.jsx';
import Pager from '../components/Pagination.jsx';

export default function AdminPage({ query, games, user }) {
  const page = pageNumber(query);
  const allowed = user.role === 'ADMIN';
  const posts = useResource(allowed ? '/admin/posts?page=' + page : null);
  const action = useAction();
  const [notice, setNotice] = useState('');
  if (!allowed) return <Empty>관리자 권한이 필요합니다.</Empty>;
  function create(e) {
    e.preventDefault();
    const form = e.currentTarget;
    const body = Object.fromEntries(new FormData(form));
    setNotice('');
    action.run(async () => {
      await api('/games', { method: 'POST', body });
      form.reset();
      games.reload();
      setNotice(body.name + ' 게시판이 개설되었습니다.');
    });
  }
  return (
    <>
      <h1 className="page-title">관리자 페이지</h1>
      <Section title="게임 게시판 개설">
        <form className="form board-form" onSubmit={create}>
          <label>
            게임 이름
            <input name="name" required maxLength={60} />
          </label>
          <label>
            영문 식별자
            <input
              name="slug"
              required
              maxLength={64}
              pattern="[a-z0-9]+(-[a-z0-9]+)*"
              placeholder="예: monster-hunter"
            />
          </label>
          <button className="button primary" disabled={action.busy}>
            게시판 개설
          </button>
        </form>
        <ErrorText error={action.error} />
        {notice && (
          <p className="notice" role="status">
            {notice}
          </p>
        )}
      </Section>
      <Section title="게시글 · 댓글 관리">
        <p className="intro">게시글을 선택하면 본문과 댓글을 확인하고 삭제할 수 있습니다.</p>
        <State resource={posts}>
          {(data) => (
            <>
              <Posts rows={data.items} />
              <Pager page={page} pages={data.totalPages} navigate={(n) => go('/admin?page=' + n)} />
            </>
          )}
        </State>
      </Section>
    </>
  );
}
