import { useResource } from '../hooks/useResource.js';
import { State } from '../components/Feedback.jsx';
import Section from '../components/Section.jsx';
import Boards from '../components/GameTiles.jsx';
import Posts from '../components/PostList.jsx';

export default function MainPage({ games }) {
  const popular = useResource('/posts/popular?page=0');
  return (
    <>
      <div className="hero">
        <div className="hero-copy">
          <span className="hero-label">주간 랭킹</span>
          <h1>
            이번 주<br />
            인기 게시글
          </h1>
          <p>최근 7일 동안 조회와 좋아요가 모인 글</p>
          <a className="button lime" href="#/popular">
            인기글 보기 <span aria-hidden="true">↗</span>
          </a>
        </div>
        <div className="hero-art" aria-hidden="true">
          <div className="art-grid" />
          <div className="pixel-trophy" />
          <div className="art-orbit" />
        </div>
      </div>
      <Section
        title="게임 게시판"
        aside={
          <a className="text-link" href="#/boards">
            전체 보기 ↗
          </a>
        }
      >
        <Boards games={games} />
      </Section>
      <Section title="인기글 순위">
        <State resource={popular}>
          {(data) => (
            <Posts
              rows={data.items.slice(0, 5)}
              rank
              empty="최근 7일간 등록된 게시글이 없습니다."
            />
          )}
        </State>
      </Section>
    </>
  );
}
