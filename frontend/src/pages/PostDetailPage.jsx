import { useState, useEffect, useRef } from 'react';
import { api } from '../api/client.js';
import { useResource } from '../hooks/useResource.js';
import { useAction } from '../hooks/useAction.js';
import { href, go } from '../routes/navigation.js';
import { formatDate } from '../utils/posts.js';
import { State, ErrorText } from '../components/Feedback.jsx';
import Tag from '../components/CategoryTag.jsx';
import Comments from '../components/CommentSection.jsx';

export default function PostDetailPage({ id, user }) {
  // Count entry into this screen once. Refreshing comments or toggling a like only reloads reads.
  const entry = useRef(null);
  const [ready, setReady] = useState(false);
  const [viewError, setViewError] = useState('');
  useEffect(() => {
    let active = true;
    entry.current ??= api('/posts/' + id + '/view', { method: 'POST' });
    entry.current
      .catch(() => {
        if (active) setViewError('조회수 반영에 실패했습니다.');
      })
      .finally(() => {
        if (active) setReady(true);
      });
    return () => {
      active = false;
    };
  }, [id]);
  const detail = useResource(ready ? '/posts/' + id : null);
  const action = useAction();

  return (
    <State resource={detail}>
      {(p) => {
        const own = user?.id === p.authorId;
        function toggleLike() {
          if (!user) {
            go('/login?next=' + encodeURIComponent('/posts/' + id));
            return;
          }
          action.run(async () => {
            await api('/posts/' + id + '/like', { method: p.likedByMe ? 'DELETE' : 'PUT' });
            detail.reload();
          });
        }
        function remove() {
          if (!window.confirm('게시글과 댓글을 삭제할까요?')) return;
          action.run(async () => {
            await api('/posts/' + id, { method: 'DELETE' });
            go('/boards/' + p.gameId);
          });
        }
        return (
          <>
            <a className="back" href={href('/boards/' + p.gameId)}>
              ← {p.gameName} 게시판
            </a>
            <article className="post-detail">
              <div className="meta">
                <Tag category={p.category} />
                <span>{p.gameName}</span>
              </div>
              <h1>{p.title}</h1>
              <div className="byline">
                <strong>{p.authorNickname}</strong>
                <span>·</span>
                {formatDate(p.createdAt)}
                <span>·</span>조회 {p.views}
              </div>
              <div className="post-body">{p.body}</div>
              <div className="post-tools">
                <button
                  className={'button ' + (p.likedByMe ? 'lime' : 'ghost')}
                  aria-pressed={p.likedByMe}
                  disabled={action.busy || detail.refreshing}
                  onClick={toggleLike}
                >
                  {p.likedByMe ? '♥' : '♡'} 좋아요 {p.likeCount}
                </button>
                <div className="actions">
                  {own && (
                    <a className="small-link" href={href('/posts/' + id + '/edit')}>
                      수정
                    </a>
                  )}
                  {(own || user?.role === 'ADMIN') && (
                    <button className="small-link danger" onClick={remove} disabled={action.busy}>
                      삭제
                    </button>
                  )}
                </div>
              </div>
              <ErrorText error={action.error} />
              {viewError && <p className="byline">{viewError}</p>}
            </article>
            <Comments postId={id} user={user} />
          </>
        );
      }}
    </State>
  );
}
