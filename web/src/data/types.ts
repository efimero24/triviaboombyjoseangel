import type { Timestamp } from "firebase/firestore";

export type RoomStatus = "WAITING" | "PLAYING" | "REVEAL" | "FINISHED";

export type TriviaCategoryId = "MIX" | "MUSICA" | "CULTURA" | "CINE" | "COMICS";

export interface CategoryMeta {
  id: TriviaCategoryId;
  title: string;
  subtitle: string;
  emoji: string;
  image: string;
  startColor: string;
  endColor: string;
}

export const CATEGORIES: CategoryMeta[] = [
  {
    id: "MIX",
    title: "Fiesta Mix",
    subtitle: "Todas las categorías",
    emoji: "🎉",
    image: "/images/img_hero_party.jpg",
    startColor: "#6C2BD9",
    endColor: "#FF4D7D",
  },
  {
    id: "MUSICA",
    title: "Música",
    subtitle: "Cher, Madonna, MJ y más",
    emoji: "🎵",
    image: "/images/img_cat_musica.jpg",
    startColor: "#FF3CAC",
    endColor: "#FF7B3D",
  },
  {
    id: "CULTURA",
    title: "Cultura General",
    subtitle: "Mundo, ciencia e historia",
    emoji: "🌍",
    image: "/images/img_cat_cultura.jpg",
    startColor: "#00B4DB",
    endColor: "#4A4DE7",
  },
  {
    id: "CINE",
    title: "Cine",
    subtitle: "Clásicos, sagas y Óscar",
    emoji: "🎬",
    image: "/images/img_cat_cine.jpg",
    startColor: "#D72638",
    endColor: "#FF9F1C",
  },
  {
    id: "COMICS",
    title: "Cómics y Dibujos",
    subtitle: "Caricaturas legendarias",
    emoji: "⚡",
    image: "/images/img_cat_comics.jpg",
    startColor: "#FFC300",
    endColor: "#8E2DE2",
  },
];

export const PLAYABLE_CATEGORIES = CATEGORIES.filter((c) => c.id !== "MIX");

export function getCategoryMeta(id: string): CategoryMeta {
  return CATEGORIES.find((c) => c.id === id) ?? CATEGORIES[0];
}

export interface TriviaQuestion {
  id: string;
  category: Exclude<TriviaCategoryId, "MIX">;
  prompt: string;
  options: [string, string, string, string];
  correctIndex: number;
  fact: string;
  badgeEmoji: string;
}

export interface UserProfile {
  userId: string;
  nickname: string;
  avatarId: string;
  avatarColorId: string;
  avatarAccessory: string;
  totalScore: number;
  gamesPlayed: number;
  wins: number;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface TriviaRoom {
  roomCode: string;
  roomName: string;
  hostId: string;
  status: RoomStatus;
  category: TriviaCategoryId;
  questionIds: string[];
  currentIndex: number;
  questionDurationSec: number;
  roundStartedAt?: Timestamp | null;
  playerCount: number;
  memberUids: string[];
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface RoomPlayer {
  playerId: string;
  roomCode: string;
  nickname: string;
  avatarId: string;
  avatarColorId: string;
  avatarAccessory: string;
  score: number;
  streak: number;
  correctCount: number;
  lastAnswerIndex: number;
  lastAnsweredRound: number;
  lastPointsEarned: number;
  reactionEmoji: string;
  hostFlag: boolean;
  readyFlag: boolean;
  createdAt?: Timestamp | null;
  updatedAt?: Timestamp | null;
}

export interface PracticeState {
  category: TriviaCategoryId;
  questions: TriviaQuestion[];
  currentIndex: number;
  selectedOption: number | null;
  timeLeftSec: number;
  durationSec: number;
  score: number;
  streak: number;
  correctCount: number;
  finished: boolean;
}
