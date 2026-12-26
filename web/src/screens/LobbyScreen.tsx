import React from "react";
import { TriviaAvatar } from "../components/AvatarArt";
import {
  CATEGORIES,
  getCategoryMeta,
  type RoomPlayer,
  type TriviaCategoryId,
  type TriviaRoom,
} from "../data/types";

const REACTIONS = ["🔥", "😂", "🎉", "👏", "🤯", "😎"];

interface LobbyScreenProps {
  room: TriviaRoom;
  players: RoomPlayer[];
  currentUid: string;
  busy: boolean;
  onBack: () => void;
  onLeave: () => void;
  onCopyCode: () => void;
  onShareCode: () => void;
  onToggleReady: (ready: boolean) => void;
  onChangeCategory: (cat: TriviaCategoryId) => void;
  onSendReaction: (emoji: string) => void;
  onStartGame: () => void;
}

export const LobbyScreen: React.FC<LobbyScreenProps> = ({
  room,
  players,
  currentUid,
  busy,
  onBack,
  onLeave,
  onCopyCode,
  onShareCode,
  onToggleReady,
  onChangeCategory,
  onSendReaction,
  onStartGame,
}) => {
  const isHost = room.hostId === currentUid;
  const me = players.find((p) => p.playerId === currentUid);
  const meta = getCategoryMeta(room.category);

  return (
    <div className="tb-stage-page">
      <header className="tb-stage-header">
        <button type="button" className="tb-btn tb-btn-glass" onClick={onBack}>
          ← Salas
        </button>
        <div className="tb-stage-title-box">
          <strong>{room.roomName}</strong>
          <span>
            {players.length} / 20 conectados • {room.questionIds.length} preg.
          </span>
        </div>
        <button
          type="button"
          className="tb-btn tb-btn-danger-soft"
          onClick={onLeave}
          disabled={busy}
        >
          Salir
        </button>
      </header>

      <main className="tb-lobby-main">
        {/* Giant Shareable Room Code Card */}
        <section
          className="tb-lobby-code-card"
          style={{
            background: `linear-gradient(135deg, ${meta.startColor}, ${meta.endColor})`,
          }}
        >
          <span className="tb-code-caption">
            {meta.emoji} {meta.title} • Código para unirse
          </span>
          <div className="tb-code-big">{room.roomCode}</div>
          <div className="tb-code-actions">
            <button
              type="button"
              className="tb-btn tb-btn-white"
              onClick={onCopyCode}
            >
              📋 Copiar código
            </button>
            <button
              type="button"
              className="tb-btn tb-btn-glass"
              onClick={onShareCode}
            >
              📤 Compartir invitación
            </button>
          </div>
        </section>

        {/* Host Category Switcher */}
        {isHost && (
          <section className="tb-lobby-panel">
            <h3>Cambiar categoría</h3>
            <div className="tb-pill-scroll">
              {CATEGORIES.map((c) => {
                const selected = c.id === room.category;
                return (
                  <button
                    key={c.id}
                    type="button"
                    className={`tb-filter-pill ${selected ? "selected" : ""}`}
                    onClick={() => onChangeCategory(c.id)}
                    disabled={busy}
                  >
                    {c.emoji} {c.title}
                  </button>
                );
              })}
            </div>
          </section>
        )}

        {/* Players Grid */}
        <section className="tb-lobby-panel">
          <div className="tb-section-header">
            <h3>Jugadores en la sala ({players.length})</h3>
            <span className="tb-count-pill">
              {players.filter((p) => p.readyFlag || p.hostFlag).length} listos
            </span>
          </div>
          <div className="tb-players-grid">
            {players.map((p) => {
              const isMe = p.playerId === currentUid;
              return (
                <div
                  key={p.playerId}
                  className={`tb-player-card ${isMe ? "is-me" : ""}`}
                >
                  <TriviaAvatar
                    avatarId={p.avatarId}
                    colorId={p.avatarColorId}
                    accessoryId={p.avatarAccessory}
                    size={72}
                    bounce={p.readyFlag || p.hostFlag}
                    showHostCrown={p.hostFlag}
                    reactionEmoji={p.reactionEmoji}
                    borderColor={p.readyFlag ? "#22C55E" : "#fff"}
                    borderWidth={4}
                  />
                  <strong className="tb-player-name">
                    {p.nickname} {isMe ? "(tú)" : ""}
                  </strong>
                  <span
                    className={`tb-ready-tag ${
                      p.hostFlag ? "host" : p.readyFlag ? "ready" : "waiting"
                    }`}
                  >
                    {p.hostFlag
                      ? "👑 Anfitrión"
                      : p.readyFlag
                      ? "✅ ¡Listo!"
                      : "⏳ Esperando"}
                  </span>
                </div>
              );
            })}
          </div>
        </section>

        {/* Live Reaction Bar */}
        <section className="tb-lobby-panel">
          <span className="tb-label-light">Envía una reacción en vivo</span>
          <div className="tb-reaction-bar">
            {REACTIONS.map((emoji) => (
              <button
                key={emoji}
                type="button"
                className="tb-reaction-btn"
                onClick={() => onSendReaction(emoji)}
                aria-label={`Reaccionar con ${emoji}`}
              >
                {emoji}
              </button>
            ))}
          </div>
        </section>
      </main>

      {/* Bottom Sticky Action Bar */}
      <footer className="tb-sticky-footer">
        {isHost ? (
          <button
            type="button"
            className="tb-btn tb-btn-sunny tb-btn-lg tb-btn-block"
            onClick={onStartGame}
            disabled={busy || players.length < 1}
          >
            🚀 ¡Comenzar Trivia! ({room.questionIds.length} preguntas)
          </button>
        ) : (
          <button
            type="button"
            className={`tb-btn tb-btn-lg tb-btn-block ${
              me?.readyFlag ? "tb-btn-mint" : "tb-btn-sunny"
            }`}
            onClick={() => onToggleReady(!me?.readyFlag)}
            disabled={busy}
          >
            {me?.readyFlag ? "✅ ¡Estoy listo! (Esperando inicio)" : "✋ ¡Marcar como listo!"}
          </button>
        )}
      </footer>
    </div>
  );
};
