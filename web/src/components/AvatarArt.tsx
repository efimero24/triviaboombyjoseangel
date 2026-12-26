import React from "react";

export interface AvatarCharacter {
  id: string;
  label: string;
}

export interface AvatarPalette {
  id: string;
  label: string;
  start: string;
  end: string;
}

export interface AvatarAccessory {
  id: string;
  label: string;
  badge: string;
}

export const AVATAR_CHARACTERS: AvatarCharacter[] = [
  { id: "fox", label: "Zorro Pop" },
  { id: "cat", label: "Gata Disco" },
  { id: "robot", label: "Robot Retro" },
  { id: "panda", label: "Panda Cine" },
  { id: "frog", label: "Rana Cómic" },
  { id: "octopus", label: "Pulpo DJ" },
  { id: "tiger", label: "Tigre Estrella" },
  { id: "owl", label: "Búho Sabio" },
  { id: "penguin", label: "Pingüino Rayo" },
  { id: "lion", label: "León Dorado" },
  { id: "bunny", label: "Conejo Funky" },
  { id: "dragon", label: "Dragón Pop" },
  { id: "koala", label: "Koala Cool" },
  { id: "unicorn", label: "Unicornio" },
  { id: "dino", label: "Dino Pop" },
  { id: "shark", label: "Tiburón Rock" },
  { id: "bear", label: "Oso Miel" },
  { id: "monkey", label: "Mono Ritmo" },
  { id: "alien", label: "Alien Disco" },
  { id: "ghost", label: "Fantasma Pop" },
  { id: "flamingo", label: "Flamenco Sol" },
  { id: "bee", label: "Abeja Boom" },
  { id: "axolotl", label: "Ajolote Neón" },
  { id: "wolf", label: "Lobo Estelar" },
];

export const AVATAR_PALETTES: AvatarPalette[] = [
  { id: "coral", label: "Coral", start: "#FF6B8B", end: "#FF9F43" },
  { id: "violet", label: "Violeta", start: "#7C3AED", end: "#EC4899" },
  { id: "aqua", label: "Turquesa", start: "#00D2A8", end: "#2F80ED" },
  { id: "sunny", label: "Sol", start: "#FFD000", end: "#FF7A00" },
  { id: "berry", label: "Mora", start: "#E11D48", end: "#9333EA" },
  { id: "lime", label: "Lima", start: "#22C55E", end: "#06B6D4" },
  { id: "sky", label: "Cielo", start: "#38BDF8", end: "#6366F1" },
  { id: "candy", label: "Dulce", start: "#F472B6", end: "#A78BFA" },
  { id: "sunset", label: "Ocaso", start: "#FF512F", end: "#DD2476" },
  { id: "aurora", label: "Aurora", start: "#00C9FF", end: "#92FE9D" },
];

export const AVATAR_ACCESSORIES: AvatarAccessory[] = [
  { id: "none", label: "Libre", badge: "✨" },
  { id: "crown", label: "Corona", badge: "👑" },
  { id: "headphones", label: "Audífonos", badge: "🎧" },
  { id: "glasses", label: "Lentes", badge: "🕶️" },
  { id: "star", label: "Estrella", badge: "⭐" },
  { id: "hat", label: "Fiesta", badge: "🎉" },
  { id: "bolt", label: "Rayo", badge: "⚡" },
  { id: "heart", label: "Corazón", badge: "💖" },
  { id: "mic", label: "Popstar", badge: "🎤" },
  { id: "clapper", label: "Cine", badge: "🎬" },
  { id: "music", label: "Nota", badge: "🎵" },
  { id: "fire", label: "Fuego", badge: "🔥" },
];

export function getPalette(id: string): AvatarPalette {
  return AVATAR_PALETTES.find((p) => p.id === id) ?? AVATAR_PALETTES[0];
}

export function getCharacterLabel(id: string): string {
  return AVATAR_CHARACTERS.find((c) => c.id === id)?.label ?? "Zorro Pop";
}

function Eyes({ cx = 50, cy = 53, gap = 12, r = 4.2, color = "#231338" }) {
  return (
    <>
      <circle cx={cx - gap} cy={cy} r={r} fill={color} />
      <circle cx={cx + gap} cy={cy} r={r} fill={color} />
      <circle cx={cx - gap - r * 0.25} cy={cy - r * 0.25} r={r * 0.36} fill="#fff" />
      <circle cx={cx + gap - r * 0.25} cy={cy - r * 0.25} r={r * 0.36} fill="#fff" />
    </>
  );
}

