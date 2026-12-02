import PagedPostList from '../components/PagedPostList.jsx';

export default function PopularPage({ query }) {
  return (
    <>
      <h1 className="page-title">인기 게시글</h1>
      <p className="intro">최근 7일간 작성된 글을 조회수 + 좋아요 수 × 3 순으로 보여줍니다.</p>
      <PagedPostList
        path="/popular"
        endpoint="/posts/popular"
        query={query}
        rank
        empty="최근 7일간 등록된 게시글이 없습니다."
      />
    </>
  );
}
