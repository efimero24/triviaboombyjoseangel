import React from "react";
import { TriviaAvatar } from "../components/AvatarArt";
import { ConfettiOverlay } from "../components/Confetti";
import {
  getCategoryMeta,
  type PracticeState,
  type RoomPlayer,
  type TriviaQuestion,
  type TriviaRoom,
} from "../data/types";

const OPTION_SHAPES = ["▲", "◆", "●", "■"];
const OPTION_COLORS = ["opt-red", "opt-blue", "opt-amber", "opt-emerald"];

interface MultiplayerGameScreenProps {
  room: TriviaRoom;
  question: TriviaQuestion;
  players: RoomPlayer[];
  currentUid: string;
  timeLeftSec: number;
  submitting: boolean;
  onSelectOption: (optionIndex: number) => void;
  onReveal: () => void;
  onNext: () => void;
  onLeave: () => void;
}

export const MultiplayerGameScreen: React.FC<MultiplayerGameScreenProps> = ({
  room,
  question,
  players,
  currentUid,
  timeLeftSec,
  submitting,
  onSelectOption,
  onReveal,
  onNext,
  onLeave,
}) => {
  const isHost = room.hostId === currentUid;
  const isReveal = room.status === "REVEAL";
  const me = players.find((p) => p.playerId === currentUid);
  const myAnsweredThisRound = me?.lastAnsweredRound === room.currentIndex;
  const mySelected = myAnsweredThisRound ? me?.lastAnswerIndex ?? -1 : -1;
  const myGotItRight = isReveal && mySelected === question.correctIndex;
  const answeredCount = players.filter(
    (p) => p.lastAnsweredRound === room.currentIndex
  ).length;

  const meta = getCategoryMeta(question.category);
  const progressPct = Math.max(
    0,
    Math.min(100, (timeLeftSec / Math.max(1, room.questionDurationSec)) * 100)
  );
  const isLast = room.currentIndex + 1 >= room.questionIds.length;
  const topPlayers = [...players].sort((a, b) => b.score - a.score).slice(0, 5);

  return (
    <div
      className="tb-game-page"
      style={{
        background: `linear-gradient(160deg, ${meta.startColor} 0%, #1F1147 58%, #160C33 100%)`,
      }}
    >
      {myGotItRight && <ConfettiOverlay count={38} />}

      <header className="tb-game-header">
        <button type="button" className="tb-btn tb-btn-glass" onClick={onLeave}>
          Salir
        </button>
        <div className="tb-game-round">
          <span>
            {meta.emoji} {meta.title}
          </span>
          <strong>
            Pregunta {room.currentIndex + 1} / {room.questionIds.length}
          </strong>
        </div>
        <div className={`tb-timer-badge ${timeLeftSec <= 5 ? "urgent" : ""}`}>
          ⏱ {timeLeftSec}s
        </div>
      </header>

      <div className="tb-timer-track">
        <div
          className={`tb-timer-fill ${timeLeftSec <= 5 ? "urgent" : ""}`}
          style={{ width: `${progressPct}%` }}
        />
      </div>

      <main className="tb-game-main">
        {/* Question Card */}
        <section className="tb-question-card">
          <div className="tb-question-meta">
            <span className="tb-badge-emoji">{question.badgeEmoji}</span>
            <span className="tb-answered-pill">
              ✅ {answeredCount}/{players.length} respondieron
            </span>
          </div>
          <h2 className="tb-question-text">{question.prompt}</h2>
        </section>

        {/* Options Grid */}
        <section className="tb-options-grid">
          {question.options.map((opt, idx) => {
            const isSelected = mySelected === idx;
            const isCorrect = idx === question.correctIndex;
            let stateClass = "";
            if (isReveal) {
              stateClass = isCorrect ? "correct" : isSelected ? "wrong" : "dimmed";
            } else if (myAnsweredThisRound) {
              stateClass = isSelected ? "picked" : "dimmed";
            }

            return (
              <button
                key={idx}
                type="button"
                className={`tb-option-btn ${OPTION_COLORS[idx]} ${stateClass}`}
                onClick={() => onSelectOption(idx)}
                disabled={isReveal || myAnsweredThisRound || submitting}
              >
                <span className="tb-opt-shape">{OPTION_SHAPES[idx]}</span>
                <span className="tb-opt-label">{opt}</span>
                {isReveal && isCorrect && <span className="tb-opt-mark">✓</span>}
                {isReveal && isSelected && !isCorrect && (
                  <span className="tb-opt-mark">✕</span>
                )}
                {!isReveal && isSelected && (
                  <span className="tb-opt-mark">⏳</span>
                )}
              </button>
            );
          })}
        </section>

        {/* Reveal Feedback & Fun Fact */}
        {isReveal ? (
          <section
            className={`tb-reveal-card ${
              myGotItRight ? "win" : mySelected === -1 ? "timeout" : "miss"
            }`}
          >
            <h3>
              {myGotItRight
                ? `🎉 ¡Correcto! +${me?.lastPointsEarned ?? 0} pts`
                : mySelected === -1
                ? "⏱ ¡Se acabó el tiempo!"
                : "😅 ¡Casi! Sigue sumando en la próxima"}
            </h3>
            <p className="tb-fun-fact">💡 {question.fact}</p>

            {/* Mini live scoreboard */}
            <div className="tb-mini-board">
              {topPlayers.map((p, idx) => (
                <div key={p.playerId} className="tb-mini-row">
                  <span className="tb-mini-rank">#{idx + 1}</span>
                  <TriviaAvatar
                    avatarId={p.avatarId}
                    colorId={p.avatarColorId}
                    accessoryId={p.avatarAccessory}
                    size={36}
                    borderWidth={2}
                  />
                  <span className="tb-mini-name">{p.nickname}</span>
                  <strong className="tb-mini-score">{p.score}</strong>
                </div>
              ))}
            </div>

            {isHost ? (
              <button
                type="button"
                className="tb-btn tb-btn-sunny tb-btn-lg tb-btn-block"
                onClick={onNext}
              >
                {isLast ? "🏆 Ver Podio Final" : "Siguiente Pregunta →"}
              </button>
            ) : (
              <div className="tb-wait-note">
                Esperando a que el anfitrión avance...
              </div>
            )}
          </section>
        ) : (
          <div className="tb-game-bottom">
            {myAnsweredThisRound && (
              <div className="tb-wait-note">
                ✅ Respuesta enviada. Esperando a los demás...
              </div>
            )}
            {isHost && (
              <button
                type="button"
                className="tb-btn tb-btn-glass"
                onClick={onReveal}
              >
                👁 Revelar respuesta ahora
              </button>
            )}
          </div>
        )}
      </main>
    </div>
  );
};

