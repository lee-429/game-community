import { api } from '../api/client.js';
import { categories } from '../utils/posts.js';
import { useAction } from '../hooks/useAction.js';
import { ErrorText } from '../components/Feedback.jsx';
import { go, href } from '../routes/navigation.js';

export default function PostForm({ gameId, gameName, post }) {
  const action = useAction();
  const back = post ? '/posts/' + post.id : '/boards/' + gameId;
  function submit(e) {
    e.preventDefault();
    const body = Object.fromEntries(new FormData(e.currentTarget));
    action.run(async () => {
      const result = await api(post ? '/posts/' + post.id : '/games/' + gameId + '/posts', {
        method: post ? 'PUT' : 'POST',
        body,
      });
      go('/posts/' + result.id);
    });
  }
  return (
    <>
      <a className="back" href={href(back)}>
        ← {post ? '게시글' : gameName || '게시판'} 돌아가기
      </a>
      <div className="form-card">
        <h1>{post ? '게시글 수정' : '게시글 작성'}</h1>
        <form className="form" onSubmit={submit}>
          <label>
            카테고리
            <select name="category" defaultValue={post?.category || 'GUIDE'}>
              {Object.entries(categories).map(([key, val]) => (
                <option key={key} value={key}>
                  {val}
                </option>
              ))}
            </select>
          </label>
          <label>
            제목
            <input name="title" maxLength={120} required defaultValue={post?.title || ''} />
          </label>
          <label>
            본문
            <textarea
              name="body"
              rows={12}
              maxLength={10000}
              required
              defaultValue={post?.body || ''}
            />
          </label>
          <ErrorText error={action.error} />
          <div className="actions">
            <button className="button primary" disabled={action.busy}>
              {action.busy ? '저장 중…' : post ? '수정 저장' : '게시글 등록'}
            </button>
            <a className="button ghost" href={href(back)}>
              취소
            </a>
          </div>
        </form>
      </div>
    </>
  );
}
