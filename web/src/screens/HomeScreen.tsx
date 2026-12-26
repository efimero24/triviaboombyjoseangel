import React, { useState } from "react";
import { TriviaAvatar } from "../components/AvatarArt";
import { countForCategory } from "../data/questions";
import {
  CATEGORIES,
  PLAYABLE_CATEGORIES,
  getCategoryMeta,
  type TriviaCategoryId,
  type TriviaRoom,
  type UserProfile,
} from "../data/types";
import { normalizeRoomCode } from "../lib/repository";
import { AvatarStudioScreen } from "./AvatarStudioScreen";

type HomeTab = "PLAY" | "AVATAR" | "ROOMS";

interface HomeScreenProps {
  profile: UserProfile;
  guestMode: boolean;
  myRooms: TriviaRoom[];
  busy: boolean;
  savingAvatar: boolean;
  onStartPractice: (cat: TriviaCategoryId) => void;
  onCreateRoom: (
    roomName: string,
    cat: TriviaCategoryId,
    questionCount: number,
    durationSec: number
  ) => void;
  onJoinRoom: (code: string) => void;
  onOpenRoom: (code: string) => void;
  onSaveAvatar: (
    nickname: string,
    avatarId: string,
    colorId: string,
    accessoryId: string
  ) => void;
  onSignOut: () => void;
  onRequireAuth: () => void;
  onToast: (msg: string) => void;
}

