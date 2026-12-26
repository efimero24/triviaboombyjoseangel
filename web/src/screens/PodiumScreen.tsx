import React from "react";
import { TriviaAvatar } from "../components/AvatarArt";
import { ConfettiOverlay } from "../components/Confetti";
import type { RoomPlayer, TriviaRoom } from "../data/types";

interface PodiumScreenProps {
  room: TriviaRoom;
  players: RoomPlayer[];
  currentUid: string;
  onShare: () => void;
  onHome: () => void;
}

export const PodiumScreen: React.FC<PodiumScreenProps> = ({
  room,
  players,
  currentUid,
  onShare,
  onHome,
}) => {
  const sorted = [...players].sort((a, b) => b.score - a.score);
  const first = sorted[0];
  const second = sorted[1];
  const third = sorted[2];

  const renderSlot = (
    player: RoomPlayer | undefined,
    rank: 1 | 2 | 3,
    medal: string
  ) => {
    if (!player) return <div className="tb-podium-slot empty" />;
    return (
      <div className={`tb-podium-slot rank-${rank}`}>
        <TriviaAvatar
          avatarId={player.avatarId}
          colorId={player.avatarColorId}
          accessoryId={player.avatarAccessory}
          size={rank === 1 ? 86 : 68}
          bounce={rank === 1}
          showHostCrown={rank === 1}
          borderColor={rank === 1 ? "#FFD000" : "#fff"}
          borderWidth={4}
        />
        <strong className="tb-podium-name">{player.nickname}</strong>
        <span className="tb-podium-pts">{player.score} pts</span>
        <div className={`tb-podium-pillar pillar-${rank}`}>
          <span className="tb-podium-medal">{medal}</span>
          <span>#{rank}</span>
        </div>
      </div>
    );
  };

  return (
    <div className="tb-stage-page tb-podium-page">
      <ConfettiOverlay count={70} />

      <header className="tb-stage-header">
        <div />
        <div className="tb-stage-title-box">
          <strong>🏆 ¡Podio Final!</strong>
          <span>{room.roomName}</span>
        </div>
        <div />
      </header>

      <main className="tb-podium-main">
        <section className="tb-podium-stage">
          {renderSlot(second, 2, "🥈")}
          {renderSlot(first, 1, "🥇")}
          {renderSlot(third, 3, "🥉")}
        </section>

        <section className="tb-lobby-panel">
          <h3>Tabla completa ({sorted.length})</h3>
          <div className="tb-standings">
            {sorted.map((p, idx) => {
              const isMe = p.playerId === currentUid;
              return (
                <div
                  key={p.playerId}
                  className={`tb-standing-row ${isMe ? "is-me" : ""}`}
                >
                  <span className="tb-standing-rank">
                    {idx === 0 ? "🥇" : idx === 1 ? "🥈" : idx === 2 ? "🥉" : `#${idx + 1}`}
                  </span>
                  <TriviaAvatar
                    avatarId={p.avatarId}
                    colorId={p.avatarColorId}
                    accessoryId={p.avatarAccessory}
                    size={44}
                    borderWidth={2}
                  />
                  <div className="tb-standing-info">
                    <strong>
                      {p.nickname} {isMe ? "(tú)" : ""}
                    </strong>
                    <span>
                      {p.correctCount}/{room.questionIds.length} aciertos
                    </span>
                  </div>
                  <strong className="tb-standing-score">{p.score} pts</strong>
                </div>
              );
            })}
          </div>
        </section>

        <div className="tb-podium-actions">
          <button
            type="button"
            className="tb-btn tb-btn-sunny tb-btn-lg tb-btn-block"
            onClick={onShare}
          >
            📤 Compartir resultados
          </button>
          <button
            type="button"
            className="tb-btn tb-btn-glass tb-btn-lg tb-btn-block"
            onClick={onHome}
          >
            🏠 Volver al inicio
          </button>
        </div>
      </main>
    </div>
  );
};
