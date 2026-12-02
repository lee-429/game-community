import { useState } from 'react';
import { useResource } from '../hooks/useResource.js';
import { href, go, pageNumber } from '../routes/navigation.js';
import { categories } from '../utils/posts.js';
import { State } from '../components/Feedback.jsx';
import Pager from '../components/Pagination.jsx';
import Posts from '../components/PostList.jsx';

export default function BoardPage({ games, id, query }) {
  const page = pageNumber(query);
  const category = query.get('category') || '';
  const q = query.get('q') || '';
  const [draft, setDraft] = useState(q);
  const params = new URLSearchParams({ page });
  if (q) params.set('q', q);
  if (category) params.set('category', category);
  const posts = useResource('/games/' + id + '/posts?' + params);
  function visit(changes) {
    const next = new URLSearchParams(params);
    for (const [name, value] of Object.entries(changes)) {
      if (value) next.set(name, value);
      else next.delete(name);
    }
    go('/boards/' + id + (next.size ? '?' + next : ''));
  }
  const game = games.data?.find((g) => String(g.id) === id);
  return (
    <>
      <a className="back" href="#/boards">
        ← 게임 게시판
      </a>
      <div className="page-head">
        <h1>{game?.name || '게임 게시판'}</h1>
        <a className="button primary" href={href('/boards/' + id + '/new')}>
          글쓰기
        </a>
      </div>
      <div className="filters">
        <div className="tabs" aria-label="카테고리">
          {Object.entries({ '': '전체', ...categories }).map(([key, label]) => (
            <button
              key={key}
              className={category === key ? 'on' : ''}
              aria-pressed={category === key}
              onClick={() => visit({ category: key, page: 0 })}
            >
              {label}
            </button>
          ))}
        </div>
        <form
          className="search"
          onSubmit={(e) => {
            e.preventDefault();
            visit({ q: draft.trim(), page: 0 });
          }}
        >
          <input
            type="search"
            aria-label="게시글 제목 또는 내용 검색"
            placeholder="제목 또는 내용 검색"
            maxLength={100}
            value={draft}
            onChange={(e) => setDraft(e.target.value)}
          />
          <button>검색</button>
        </form>
      </div>
      <State resource={posts}>
        {(data) => (
          <>
            <Posts
              rows={data.items}
              empty={q || category ? '검색 조건에 맞는 게시글이 없습니다.' : undefined}
            />
            <Pager page={page} pages={data.totalPages} navigate={(n) => visit({ page: n })} />
          </>
        )}
      </State>
    </>
  );
}