export const HomeScreen: React.FC<HomeScreenProps> = ({
  profile,
  guestMode,
  myRooms,
  busy,
  savingAvatar,
  onStartPractice,
  onCreateRoom,
  onJoinRoom,
  onOpenRoom,
  onSaveAvatar,
  onSignOut,
  onRequireAuth,
  onToast,
}) => {
  const [tab, setTab] = useState<HomeTab>("PLAY");
  const [joinCode, setJoinCode] = useState("");
  const [showCreate, setShowCreate] = useState(false);

  // Create room modal state
  const [roomName, setRoomName] = useState("");
  const [roomCat, setRoomCat] = useState<TriviaCategoryId>("MIX");
  const [questionCount, setQuestionCount] = useState(8);
  const [durationSec, setDurationSec] = useState(15);

  const openCreateModal = (cat: TriviaCategoryId = "MIX") => {
    if (guestMode) {
      onRequireAuth();
      return;
    }
    setRoomCat(cat);
    setRoomName(`Fiesta de ${profile.nickname}`.slice(0, 40));
    setShowCreate(true);
  };

  const handlePaste = async () => {
    try {
      const text = await navigator.clipboard.readText();
      const normalized = normalizeRoomCode(text);
      if (normalized) {
        setJoinCode(normalized);
        onToast(`Código pegado: ${normalized}`);
      } else {
        onToast("No hay código en el portapapeles");
      }
    } catch {
      onToast("Pega el código manualmente (Ctrl+V / mantener pulsado)");
    }
  };

  const handleJoinSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (guestMode) {
      onRequireAuth();
      return;
    }
    const clean = normalizeRoomCode(joinCode);
    if (clean.length < 4) {
      onToast("Escribe un código de 4 a 8 caracteres");
      return;
    }
    onJoinRoom(clean);
  };

  const handleCreateSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    setShowCreate(false);
    onCreateRoom(roomName, roomCat, questionCount, durationSec);
  };

  return (
    <div className="tb-shell">
      {/* Adaptive Side Rail (desktop) / Bottom Nav (mobile) */}
      <nav className="tb-nav" aria-label="Navegación principal">
        <div className="tb-nav-brand">
          <img
            src="/images/app_icon_triviaboom.jpg"
            alt="TriviaBoom"
            className="tb-nav-logo"
          />
          <span>TriviaBoom</span>
        </div>

        <div className="tb-nav-items">
          <button
            type="button"
            className={`tb-nav-btn ${tab === "PLAY" ? "active" : ""}`}
            onClick={() => setTab("PLAY")}
          >
            <span className="tb-nav-icon">🎮</span>
            <span>Jugar</span>
          </button>
          <button
            type="button"
            className={`tb-nav-btn ${tab === "AVATAR" ? "active" : ""}`}
            onClick={() => setTab("AVATAR")}
          >
            <span className="tb-nav-icon">🎭</span>
            <span>Avatar</span>
          </button>
          <button
            type="button"
            className={`tb-nav-btn ${tab === "ROOMS" ? "active" : ""}`}
            onClick={() => setTab("ROOMS")}
          >
            <span className="tb-nav-icon">🏠</span>
            <span>Salas</span>
            {myRooms.length > 0 && (
              <span className="tb-nav-badge">{myRooms.length}</span>
            )}
          </button>
        </div>

        <button
          type="button"
          className="tb-nav-signout"
          onClick={onSignOut}
          title={guestMode ? "Volver al inicio" : "Cerrar sesión"}
        >
          <span>{guestMode ? "🔑 Entrar" : "🚪 Salir"}</span>
        </button>
      </nav>

      {/* Main Content */}
      <div className="tb-main">
        {/* Top Greeting Header */}
        <header className="tb-topbar">
          <button
            type="button"
            className="tb-profile-chip"
            onClick={() => setTab("AVATAR")}
          >
            <TriviaAvatar
              avatarId={profile.avatarId}
              colorId={profile.avatarColorId}
              accessoryId={profile.avatarAccessory}
              size={48}
              borderWidth={3}
            />
            <div className="tb-profile-text">
              <span className="tb-hello">
                {guestMode ? "Modo Práctica 👋" : "¡Hola de nuevo!"}
              </span>
              <strong>{profile.nickname}</strong>
            </div>
          </button>

          <div className="tb-stats-row">
            <span className="tb-stat-pill">⭐ {profile.totalScore} pts</span>
            <span className="tb-stat-pill">🏆 {profile.wins}</span>
            <button
              type="button"
              className="tb-icon-btn tb-mobile-only"
              onClick={onSignOut}
              aria-label={guestMode ? "Iniciar sesión" : "Cerrar sesión"}
            >
              {guestMode ? "🔑" : "🚪"}
            </button>
          </div>
        </header>

        {tab === "PLAY" && (
          <div className="tb-content">
            {/* Hero Banner */}
            <section className="tb-hero-banner">
              <img
                src="/images/img_hero_party.jpg"
                alt="TriviaBoom Fiesta Mix"
                className="tb-hero-bg"
              />
              <div className="tb-hero-scrim" />
              <div className="tb-hero-body">
                <span className="tb-hero-chip">
                  🎲 Preguntas siempre aleatorias
                </span>
                <h2>¡Arma la sala y desafía a todos!</h2>
                <p>
                  {countForCategory("MIX")} preguntas en Música, Cultura, Cine y
                  Cómics. Compatible entre Web y Android.
                </p>
                <div className="tb-hero-actions">
                  <button
                    type="button"
                    className="tb-btn tb-btn-sunny"
                    onClick={() => openCreateModal("MIX")}
                    disabled={busy}
                  >
                    ➕ Crear Sala
                  </button>
                  <button
                    type="button"
                    className="tb-btn tb-btn-glass"
                    onClick={() => onStartPractice("MIX")}
                  >
                    ▶ Fiesta Mix Solo
                  </button>
                </div>
              </div>
            </section>

            {/* Join Room with Code */}
            <form className="tb-card tb-join-card" onSubmit={handleJoinSubmit}>
              <div className="tb-join-info">
                <h3>🔑 Unirme con código</h3>
                <p>Pídele el código de 6 letras al anfitrión</p>
              </div>
              <div className="tb-join-controls">
                <input
                  type="text"
                  className="tb-input tb-code-input"
                  value={joinCode}
                  onChange={(e) => setJoinCode(normalizeRoomCode(e.target.value))}
                  placeholder="EJ: BOOM24"
                  maxLength={8}
                  aria-label="Código de sala"
                />
                <button
                  type="button"
                  className="tb-btn tb-btn-outline"
                  onClick={handlePaste}
                >
                  📋 Pegar
                </button>
                <button
                  type="submit"
                  className="tb-btn tb-btn-primary"
                  disabled={busy}
                >
                  Entrar
                </button>
              </div>
            </form>

            {/* Categories Grid */}
            <div className="tb-section-header">
              <h2>Elige una categoría</h2>
              <span className="tb-count-pill">Sin repetir orden</span>
            </div>

            <div className="tb-cat-grid">
              {PLAYABLE_CATEGORIES.map((cat) => (
                <article key={cat.id} className="tb-cat-card">
                  <img src={cat.image} alt={cat.title} className="tb-cat-bg" />
                  <div
                    className="tb-cat-scrim"
                    style={{
                      background: `linear-gradient(180deg, ${cat.startColor}33 0%, ${cat.endColor}ee 100%)`,
                    }}
                  />
                  <div className="tb-cat-body">
                    <div className="tb-cat-top">
                      <span className="tb-cat-emoji">{cat.emoji}</span>
                      <span className="tb-cat-badge">
                        {countForCategory(cat.id)} preg.
                      </span>
                    </div>
                    <h3>{cat.title}</h3>
                    <p>{cat.subtitle}</p>
                    <div className="tb-cat-actions">
                      <button
                        type="button"
                        className="tb-cat-btn tb-cat-btn-room"
                        onClick={() => openCreateModal(cat.id)}
                        disabled={busy}
                      >
                        👥 Sala
                      </button>
                      <button
                        type="button"
                        className="tb-cat-btn tb-cat-btn-solo"
                        onClick={() => onStartPractice(cat.id)}
                      >
                        Solo ▶
                      </button>
                    </div>
                  </div>
                </article>
              ))}
            </div>
          </div>
        )}

        {tab === "AVATAR" && (
          <div className="tb-content">
            <AvatarStudioScreen
              profile={profile}
              saving={savingAvatar}
              onSave={onSaveAvatar}
              guestMode={guestMode}
            />
          </div>
        )}

        {tab === "ROOMS" && (
          <div className="tb-content">
            <div className="tb-section-header">
              <h2>Mis salas conectadas</h2>
              <button
                type="button"
                className="tb-btn tb-btn-primary"
                onClick={() => openCreateModal("MIX")}
              >
                ➕ Nueva Sala
              </button>
            </div>

            {guestMode ? (
              <div className="tb-empty-card">
                <span className="tb-empty-emoji">🌐</span>
                <h3>Inicia sesión para salas multijugador</h3>
                <p>
                  Al entrar con Google podrás crear salas en vivo, compartir código
                  y competir contra tus amigos en Web o Android.
                </p>
                <button
                  type="button"
                  className="tb-btn tb-btn-primary"
                  onClick={onRequireAuth}
                >
                  Entrar con Google
                </button>
              </div>
            ) : myRooms.length === 0 ? (
              <div className="tb-empty-card">
                <span className="tb-empty-emoji">🎉</span>
                <h3>Aún no tienes salas activas</h3>
                <p>
                  Crea tu primera sala o únete con el código de tus amigos desde la
                  pestaña Jugar.
                </p>
                <button
                  type="button"
                  className="tb-btn tb-btn-primary"
                  onClick={() => openCreateModal("MIX")}
                >
                  Crear mi primera sala
                </button>
              </div>
            ) : (
              <div className="tb-rooms-list">
                {myRooms.map((room) => {
                  const meta = getCategoryMeta(room.category);
                  const statusLabel =
                    room.status === "WAITING"
                      ? "En espera"
                      : room.status === "PLAYING"
                      ? "En juego"
                      : room.status === "REVEAL"
                      ? "Revelando"
                      : "Finalizada";
                  return (
                    <button
                      key={room.roomCode}
                      type="button"
                      className="tb-room-item"
                      onClick={() => onOpenRoom(room.roomCode)}
                    >
                      <img
                        src={meta.image}
                        alt={meta.title}
                        className="tb-room-thumb"
                      />
                      <div className="tb-room-info">
                        <div className="tb-room-title-row">
                          <strong>{room.roomName}</strong>
                          <span
                            className={`tb-status-pill status-${room.status.toLowerCase()}`}
                          >
                            {statusLabel}
                          </span>
                        </div>
                        <p>
                          Código <strong>{room.roomCode}</strong> • {meta.emoji}{" "}
                          {meta.title} • {room.playerCount} jug.
                        </p>
                      </div>
                      <span className="tb-room-arrow">→</span>
                    </button>
                  );
                })}
              </div>
            )}
          </div>
        )}
      </div>

      {/* Create Room Modal */}
      {showCreate && (
        <div
          className="tb-modal-backdrop"
          role="dialog"
          aria-modal="true"
          aria-labelledby="create-room-title"
          onClick={() => setShowCreate(false)}
        >
          <form
            className="tb-modal"
            onClick={(e) => e.stopPropagation()}
            onSubmit={handleCreateSubmit}
          >
            <div className="tb-modal-header">
              <h2 id="create-room-title">🎉 Crear nueva sala</h2>
              <button
                type="button"
                className="tb-icon-btn"
                onClick={() => setShowCreate(false)}
                aria-label="Cerrar"
              >
                ✕
              </button>
            </div>

            <label className="tb-field">
              <span className="tb-label">Nombre de la sala</span>
              <input
                type="text"
                className="tb-input"
                value={roomName}
                onChange={(e) => setRoomName(e.target.value.slice(0, 40))}
                maxLength={40}
                required
              />
            </label>

            <div className="tb-field">
              <span className="tb-label">Categoría</span>
              <div className="tb-cat-picker">
                {CATEGORIES.map((c) => {
                  const selected = c.id === roomCat;
                  return (
                    <button
                      key={c.id}
                      type="button"
                      className={`tb-cat-pick ${selected ? "selected" : ""}`}
                      onClick={() => setRoomCat(c.id)}
                    >
                      <img src={c.image} alt={c.title} />
                      <span>
                        {c.emoji} {c.title}
                      </span>
                    </button>
                  );
                })}
              </div>
            </div>

            <div className="tb-row-2">
              <div className="tb-field">
                <span className="tb-label">Preguntas</span>
                <div className="tb-seg-row">
                  {[5, 8, 12].map((n) => (
                    <button
                      key={n}
                      type="button"
                      className={`tb-seg-btn ${questionCount === n ? "selected" : ""}`}
                      onClick={() => setQuestionCount(n)}
                    >
                      {n}
                    </button>
                  ))}
                </div>
              </div>
              <div className="tb-field">
                <span className="tb-label">Tiempo / preg.</span>
                <div className="tb-seg-row">
                  {[12, 15, 20].map((s) => (
                    <button
                      key={s}
                      type="button"
                      className={`tb-seg-btn ${durationSec === s ? "selected" : ""}`}
                      onClick={() => setDurationSec(s)}
                    >
                      {s}s
                    </button>
                  ))}
                </div>
              </div>
            </div>

            <div className="tb-modal-actions">
              <button
                type="button"
                className="tb-btn tb-btn-outline"
                onClick={() => setShowCreate(false)}
              >
                Cancelar
              </button>
              <button
                type="submit"
                className="tb-btn tb-btn-primary"
                disabled={busy}
              >
                {busy ? "Creando..." : "¡Abrir Sala!"}
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
};
