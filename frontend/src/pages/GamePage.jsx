import Boards from '../components/GameTiles.jsx';

export default function GamePage({ games }) {
  return (
    <>
      <h1 className="page-title">게임 게시판</h1>
      <Boards games={games} />
    </>
  );
}