function Smile({ cx = 50, y = 66, w = 10, color = "#231338" }) {
  return (
    <path
      d={`M ${cx - w} ${y} Q ${cx} ${y + w * 0.85} ${cx + w} ${y}`}
      fill="none"
      stroke={color}
      strokeWidth={3.2}
      strokeLinecap="round"
    />
  );
}

function renderCharacter(id: string) {
  switch (id) {
    case "fox":
      return (
        <>
          <polygon points="22,46 18,16 44,30" fill="#FF6D2D" />
          <polygon points="78,46 82,16 56,30" fill="#FF6D2D" />
          <polygon points="26,40 23,22 39,32" fill="#231338" />
          <polygon points="74,40 77,22 61,32" fill="#231338" />
          <circle cx="50" cy="56" r="30" fill="#FF6D2D" />
          <circle cx="50" cy="64" r="19" fill="#FFF5EA" />
          <Eyes cy={53} />
          <circle cx="50" cy="62" r="4" fill="#231338" />
          <Smile y={67} w={9} />
        </>
      );
    case "cat":
      return (
        <>
          <polygon points="24,46 20,18 44,32" fill="#FEF0FF" />
          <polygon points="76,46 80,18 56,32" fill="#FEF0FF" />
          <polygon points="28,40 25,24 40,34" fill="#FF8EC7" />
          <polygon points="72,40 75,24 60,34" fill="#FF8EC7" />
          <circle cx="50" cy="56" r="30" fill="#FEF0FF" />
          <circle cx="33" cy="62" r="5.5" fill="rgba(255,92,138,0.4)" />
          <circle cx="67" cy="62" r="5.5" fill="rgba(255,92,138,0.4)" />
          <Eyes cy={52} />
          <circle cx="50" cy="61" r="3.5" fill="#FF8EC7" />
          <Smile y={66} w={8} />
          <line x1="18" y1="58" x2="36" y2="60" stroke="#6B5387" strokeWidth="2" strokeLinecap="round" />
          <line x1="82" y1="58" x2="64" y2="60" stroke="#6B5387" strokeWidth="2" strokeLinecap="round" />
        </>
      );
    case "robot":
      return (
        <>
          <line x1="50" y1="12" x2="50" y2="28" stroke="#fff" strokeWidth="4" strokeLinecap="round" />
          <circle cx="50" cy="12" r="5.5" fill="#FFD000" />
          <rect x="20" y="30" width="60" height="50" rx="14" fill="#DCEBFF" />
          <rect x="27" y="42" width="46" height="22" rx="9" fill="#1F2B57" />
          <circle cx="40" cy="53" r="5.5" fill="#00F5D4" />
          <circle cx="60" cy="53" r="5.5" fill="#00F5D4" />
          <rect x="40" y="70" width="20" height="4.5" rx="2.2" fill="#FF6B8B" />
        </>
      );
    case "panda":
      return (
        <>
          <circle cx="28" cy="34" r="12" fill="#231338" />
          <circle cx="72" cy="34" r="12" fill="#231338" />
          <circle cx="50" cy="56" r="30" fill="#fff" />
          <ellipse cx="38" cy="52" rx="8.5" ry="7.2" fill="#231338" />
          <ellipse cx="62" cy="52" rx="8.5" ry="7.2" fill="#231338" />
          <circle cx="38" cy="52" r="3.6" fill="#fff" />
          <circle cx="62" cy="52" r="3.6" fill="#fff" />
          <circle cx="50" cy="62" r="4" fill="#231338" />
          <Smile y={67} w={8} />
        </>
      );
    case "frog":
      return (
        <>
          <circle cx="33" cy="36" r="11" fill="#4ADE80" />
          <circle cx="67" cy="36" r="11" fill="#4ADE80" />
          <ellipse cx="50" cy="60" rx="33" ry="24" fill="#4ADE80" />
          <ellipse cx="50" cy="68" rx="22" ry="11" fill="#BBF7D0" />
          <circle cx="33" cy="36" r="6.5" fill="#fff" />
          <circle cx="67" cy="36" r="6.5" fill="#fff" />
          <circle cx="33" cy="36" r="3.5" fill="#231338" />
          <circle cx="67" cy="36" r="3.5" fill="#231338" />
          <Smile y={63} w={13} />
        </>
      );
    case "octopus":
      return (
        <>
          {[-24, -12, 0, 12, 24].map((dx) => (
            <circle key={dx} cx={50 + dx} cy={78} r="7.5" fill="#A855F7" />
          ))}
          <circle cx="50" cy="54" r="30" fill="#A855F7" />
          <circle cx="36" cy="38" r="5.5" fill="#D8B4FE" />
          <Eyes cy={54} />
          <circle cx="34" cy="62" r="5" fill="#FFD6E8" />
          <circle cx="66" cy="62" r="5" fill="#FFD6E8" />
          <Smile y={64} w={8} />
        </>
      );
    case "tiger":
      return (
        <>
          <circle cx="28" cy="34" r="11" fill="#FFA526" />
          <circle cx="72" cy="34" r="11" fill="#FFA526" />
          <circle cx="50" cy="56" r="30" fill="#FFA526" />
          <rect x="47" y="28" width="6" height="12" rx="3" fill="#231338" />
          <rect x="21" y="52" width="11" height="4" rx="2" fill="#231338" />
          <rect x="68" y="52" width="11" height="4" rx="2" fill="#231338" />
          <circle cx="50" cy="65" r="14" fill="#FFF4DC" />
          <Eyes cy={52} />
          <circle cx="50" cy="61" r="3.6" fill="#FF5E7E" />
          <Smile y={66} w={8} />
        </>
      );
    case "owl":
      return (
        <>
          <polygon points="26,44 22,19 42,31" fill="#9E6B47" />
          <polygon points="74,44 78,19 58,31" fill="#9E6B47" />
          <circle cx="50" cy="56" r="30" fill="#9E6B47" />
          <circle cx="38" cy="53" r="12.5" fill="#FFF3D6" />
          <circle cx="62" cy="53" r="12.5" fill="#FFF3D6" />
          <Eyes cy={53} r={5.4} />
          <polygon points="45,60 55,60 50,70" fill="#FFB800" />
        </>
      );
    case "penguin":
      return (
        <>
          <circle cx="50" cy="56" r="31" fill="#283459" />
          <circle cx="41" cy="56" r="14" fill="#fff" />
          <circle cx="59" cy="56" r="14" fill="#fff" />
          <ellipse cx="50" cy="66" rx="21" ry="13" fill="#fff" />
          <Eyes cy={52} />
          <polygon points="44,61 56,61 50,71" fill="#FF9800" />
        </>
      );
    case "lion":
      return (
        <>
          {Array.from({ length: 10 }).map((_, i) => {
            const ang = (i * 36 * Math.PI) / 180;
            return (
              <circle
                key={i}
                cx={50 + Math.cos(ang) * 26}
                cy={56 + Math.sin(ang) * 26}
                r="12"
                fill="#D96B1B"
              />
            );
          })}
          <circle cx="50" cy="56" r="25" fill="#FFCA3A" />
          <Eyes cy={53} gap={10} r={3.8} />
          <circle cx="50" cy="61" r="3.6" fill="#7D3B16" />
          <Smile y={66} w={8} />
        </>
      );
    case "bunny":
      return (
        <>
          <ellipse cx="36" cy="24" rx="8" ry="18" fill="#FFF8FC" />
          <ellipse cx="36" cy="25" rx="4.5" ry="12" fill="#FFB3D9" />
          <ellipse cx="64" cy="24" rx="8" ry="18" fill="#FFF8FC" />
          <ellipse cx="64" cy="25" rx="4.5" ry="12" fill="#FFB3D9" />
          <circle cx="50" cy="59" r="28" fill="#FFF8FC" />
          <circle cx="34" cy="65" r="5" fill="rgba(255,92,138,0.4)" />
          <circle cx="66" cy="65" r="5" fill="rgba(255,92,138,0.4)" />
          <Eyes cy={56} />
          <circle cx="50" cy="64" r="3.4" fill="#FFB3D9" />
          <Smile y={69} w={7} />
        </>
      );
    case "dragon":
      return (
        <>
          <polygon points="30,44 22,19 42,30" fill="#FFD000" />
          <polygon points="70,44 78,19 58,30" fill="#FFD000" />
          <circle cx="50" cy="56" r="30" fill="#10B981" />
          <ellipse cx="50" cy="67" rx="19" ry="11" fill="#A7F3D0" />
          <Eyes cy={52} />
          <circle cx="44" cy="63" r="2.2" fill="#047857" />
          <circle cx="56" cy="63" r="2.2" fill="#047857" />
          <Smile y={68} w={10} />
        </>
      );
    case "koala":
      return (
        <>
          <circle cx="23" cy="43" r="14" fill="#A0AEC0" />
          <circle cx="23" cy="43" r="8" fill="#E2E8F0" />
          <circle cx="77" cy="43" r="14" fill="#A0AEC0" />
          <circle cx="77" cy="43" r="8" fill="#E2E8F0" />
          <circle cx="50" cy="56" r="29" fill="#A0AEC0" />
          <Eyes cy={52} />
          <ellipse cx="50" cy="62" rx="7" ry="8.5" fill="#231338" />
          <Smile y={72} w={7} />
        </>
      );
    case "unicorn":
      return (
        <>
          <polygon points="44,32 50,10 56,32" fill="#FFD000" />
          <circle cx="38" cy="34" r="8" fill="#FF477E" />
          <circle cx="62" cy="35" r="7.5" fill="#FFD000" />
          <circle cx="32" cy="42" r="7" fill="#00E5FF" />
          <circle cx="50" cy="57" r="28" fill="#fff" />
          <circle cx="34" cy="63" r="5" fill="rgba(255,102,196,0.45)" />
          <circle cx="66" cy="63" r="5" fill="rgba(255,102,196,0.45)" />
          <Eyes cy={54} />
          <Smile y={66} w={8} color="#FF66C4" />
        </>
      );
    case "dino":
      return (
        <>
          <circle cx="43" cy="27" r="7" fill="#FFB800" />
          <circle cx="55" cy="28" r="8" fill="#FFB800" />
          <circle cx="67" cy="35" r="6" fill="#FFB800" />
          <ellipse cx="50" cy="57" rx="31" ry="26" fill="#22C55E" />
          <circle cx="32" cy="69" r="5" fill="#BBF7D0" />
          <circle cx="68" cy="66" r="4" fill="#BBF7D0" />
          <Eyes cy={51} />
          <Smile y={65} w={13} />
        </>
      );
    case "shark":
      return (
        <>
          <polygon points="41,34 50,12 59,34" fill="#38BDF8" />
          <ellipse cx="50" cy="57" rx="32" ry="25" fill="#38BDF8" />
          <ellipse cx="50" cy="67" rx="22" ry="11" fill="#E0F2FE" />
          <Eyes cy={52} gap={13} />
          <Smile y={65} w={11} />
        </>
      );
    case "bear":
      return (
        <>
          <circle cx="28" cy="34" r="12" fill="#B46B3A" />
          <circle cx="28" cy="34" r="6" fill="#F6D5B0" />
          <circle cx="72" cy="34" r="12" fill="#B46B3A" />
          <circle cx="72" cy="34" r="6" fill="#F6D5B0" />
          <circle cx="50" cy="56" r="30" fill="#B46B3A" />
          <ellipse cx="50" cy="65" rx="15" ry="11" fill="#F6D5B0" />
          <Eyes cy={51} />
          <circle cx="50" cy="62" r="4.5" fill="#231338" />
          <Smile y={68} w={7} />
        </>
      );
    case "monkey":
      return (
        <>
          <circle cx="20" cy="54" r="11" fill="#8D5524" />
          <circle cx="20" cy="54" r="6.5" fill="#F1C27D" />
          <circle cx="80" cy="54" r="11" fill="#8D5524" />
          <circle cx="80" cy="54" r="6.5" fill="#F1C27D" />
          <circle cx="50" cy="56" r="29" fill="#8D5524" />
          <circle cx="41" cy="52" r="13" fill="#F1C27D" />
          <circle cx="59" cy="52" r="13" fill="#F1C27D" />
          <ellipse cx="50" cy="66" rx="20" ry="12" fill="#F1C27D" />
          <Eyes cy={52} gap={10} r={3.8} />
          <Smile y={66} w={11} />
        </>
      );
    case "alien":
      return (
        <>
          <line x1="40" y1="34" x2="32" y2="16" stroke="#84CC16" strokeWidth="4" strokeLinecap="round" />
          <circle cx="32" cy="16" r="5" fill="#FFD000" />
          <line x1="60" y1="34" x2="68" y2="16" stroke="#84CC16" strokeWidth="4" strokeLinecap="round" />
          <circle cx="68" cy="16" r="5" fill="#FFD000" />
          <ellipse cx="50" cy="56" rx="29" ry="26" fill="#84CC16" />
          <ellipse cx="38" cy="53" rx="7" ry="9" fill="#231338" />
          <ellipse cx="62" cy="53" rx="7" ry="9" fill="#231338" />
          <circle cx="36" cy="50" r="2.8" fill="#fff" />
          <circle cx="60" cy="50" r="2.8" fill="#fff" />
          <Smile y={68} w={8} />
        </>
      );
    case "ghost":
      return (
        <>
          <circle cx="50" cy="48" r="27" fill="#fff" />
          <rect x="23" y="48" width="54" height="29" fill="#fff" />
          <circle cx="32" cy="77" r="9.5" fill="#fff" />
          <circle cx="50" cy="77" r="9.5" fill="#fff" />
          <circle cx="68" cy="77" r="9.5" fill="#fff" />
          <circle cx="34" cy="58" r="5" fill="rgba(255,92,138,0.4)" />
          <circle cx="66" cy="58" r="5" fill="rgba(255,92,138,0.4)" />
          <Eyes cy={50} />
          <circle cx="50" cy="64" r="3.8" fill="#231338" />
        </>
      );
    case "flamingo":
      return (
        <>
          <circle cx="50" cy="56" r="28" fill="#FF5CA8" />
          <circle cx="32" cy="66" r="11" fill="#FF8BC2" />
          <circle cx="68" cy="66" r="11" fill="#FF8BC2" />
          <Eyes cy={49} gap={10} />
          <polygon points="43,56 57,56 50,72" fill="#fff" />
          <polygon points="46,64 54,64 50,72" fill="#231338" />
        </>
      );
    case "bee":
      return (
        <>
          <circle cx="22" cy="48" r="13" fill="rgba(255,255,255,0.8)" />
          <circle cx="78" cy="48" r="13" fill="rgba(255,255,255,0.8)" />
          <circle cx="50" cy="56" r="28" fill="#FFD000" />
          <rect x="24" y="64" width="52" height="7" rx="3.5" fill="#231338" />
          <rect x="31" y="74" width="38" height="6" rx="3" fill="#231338" />
          <Eyes cy={51} />
          <Smile y={58} w={7} />
        </>
      );
    case "axolotl":
      return (
        <>
          <ellipse cx="16" cy="44" rx="9" ry="3.8" fill="#FF2E93" />
          <ellipse cx="14" cy="55" rx="9" ry="3.8" fill="#FF2E93" />
          <ellipse cx="84" cy="44" rx="9" ry="3.8" fill="#FF2E93" />
          <ellipse cx="86" cy="55" rx="9" ry="3.8" fill="#FF2E93" />
          <ellipse cx="50" cy="56" rx="28" ry="23" fill="#FF9ECE" />
          <Eyes cy={53} gap={13} />
          <circle cx="32" cy="61" r="4.8" fill="rgba(255,46,147,0.45)" />
          <circle cx="68" cy="61" r="4.8" fill="rgba(255,46,147,0.45)" />
          <Smile y={63} w={10} />
        </>
      );
    default: // wolf
      return (
        <>
          <polygon points="24,46 18,16 44,31" fill="#64748B" />
          <polygon points="76,46 82,16 56,31" fill="#64748B" />
          <polygon points="28,40 24,22 40,33" fill="#F1F5F9" />
          <polygon points="72,40 76,22 60,33" fill="#F1F5F9" />
          <circle cx="50" cy="56" r="30" fill="#64748B" />
          <circle cx="50" cy="64" r="18" fill="#F1F5F9" />
          <Eyes cy={53} color="#00E5FF" />
          <circle cx="50" cy="62" r="4.2" fill="#231338" />
          <Smile y={67} w={9} />
        </>
      );
  }
}

