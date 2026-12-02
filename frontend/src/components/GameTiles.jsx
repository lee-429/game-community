import { State, Empty } from './Feedback.jsx';
import { href } from '../routes/navigation.js';

const boardArt = {
  'league-of-legends': ['rift', 'LoL'],
  valorant: ['strike', 'VAL'],
  maplestory: ['maple', 'MS'],
};

export default function GameTiles({ games }) {
  return (
    <State resource={games}>
      {(rows) =>
        rows.length ? (
          <div className="board-grid">
            {rows.map((game) => {
              const [theme, mark] = boardArt[game.slug] || ['other', game.name.slice(0, 2)];
              return (
                <a
                  key={game.id}
                  className={'board-tile ' + theme}
                  href={href('/boards/' + game.id)}
                >
                  <span className="board-mark" aria-hidden="true">
                    {mark}
                  </span>
                  <span className="board-label">{game.name}</span>
                  <span aria-hidden="true" className="board-arrow">
                    ↗
                  </span>
                </a>
              );
            })}
          </div>
        ) : (
          <Empty>아직 개설된 게임 게시판이 없습니다.</Empty>
        )
      }
    </State>
  );
}
