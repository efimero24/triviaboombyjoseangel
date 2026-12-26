import React, { useEffect, useState } from "react";
import {
  AVATAR_ACCESSORIES,
  AVATAR_CHARACTERS,
  AVATAR_PALETTES,
  TriviaAvatar,
  getCharacterLabel,
} from "../components/AvatarArt";
import type { UserProfile } from "../data/types";

interface AvatarStudioScreenProps {
  profile: UserProfile;
  saving: boolean;
  onSave: (
    nickname: string,
    avatarId: string,
    colorId: string,
    accessoryId: string
  ) => void;
  guestMode?: boolean;
}

export const AvatarStudioScreen: React.FC<AvatarStudioScreenProps> = ({
  profile,
  saving,
  onSave,
  guestMode = false,
}) => {
  const [nickname, setNickname] = useState(profile.nickname);
  const [avatarId, setAvatarId] = useState(profile.avatarId);
  const [colorId, setColorId] = useState(profile.avatarColorId);
  const [accessoryId, setAccessoryId] = useState(profile.avatarAccessory);

  useEffect(() => {
    setNickname(profile.nickname);
    setAvatarId(profile.avatarId);
    setColorId(profile.avatarColorId);
    setAccessoryId(profile.avatarAccessory);
  }, [profile]);

  const handleRandomize = () => {
    const randChar =
      AVATAR_CHARACTERS[Math.floor(Math.random() * AVATAR_CHARACTERS.length)];
    const randPal =
      AVATAR_PALETTES[Math.floor(Math.random() * AVATAR_PALETTES.length)];
    const randAcc =
      AVATAR_ACCESSORIES[Math.floor(Math.random() * AVATAR_ACCESSORIES.length)];
    setAvatarId(randChar.id);
    setColorId(randPal.id);
    setAccessoryId(randAcc.id);
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSave(nickname.trim() || "Estrella Pop", avatarId, colorId, accessoryId);
  };

  return (
    <form className="tb-studio" onSubmit={handleSubmit}>
      <section className="tb-studio-stage">
        <div className="tb-stage-top">
          <span className="tb-stage-label">Vista previa en vivo</span>
          <button
            type="button"
            className="tb-chip-btn"
            onClick={handleRandomize}
          >
            🎲 Sorpréndeme
          </button>
        </div>

        <div className="tb-stage-center">
          <TriviaAvatar
            avatarId={avatarId}
            colorId={colorId}
            accessoryId={accessoryId}
            size={128}
            bounce
            borderWidth={5}
          />
          <h2 className="tb-stage-name">{nickname.trim() || "Estrella Pop"}</h2>
          <span className="tb-stage-sub">{getCharacterLabel(avatarId)}</span>
        </div>
      </section>

      <section className="tb-card tb-studio-controls">
        <label className="tb-field">
          <span className="tb-label">Tu apodo en la sala (máx. 24)</span>
          <input
            type="text"
            className="tb-input"
            value={nickname}
            onChange={(e) => setNickname(e.target.value.slice(0, 24))}
            placeholder="Ej: ReinaPop, Cinéfilo88..."
            maxLength={24}
            required
          />
        </label>

        <div className="tb-section-block">
          <div className="tb-section-header">
            <h3>Personaje</h3>
            <span className="tb-count-pill">{AVATAR_CHARACTERS.length}</span>
          </div>
          <div className="tb-avatar-grid">
            {AVATAR_CHARACTERS.map((char) => {
              const selected = char.id === avatarId;
              return (
                <button
                  key={char.id}
                  type="button"
                  className={`tb-pick-avatar ${selected ? "selected" : ""}`}
                  onClick={() => setAvatarId(char.id)}
                  aria-pressed={selected}
                >
                  <TriviaAvatar
                    avatarId={char.id}
                    colorId={colorId}
                    accessoryId={selected ? accessoryId : "none"}
                    size={54}
                    borderWidth={selected ? 3 : 2}
                    borderColor={selected ? "#6C2BD9" : "#fff"}
                  />
                  <span>{char.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        <div className="tb-section-block">
          <div className="tb-section-header">
            <h3>Color de fondo</h3>
            <span className="tb-count-pill">{AVATAR_PALETTES.length}</span>
          </div>
          <div className="tb-palette-row">
            {AVATAR_PALETTES.map((pal) => {
              const selected = pal.id === colorId;
              return (
                <button
                  key={pal.id}
                  type="button"
                  className={`tb-palette-btn ${selected ? "selected" : ""}`}
                  style={{
                    background: `linear-gradient(135deg, ${pal.start}, ${pal.end})`,
                  }}
                  onClick={() => setColorId(pal.id)}
                  title={pal.label}
                  aria-label={`Color ${pal.label}`}
                  aria-pressed={selected}
                >
                  {selected ? "✓" : ""}
                </button>
              );
            })}
          </div>
        </div>

        <div className="tb-section-block">
          <div className="tb-section-header">
            <h3>Accesorio</h3>
            <span className="tb-count-pill">{AVATAR_ACCESSORIES.length}</span>
          </div>
          <div className="tb-acc-grid">
            {AVATAR_ACCESSORIES.map((acc) => {
              const selected = acc.id === accessoryId;
              return (
                <button
                  key={acc.id}
                  type="button"
                  className={`tb-acc-btn ${selected ? "selected" : ""}`}
                  onClick={() => setAccessoryId(acc.id)}
                  aria-pressed={selected}
                >
                  <span className="tb-acc-emoji">{acc.badge}</span>
                  <span>{acc.label}</span>
                </button>
              );
            })}
          </div>
        </div>

        <button
          type="submit"
          className="tb-btn tb-btn-primary tb-btn-block"
          disabled={saving}
        >
          {saving
            ? "Guardando..."
            : guestMode
            ? "Guardar avatar local ✨"
            : "Guardar mi avatar ✨"}
        </button>
      </section>
    </form>
  );
};