function renderAccessory(id: string) {
  switch (id) {
    case "crown":
      return (
        <polygon
          points="28,24 26,8 40,16 50,5 60,16 74,8 72,24"
          fill="#FFC800"
          stroke="#B45309"
          strokeWidth="2"
        />
      );
    case "glasses":
      return (
        <>
          <rect x="20" y="45" width="24" height="14" rx="4" fill="#1E1138" stroke="#fff" strokeWidth="2.2" />
          <rect x="56" y="45" width="24" height="14" rx="4" fill="#1E1138" stroke="#fff" strokeWidth="2.2" />
          <line x1="44" y1="52" x2="56" y2="52" stroke="#fff" strokeWidth="2.5" />
        </>
      );
    case "headphones":
      return (
        <>
          <path d="M 14 52 A 36 32 0 0 1 86 52" fill="none" stroke="#00E5FF" strokeWidth="6" strokeLinecap="round" />
          <rect x="6" y="43" width="11" height="22" rx="5" fill="#FF4D7D" />
          <rect x="83" y="43" width="11" height="22" rx="5" fill="#FF4D7D" />
        </>
      );
    case "hat":
      return (
        <>
          <polygon points="32,26 50,2 68,26" fill="#FF4D7D" />
          <circle cx="50" cy="6" r="5" fill="#FFD000" />
        </>
      );
    case "star":
      return (
        <>
          <circle cx="76" cy="20" r="9" fill="#FFD000" />
          <circle cx="76" cy="20" r="4" fill="#fff" />
        </>
      );
    case "bolt":
      return <polygon points="78,8 68,22 76,22 70,35 85,18 77,18" fill="#FFE600" />;
    case "heart":
      return (
        <>
          <circle cx="72" cy="18" r="6.5" fill="#FF2E63" />
          <circle cx="81" cy="18" r="6.5" fill="#FF2E63" />
        </>
      );
    case "mic":
      return (
        <>
          <line x1="80" y1="74" x2="72" y2="58" stroke="#1E1138" strokeWidth="4.5" strokeLinecap="round" />
          <circle cx="70" cy="54" r="7.5" fill="#FFD000" />
        </>
      );
    case "clapper":
      return (
        <>
          <rect x="64" y="10" width="24" height="17" rx="4" fill="#1E1138" />
          <line x1="66" y1="16" x2="86" y2="16" stroke="#fff" strokeWidth="2.5" />
        </>
      );
    case "music":
      return (
        <>
          <circle cx="72" cy="24" r="6" fill="#00E5FF" />
          <line x1="77" y1="24" x2="77" y2="10" stroke="#00E5FF" strokeWidth="3.5" strokeLinecap="round" />
          <line x1="77" y1="10" x2="85" y2="14" stroke="#00E5FF" strokeWidth="3" strokeLinecap="round" />
        </>
      );
    case "fire":
      return (
        <>
          <circle cx="76" cy="20" r="8.5" fill="#FF5722" />
          <circle cx="76" cy="22" r="4.8" fill="#FFEB3B" />
        </>
      );
    default:
      return null;
  }
}

