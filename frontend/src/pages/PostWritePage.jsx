import { useResource } from '../hooks/useResource.js';
import { State, Empty } from '../components/Feedback.jsx';
import PostForm from '../components/PostForm.jsx';

export default function PostWritePage({ postId, gameId, games, user }) {
  const detail = useResource(postId ? '/posts/' + postId : null);
  if (postId)
    return (
      <State resource={detail}>
        {(post) =>
          post.authorId === user.id ? (
            <PostForm gameId={post.gameId} gameName={post.gameName} post={post} />
          ) : (
            <Empty>작성자만 게시글을 수정할 수 있습니다.</Empty>
          )
        }
      </State>
    );
  return (
    <State resource={games}>
      {(rows) => {
        const match = rows.find((x) => String(x.id) === gameId);
        return match ? (
          <PostForm gameId={gameId} gameName={match.name} />
        ) : (
          <Empty>게임 게시판을 찾을 수 없습니다.</Empty>
        );
      }}
    </State>
  );
}