interface PracticeGameScreenProps {
  state: PracticeState;
  onSelectOption: (optionIndex: number) => void;
  onNext: () => void;
  onPlayAgain: () => void;
  onExit: () => void;
}

export const PracticeGameScreen: React.FC<PracticeGameScreenProps> = ({
  state,
  onSelectOption,
  onNext,
  onPlayAgain,
  onExit,
}) => {
  const catMeta = getCategoryMeta(state.category);

  if (state.finished) {
    const accuracy = Math.round(
      (state.correctCount / Math.max(1, state.questions.length)) * 100
    );
    return (
      <div
        className="tb-game-page tb-practice-finish"
        style={{
          background: `linear-gradient(160deg, ${catMeta.startColor}, #2B125E 70%)`,
        }}
      >
        <ConfettiOverlay count={60} />
        <main className="tb-finish-card">
          <span className="tb-finish-emoji">🏆</span>
          <h2>¡Partida completada!</h2>
          <p>
            Categoría: <strong>{catMeta.emoji} {catMeta.title}</strong>
          </p>
          <div className="tb-finish-stats">
            <div className="tb-finish-stat">
              <strong>{state.score}</strong>
              <span>Puntos</span>
            </div>
            <div className="tb-finish-stat">
              <strong>
                {state.correctCount}/{state.questions.length}
              </strong>
              <span>Aciertos</span>
            </div>
            <div className="tb-finish-stat">
              <strong>{accuracy}%</strong>
              <span>Precisión</span>
            </div>
          </div>
          <div className="tb-finish-actions">
            <button
              type="button"
              className="tb-btn tb-btn-sunny tb-btn-lg tb-btn-block"
              onClick={onPlayAgain}
            >
              🎲 Jugar otra vez (orden nuevo)
            </button>
            <button
              type="button"
              className="tb-btn tb-btn-glass tb-btn-block"
              onClick={onExit}
            >
              ← Volver al inicio
            </button>
          </div>
        </main>
      </div>
    );
  }

  const question = state.questions[state.currentIndex];
  const meta = getCategoryMeta(question.category);
  const revealed = state.selectedOption !== null;
  const gotItRight = revealed && state.selectedOption === question.correctIndex;
  const isLast = state.currentIndex + 1 >= state.questions.length;
  const progressPct = Math.max(
    0,
    Math.min(100, (state.timeLeftSec / Math.max(1, state.durationSec)) * 100)
  );

  return (
    <div
      className="tb-game-page"
      style={{
        background: `linear-gradient(160deg, ${meta.startColor} 0%, #1F1147 58%, #160C33 100%)`,
      }}
    >
      {gotItRight && <ConfettiOverlay count={36} />}

      <header className="tb-game-header">
        <button type="button" className="tb-btn tb-btn-glass" onClick={onExit}>
          ← Salir
        </button>
        <div className="tb-game-round">
          <span>
            {meta.emoji} {meta.title} • Solo
          </span>
          <strong>
            Pregunta {state.currentIndex + 1} / {state.questions.length}
          </strong>
        </div>
        <div className={`tb-timer-badge ${state.timeLeftSec <= 5 ? "urgent" : ""}`}>
          ⏱ {state.timeLeftSec}s
        </div>
      </header>

      <div className="tb-timer-track">
        <div
          className={`tb-timer-fill ${state.timeLeftSec <= 5 ? "urgent" : ""}`}
          style={{ width: `${progressPct}%` }}
        />
      </div>

      <main className="tb-game-main">
        <section className="tb-question-card">
          <div className="tb-question-meta">
            <span className="tb-badge-emoji">{question.badgeEmoji}</span>
            <span className="tb-answered-pill">
              ⭐ {state.score} pts • 🔥 x{state.streak}
            </span>
          </div>
          <h2 className="tb-question-text">{question.prompt}</h2>
        </section>

        <section className="tb-options-grid">
          {question.options.map((opt, idx) => {
            const isSelected = state.selectedOption === idx;
            const isCorrect = idx === question.correctIndex;
            let stateClass = "";
            if (revealed) {
              stateClass = isCorrect ? "correct" : isSelected ? "wrong" : "dimmed";
            }

            return (
              <button
                key={idx}
                type="button"
                className={`tb-option-btn ${OPTION_COLORS[idx]} ${stateClass}`}
                onClick={() => onSelectOption(idx)}
                disabled={revealed}
              >
                <span className="tb-opt-shape">{OPTION_SHAPES[idx]}</span>
                <span className="tb-opt-label">{opt}</span>
                {revealed && isCorrect && <span className="tb-opt-mark">✓</span>}
                {revealed && isSelected && !isCorrect && (
                  <span className="tb-opt-mark">✕</span>
                )}
              </button>
            );
          })}
        </section>

        {revealed && (
          <section
            className={`tb-reveal-card ${
              gotItRight
                ? "win"
                : state.selectedOption === -1
                ? "timeout"
                : "miss"
            }`}
          >
            <h3>
              {gotItRight
                ? `🎉 ¡Excelente! Racha x${state.streak}`
                : state.selectedOption === -1
                ? "⏱ ¡Tiempo agotado!"
                : "😅 ¡Buena tentativa!"}
            </h3>
            <p className="tb-fun-fact">💡 {question.fact}</p>
            <button
              type="button"
              className="tb-btn tb-btn-sunny tb-btn-lg tb-btn-block"
              onClick={onNext}
            >
              {isLast ? "🏆 Ver Resultado Final" : "Siguiente Pregunta →"}
            </button>
          </section>
        )}
      </main>
    </div>
  );
};