interface TriviaAvatarProps {
  avatarId: string;
  colorId: string;
  accessoryId?: string;
  size?: number;
  bounce?: boolean;
  showHostCrown?: boolean;
  reactionEmoji?: string;
  borderColor?: string;
  borderWidth?: number;
}

export const TriviaAvatar: React.FC<TriviaAvatarProps> = ({
  avatarId,
  colorId,
  accessoryId = "none",
  size = 64,
  bounce = false,
  showHostCrown = false,
  reactionEmoji = "",
  borderColor = "#fff",
  borderWidth = 3,
}) => {
  const palette = getPalette(colorId);
  return (
    <div
      className={`tb-avatar-wrap ${bounce ? "tb-bounce" : ""}`}
      style={{ width: size, height: size }}
      aria-label={`Avatar ${getCharacterLabel(avatarId)}`}
    >
      <div
        className="tb-avatar-circle"
        style={{
          background: `linear-gradient(135deg, ${palette.start}, ${palette.end})`,
          border: `${borderWidth}px solid ${borderColor}`,
        }}
      >
        <svg viewBox="0 0 100 100" className="tb-avatar-svg">
          {renderCharacter(avatarId)}
          {renderAccessory(accessoryId)}
        </svg>
      </div>
      {showHostCrown && (
        <span className="tb-avatar-crown" aria-label="Anfitrión">
          👑
        </span>
      )}
      {reactionEmoji && (
        <span className="tb-avatar-reaction" aria-live="polite">
          {reactionEmoji}
        </span>
      )}
    </div>
  );
};
