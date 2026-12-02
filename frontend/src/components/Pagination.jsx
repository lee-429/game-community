export default function Pagination({ page, pages, navigate }) {
  if (pages <= 1 && page === 0) return null;
  return (
    <nav className="pager" aria-label="페이지 선택">
      <button
        className="button ghost"
        disabled={page <= 0}
        onClick={() => navigate(Math.min(page - 1, Math.max(0, pages - 1)))}
      >
        이전
      </button>
      <span>{pages ? page + 1 + ' / ' + pages : '게시글 없음'}</span>
      <button
        className="button ghost"
        disabled={page + 1 >= pages}
        onClick={() => navigate(page + 1)}
      >
        다음
      </button>
    </nav>
  );
}
