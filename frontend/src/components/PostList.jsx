import { Empty } from './Feedback.jsx';
import CategoryTag from './CategoryTag.jsx';
import { href } from '../routes/navigation.js';
import { formatDate } from '../utils/posts.js';

export default function PostList({ rows, empty, rank = false, offset = 0 }) {
  if (!rows.length) return <Empty>{empty || '아직 등록된 게시글이 없습니다.'}</Empty>;
  return (
    <div className="post-list">
      {rows.map((post, i) => (
        <a className="post-row" key={post.id} href={href('/posts/' + post.id)}>
          {rank && <span className="rank">{String(offset + i + 1).padStart(2, '0')}</span>}
          <div className="post-main">
            <div className="meta">
              <CategoryTag category={post.category} />
              <span>{post.gameName}</span>
            </div>
            <h3>{post.title}</h3>
            <div className="byline">
              {post.authorNickname}
              <span>·</span>
              {formatDate(post.createdAt)}
            </div>
          </div>
          <div className="stats">
            <span>조회 {post.views}</span>
            <span>좋아요 {post.likeCount}</span>
          </div>
        </a>
      ))}
    </div>
  );
}
