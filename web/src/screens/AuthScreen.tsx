import React from "react";
import { TriviaAvatar } from "../components/AvatarArt";
import { isFirebaseConfigured } from "../lib/firebase";
import { ALL_QUESTIONS } from "../data/questions";

interface AuthScreenProps {
  loading: boolean;
  onGoogleSignIn: () => void;
  onGuestPractice: () => void;
  errorMessage?: string | null;
}

const PREVIEW_AVATARS = [
  { id: "fox", color: "coral", acc: "crown" },
  { id: "axolotl", color: "candy", acc: "music" },
  { id: "unicorn", color: "violet", acc: "star" },
  { id: "dragon", color: "sunset", acc: "fire" },
  { id: "robot", color: "aqua", acc: "headphones" },
];

export const AuthScreen: React.FC<AuthScreenProps> = ({
  loading,
  onGoogleSignIn,
  onGuestPractice,
  errorMessage,
}) => {
  return (
    <div className="tb-auth-page">
      <div className="tb-auth-glow tb-glow-1" />
      <div className="tb-auth-glow tb-glow-2" />
      <main className="tb-auth-card">
        <div className="tb-brand-row">
          <img
            src="/images/app_icon_triviaboom.jpg"
            alt="Logo TriviaBoom"
            className="tb-brand-icon"
          />
          <div>
            <h1 className="tb-brand-title">TriviaBoom</h1>
            <span className="tb-brand-pill">
              Web &amp; Android • {ALL_QUESTIONS.length} preguntas
            </span>
          </div>
        </div>

        <div className="tb-auth-hero">
          <img
            src="/images/img_hero_party.jpg"
            alt="Fiesta TriviaBoom"
            className="tb-auth-hero-img"
          />
          <div className="tb-auth-hero-overlay">
            <span className="tb-hero-chip">🎉 Salas en vivo</span>
            <h2 className="tb-auth-headline">
              ¡Compite en una sola sala con tus amigos desde móvil o compu!
            </h2>
          </div>
        </div>

        <div className="tb-avatar-parade" aria-label="Avatares destacados">
          {PREVIEW_AVATARS.map((a, idx) => (
            <div
              key={a.id}
              className="tb-parade-item"
              style={{ animationDelay: `${idx * 0.16}s` }}
            >
              <TriviaAvatar
                avatarId={a.id}
                colorId={a.color}
                accessoryId={a.acc}
                size={58}
                bounce={idx === 2}
                showHostCrown={idx === 2}
              />
            </div>
          ))}
        </div>

        <div className="tb-steps-row">
          <div className="tb-step-chip">
            <span className="tb-step-num">1</span>
            <span>Elige tu avatar</span>
          </div>
          <div className="tb-step-chip">
            <span className="tb-step-num">2</span>
            <span>Crea o únete</span>
          </div>
          <div className="tb-step-chip">
            <span className="tb-step-num">3</span>
            <span>¡A ganar!</span>
          </div>
        </div>

        {errorMessage && (
          <div className="tb-alert tb-alert-error" role="alert">
            {errorMessage}
          </div>
        )}

        {!isFirebaseConfigured && (
          <div className="tb-alert tb-alert-info">
            <strong>Modo Práctica listo:</strong> Para activar salas multijugador
            online con Google, configura las variables <code>VITE_FIREBASE_*</code>{" "}
            en Netlify, Vercel o tu archivo <code>.env</code>.
          </div>
        )}

        <div className="tb-auth-actions">
          <button
            type="button"
            className="tb-btn tb-btn-google"
            onClick={onGoogleSignIn}
            disabled={loading || !isFirebaseConfigured}
          >
            <svg width="20" height="20" viewBox="0 0 24 24" aria-hidden="true">
              <path
                fill="#4285F4"
                d="M23.52 12.27c0-.85-.08-1.68-.22-2.48H12v4.69h6.46a5.52 5.52 0 0 1-2.4 3.62v3h3.88c2.27-2.09 3.58-5.17 3.58-8.83z"
              />
              <path
                fill="#34A853"
                d="M12 24c3.24 0 5.95-1.07 7.93-2.9l-3.88-3c-1.07.72-2.45 1.15-4.05 1.15-3.12 0-5.77-2.11-6.72-4.95H1.27v3.1A12 12 0 0 0 12 24z"
              />
              <path
                fill="#FBBC05"
                d="M5.28 14.3a7.2 7.2 0 0 1 0-4.6V6.6H1.27a12 12 0 0 0 0 10.8l4.01-3.1z"
              />
              <path
                fill="#EA4335"
                d="M12 4.75c1.76 0 3.34.61 4.58 1.8l3.44-3.44C17.95 1.19 15.24 0 12 0A12 12 0 0 0 1.27 6.6l4.01 3.1C6.23 6.86 8.88 4.75 12 4.75z"
              />
            </svg>
            <span>
              {loading ? "Conectando..." : "Entrar con Google (Salas en vivo)"}
            </span>
          </button>

          <button
            type="button"
            className="tb-btn tb-btn-practice"
            onClick={onGuestPractice}
          >
            ⚡ Jugar ya sin registro (Práctica)
          </button>
        </div>

        <p className="tb-auth-footer">
          Incluye Música (Cher, Madonna y Michael Jackson), Cultura General, Cine y
          Cómics clásicos • 24 avatares personalizables.
        </p>
      </main>
    </div>
  );
};
