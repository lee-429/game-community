import PagedPostList from '../components/PagedPostList.jsx';

export default function MyPage({ query, user }) {
  return (
    <>
      <h1 className="page-title">마이페이지</h1>
      <p className="intro">{user.nickname}님이 작성한 게시글입니다.</p>
      <PagedPostList
        path="/me"
        endpoint="/me/posts"
        query={query}
        empty="아직 작성한 게시글이 없습니다."
      />
    </>
  );
}
