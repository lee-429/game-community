import { useState } from 'react';
import { api } from '../api/client.js';
import { useResource } from '../hooks/useResource.js';
import { useAction } from '../hooks/useAction.js';
import { State, ErrorText, Empty } from '../components/Feedback.jsx';
import { formatDate } from '../utils/posts.js';
import { href } from '../routes/navigation.js';

export default function CommentSection({ postId, user }) {
  const comments = useResource('/posts/' + postId + '/comments');
  const [editing, setEditing] = useState(null);
  const action = useAction();
  const loginUrl = href('/login?next=' + encodeURIComponent('/posts/' + postId));

  function save(e, id) {
    e.preventDefault();
    const form = e.currentTarget;
    const body = Object.fromEntries(new FormData(form));
    action.run(async () => {
      await api(id ? '/comments/' + id : '/posts/' + postId + '/comments', {
        method: id ? 'PUT' : 'POST',
        body,
      });
      setEditing(null);
      form.reset();
      comments.reload();
    });
  }
  function remove(id) {
    if (!window.confirm('이 댓글을 삭제할까요?')) return;
    action.run(async () => {
      await api('/comments/' + id, { method: 'DELETE' });
      setEditing(null);
      comments.reload();
    });
  }
  return (
    <section className="section">
      <div className="section-head">
        <h2>댓글 {comments.data && <span className="count">{comments.data.length}</span>}</h2>
      </div>
      <ErrorText error={action.error} />
      <State resource={comments}>
        {(rows) =>
          rows.length ? (
            <ul className="comments">
              {rows.map((c) => (
                <li key={c.id}>
                  <div className="comment-head">
                    <strong>{c.authorNickname}</strong>
                    <small>{formatDate(c.createdAt)}</small>
                  </div>
                  {editing === c.id ? (
                    <form className="form" onSubmit={(e) => save(e, c.id)}>
                      <label>
                        댓글 수정
                        <textarea
                          name="body"
                          defaultValue={c.body}
                          maxLength={1000}
                          rows={3}
                          required
                        />
                      </label>
                      <div className="actions">
                        <button className="button primary" disabled={action.busy}>
                          수정 저장
                        </button>
                        <button
                          className="button ghost"
                          type="button"
                          onClick={() => setEditing(null)}
                        >
                          취소
                        </button>
                      </div>
                    </form>
                  ) : (
                    <>
                      <p className="comment-body">{c.body}</p>
                      <div className="actions">
                        {user?.id === c.authorId && (
                          <button className="small-link" onClick={() => setEditing(c.id)}>
                            수정
                          </button>
                        )}
                        {(user?.id === c.authorId || user?.role === 'ADMIN') && (
                          <button
                            className="small-link danger"
                            disabled={action.busy}
                            onClick={() => remove(c.id)}
                          >
                            삭제
                          </button>
                        )}
                      </div>
                    </>
                  )}
                </li>
              ))}
            </ul>
          ) : (
            <Empty>첫 댓글을 남겨 보세요.</Empty>
          )
        }
      </State>
      {user ? (
        <form className="form comment-form" onSubmit={(e) => save(e, null)}>
          <label>
            댓글 작성
            <textarea name="body" rows={3} required maxLength={1000} />
          </label>
          <button className="button primary" disabled={action.busy}>
            댓글 등록
          </button>
        </form>
      ) : (
        <p>
          <a className="text-link" href={loginUrl}>
            로그인하고 댓글 쓰기 ↗
          </a>
        </p>
      )}
    </section>
  );
}
