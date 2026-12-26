import {
  arrayRemove,
  arrayUnion,
  collection,
  deleteDoc,
  doc,
  getDoc,
  increment,
  onSnapshot,
  query,
  runTransaction,
  serverTimestamp,
  setDoc,
  updateDoc,
  where,
  writeBatch,
  type Unsubscribe,
} from "firebase/firestore";
import { db } from "./firebase";
import { pickQuestionIds } from "../data/questions";
import type {
  RoomPlayer,
  TriviaCategoryId,
  TriviaRoom,
  UserProfile,
} from "../data/types";

const ROOM_CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

function requireDb() {
  if (!db) {
    throw new Error(
      "Firebase no está configurado. Agrega tus variables VITE_FIREBASE_* en .env o en Netlify/Vercel."
    );
  }
  return db;
}

export function normalizeRoomCode(input: string): string {
  return input
    .toUpperCase()
    .replace(/[^A-Z0-9]/g, "")
    .slice(0, 8);
}

export function generateRoomCode(length = 6): string {
  let code = "";
  for (let i = 0; i < length; i++) {
    code += ROOM_CODE_CHARS[Math.floor(Math.random() * ROOM_CODE_CHARS.length)];
  }
  return code;
}

export function sanitizeNickname(raw: string, fallback = "Jugador Pop"): string {
  const cleaned = raw.trim().replace(/\s+/g, " ").slice(0, 24);
  return cleaned.length > 0 ? cleaned : fallback;
}

function asNumber(v: unknown, fallback = 0): number {
  return typeof v === "number" && Number.isFinite(v) ? Math.trunc(v) : fallback;
}

function mapUserProfile(data: Record<string, unknown>, id: string): UserProfile {
  return {
    userId: typeof data.userId === "string" ? data.userId : id,
    nickname: typeof data.nickname === "string" ? data.nickname : "Jugador Pop",
    avatarId: typeof data.avatarId === "string" ? data.avatarId : "fox",
    avatarColorId: typeof data.avatarColorId === "string" ? data.avatarColorId : "coral",
    avatarAccessory: typeof data.avatarAccessory === "string" ? data.avatarAccessory : "none",
    totalScore: asNumber(data.totalScore, 0),
    gamesPlayed: asNumber(data.gamesPlayed, 0),
    wins: asNumber(data.wins, 0),
    createdAt: (data.createdAt as UserProfile["createdAt"]) ?? null,
    updatedAt: (data.updatedAt as UserProfile["updatedAt"]) ?? null,
  };
}

function mapRoom(data: Record<string, unknown>, id: string): TriviaRoom {
  const questionIds = Array.isArray(data.questionIds)
    ? data.questionIds.filter((x): x is string => typeof x === "string")
    : [];
  const memberUids = Array.isArray(data.memberUids)
    ? data.memberUids.filter((x): x is string => typeof x === "string")
    : [];

  return {
    roomCode: typeof data.roomCode === "string" ? data.roomCode : id,
    roomName: typeof data.roomName === "string" ? data.roomName : "Sala TriviaBoom",
    hostId: typeof data.hostId === "string" ? data.hostId : "",
    status:
      data.status === "WAITING" ||
      data.status === "PLAYING" ||
      data.status === "REVEAL" ||
      data.status === "FINISHED"
        ? data.status
        : "WAITING",
    category:
      data.category === "MIX" ||
      data.category === "MUSICA" ||
      data.category === "CULTURA" ||
      data.category === "CINE" ||
      data.category === "COMICS"
        ? data.category
        : "MIX",
    questionIds,
    currentIndex: asNumber(data.currentIndex, 0),
    questionDurationSec: asNumber(data.questionDurationSec, 15),
    roundStartedAt: (data.roundStartedAt as TriviaRoom["roundStartedAt"]) ?? null,
    playerCount: asNumber(data.playerCount, memberUids.length || 1),
    memberUids,
    createdAt: (data.createdAt as TriviaRoom["createdAt"]) ?? null,
    updatedAt: (data.updatedAt as TriviaRoom["updatedAt"]) ?? null,
  };
}

function mapPlayer(data: Record<string, unknown>, id: string): RoomPlayer {
  return {
    playerId: typeof data.playerId === "string" ? data.playerId : id,
    roomCode: typeof data.roomCode === "string" ? data.roomCode : "",
    nickname: typeof data.nickname === "string" ? data.nickname : "Jugador",
    avatarId: typeof data.avatarId === "string" ? data.avatarId : "fox",
    avatarColorId: typeof data.avatarColorId === "string" ? data.avatarColorId : "coral",
    avatarAccessory: typeof data.avatarAccessory === "string" ? data.avatarAccessory : "none",
    score: asNumber(data.score, 0),
    streak: asNumber(data.streak, 0),
    correctCount: asNumber(data.correctCount, 0),
    lastAnswerIndex: asNumber(data.lastAnswerIndex, -1),
    lastAnsweredRound: asNumber(data.lastAnsweredRound, -1),
    lastPointsEarned: asNumber(data.lastPointsEarned, 0),
    reactionEmoji: typeof data.reactionEmoji === "string" ? data.reactionEmoji : "",
    hostFlag: Boolean(data.hostFlag),
    readyFlag: Boolean(data.readyFlag),
    createdAt: (data.createdAt as RoomPlayer["createdAt"]) ?? null,
    updatedAt: (data.updatedAt as RoomPlayer["updatedAt"]) ?? null,
  };
}

export async function ensureUserProfile(
  uid: string,
  displayName: string | null
): Promise<UserProfile> {
  const firestore = requireDb();
  const ref = doc(firestore, "users", uid);
  const snap = await getDoc(ref);
  if (snap.exists()) {
    return mapUserProfile(snap.data(), snap.id);
  }

  const nickname = sanitizeNickname(displayName || "", "Estrella Pop");
  const payload = {
    userId: uid,
    nickname,
    avatarId: "fox",
    avatarColorId: "coral",
    avatarAccessory: "crown",
    totalScore: 0,
    gamesPlayed: 0,
    wins: 0,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  };
  await setDoc(ref, payload);
  return {
    userId: uid,
    nickname,
    avatarId: "fox",
    avatarColorId: "coral",
    avatarAccessory: "crown",
    totalScore: 0,
    gamesPlayed: 0,
    wins: 0,
    createdAt: null,
    updatedAt: null,
  };
}

export function subscribeUserProfile(
  uid: string,
  onData: (profile: UserProfile) => void,
  onError?: (err: Error) => void
): Unsubscribe {
  const firestore = requireDb();
  return onSnapshot(
    doc(firestore, "users", uid),
    (snap) => {
      if (snap.exists()) {
        onData(mapUserProfile(snap.data(), snap.id));
      }
    },
    (err) => onError?.(err)
  );
}

export async function saveUserProfile(
  uid: string,
  nickname: string,
  avatarId: string,
  avatarColorId: string,
  avatarAccessory: string
): Promise<void> {
  const firestore = requireDb();
  const ref = doc(firestore, "users", uid);
  await updateDoc(ref, {
    nickname: sanitizeNickname(nickname),
    avatarId: avatarId.slice(0, 24),
    avatarColorId: avatarColorId.slice(0, 24),
    avatarAccessory: avatarAccessory.slice(0, 24),
    updatedAt: serverTimestamp(),
  });
}

export async function recordGameResult(
  uid: string,
  pointsEarned: number,
  won: boolean
): Promise<void> {
  const firestore = requireDb();
  const ref = doc(firestore, "users", uid);
  await updateDoc(ref, {
    totalScore: increment(Math.max(0, Math.min(20000, Math.trunc(pointsEarned)))),
    gamesPlayed: increment(1),
    wins: increment(won ? 1 : 0),
    updatedAt: serverTimestamp(),
  });
}

export function subscribeMyRooms(
  uid: string,
  onData: (rooms: TriviaRoom[]) => void,
  onError?: (err: Error) => void
): Unsubscribe {
  const firestore = requireDb();
  const q = query(
    collection(firestore, "rooms"),
    where("memberUids", "array-contains", uid)
  );
  return onSnapshot(
    q,
    (snap) => {
      const list = snap.docs
        .map((d) => mapRoom(d.data(), d.id))
        .sort((a, b) => {
          const ta = a.updatedAt?.toMillis?.() ?? 0;
          const tb = b.updatedAt?.toMillis?.() ?? 0;
          return tb - ta;
        });
      onData(list);
    },
    (err) => onError?.(err)
  );
}

export function subscribeRoom(
  roomCode: string,
  onData: (room: TriviaRoom | null) => void,
  onError?: (err: Error) => void
): Unsubscribe {
  const firestore = requireDb();
  return onSnapshot(
    doc(firestore, "rooms", roomCode),
    (snap) => {
      onData(snap.exists() ? mapRoom(snap.data(), snap.id) : null);
    },
    (err) => onError?.(err)
  );
}

/**
 * Because firestore.rules disables list on /rooms/{code}/players to avoid get() in list queries,
 * we subscribe directly to each member UID's document using allow get.
 */
export function subscribeRoomPlayers(
  roomCode: string,
  memberUids: string[],
  onData: (players: RoomPlayer[]) => void,
  onError?: (err: Error) => void
): Unsubscribe {
  const firestore = requireDb();
  const map = new Map<string, RoomPlayer>();
  const emit = () => {
    const sorted = Array.from(map.values()).sort((a, b) => {
      if (b.score !== a.score) return b.score - a.score;
      if (a.hostFlag !== b.hostFlag) return a.hostFlag ? -1 : 1;
      return a.nickname.localeCompare(b.nickname, "es");
    });
    onData(sorted);
  };

  if (memberUids.length === 0) {
    onData([]);
    return () => {};
  }

  const unsubs = memberUids.map((uid) =>
    onSnapshot(
      doc(firestore, "rooms", roomCode, "players", uid),
      (snap) => {
        if (snap.exists()) {
          map.set(uid, mapPlayer(snap.data(), snap.id));
        } else {
          map.delete(uid);
        }
        emit();
      },
      (err) => onError?.(err)
    )
  );

  return () => {
    unsubs.forEach((fn) => fn());
  };
}

export async function createRoom(
  uid: string,
  profile: UserProfile,
  roomName: string,
  category: TriviaCategoryId,
  questionCount: number,
  durationSec: number
): Promise<string> {
  const firestore = requireDb();
  const safeName = (roomName.trim() || `Sala de ${profile.nickname}`).slice(0, 40);
  const safeDuration = Math.max(10, Math.min(30, Math.trunc(durationSec)));
  const questionIds = pickQuestionIds(category, Math.max(1, Math.min(20, questionCount)));

  let roomCode = generateRoomCode(6);
  for (let i = 0; i < 4; i++) {
    const check = await getDoc(doc(firestore, "rooms", roomCode));
    if (!check.exists()) break;
    roomCode = generateRoomCode(6);
  }

  const roomRef = doc(firestore, "rooms", roomCode);
  const playerRef = doc(firestore, "rooms", roomCode, "players", uid);

  const batch = writeBatch(firestore);
  batch.set(roomRef, {
    roomCode,
    roomName: safeName,
    hostId: uid,
    status: "WAITING",
    category,
    questionIds,
    currentIndex: 0,
    questionDurationSec: safeDuration,
    playerCount: 1,
    memberUids: [uid],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
  batch.set(playerRef, {
    playerId: uid,
    roomCode,
    nickname: sanitizeNickname(profile.nickname),
    avatarId: profile.avatarId,
    avatarColorId: profile.avatarColorId,
    avatarAccessory: profile.avatarAccessory,
    score: 0,
    streak: 0,
    correctCount: 0,
    lastAnswerIndex: -1,
    lastAnsweredRound: -1,
    lastPointsEarned: 0,
    reactionEmoji: "",
    hostFlag: true,
    readyFlag: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
  await batch.commit();
  return roomCode;
}

export async function joinRoom(
  uid: string,
  profile: UserProfile,
  rawCode: string
): Promise<string> {
  const firestore = requireDb();
  const roomCode = normalizeRoomCode(rawCode);
  if (roomCode.length < 4 || roomCode.length > 8) {
    throw new Error("El código de sala debe tener entre 4 y 8 letras o números.");
  }

  const roomRef = doc(firestore, "rooms", roomCode);
  const snap = await getDoc(roomRef);
  if (!snap.exists()) {
    throw new Error(`No encontramos la sala ${roomCode}. Revisa el código e inténtalo de nuevo.`);
  }
  const room = mapRoom(snap.data(), snap.id);

  const playerRef = doc(firestore, "rooms", roomCode, "players", uid);

  // Already a member: ensure player profile is fresh and return
  if (room.memberUids.includes(uid)) {
    const pSnap = await getDoc(playerRef);
    if (pSnap.exists()) {
      await updateDoc(playerRef, {
        nickname: sanitizeNickname(profile.nickname),
        avatarId: profile.avatarId,
        avatarColorId: profile.avatarColorId,
        avatarAccessory: profile.avatarAccessory,
        updatedAt: serverTimestamp(),
      });
    }
    return roomCode;
  }

  if (room.status !== "WAITING") {
    throw new Error("Esta partida ya comenzó. Pide al anfitrión un nuevo código.");
  }
  if (room.memberUids.length >= 20) {
    throw new Error("La sala está llena (máximo 20 jugadores).");
  }

  const batch = writeBatch(firestore);
  batch.update(roomRef, {
    memberUids: arrayUnion(uid),
    playerCount: room.memberUids.length + 1,
    updatedAt: serverTimestamp(),
  });
  batch.set(playerRef, {
    playerId: uid,
    roomCode,
    nickname: sanitizeNickname(profile.nickname),
    avatarId: profile.avatarId,
    avatarColorId: profile.avatarColorId,
    avatarAccessory: profile.avatarAccessory,
    score: 0,
    streak: 0,
    correctCount: 0,
    lastAnswerIndex: -1,
    lastAnsweredRound: -1,
    lastPointsEarned: 0,
    reactionEmoji: "",
    hostFlag: false,
    readyFlag: false,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
  await batch.commit();
  return roomCode;
}

export async function leaveRoom(room: TriviaRoom, uid: string): Promise<void> {
  const firestore = requireDb();
  const roomRef = doc(firestore, "rooms", room.roomCode);
  const playerRef = doc(firestore, "rooms", room.roomCode, "players", uid);

  if (room.hostId === uid) {
    await deleteDoc(playerRef).catch(() => {});
    await deleteDoc(roomRef).catch(() => {});
    return;
  }

  if (room.status === "FINISHED") {
    await deleteDoc(playerRef).catch(() => {});
    return;
  }

  const nextCount = Math.max(1, room.memberUids.length - 1);
  const batch = writeBatch(firestore);
  batch.update(roomRef, {
    memberUids: arrayRemove(uid),
    playerCount: nextCount,
    updatedAt: serverTimestamp(),
  });
  batch.delete(playerRef);
  await batch.commit();
}

export async function updateRoomCategory(
  roomCode: string,
  category: TriviaCategoryId,
  questionCount: number
): Promise<void> {
  const firestore = requireDb();
  const questionIds = pickQuestionIds(category, Math.max(1, Math.min(20, questionCount)));
  await updateDoc(doc(firestore, "rooms", roomCode), {
    category,
    questionIds,
    updatedAt: serverTimestamp(),
  });
}

export async function startRoomGame(roomCode: string): Promise<void> {
  const firestore = requireDb();
  await updateDoc(doc(firestore, "rooms", roomCode), {
    status: "PLAYING",
    currentIndex: 0,
    roundStartedAt: serverTimestamp(),
    updatedAt: serverTimestamp(),
  });
}

export async function revealRoomQuestion(roomCode: string): Promise<void> {
  const firestore = requireDb();
  await updateDoc(doc(firestore, "rooms", roomCode), {
    status: "REVEAL",
    updatedAt: serverTimestamp(),
  });
}

export async function advanceRoomQuestion(room: TriviaRoom): Promise<void> {
  const firestore = requireDb();
  const nextIndex = room.currentIndex + 1;
  if (nextIndex >= room.questionIds.length) {
    await updateDoc(doc(firestore, "rooms", room.roomCode), {
      status: "FINISHED",
      updatedAt: serverTimestamp(),
    });
  } else {
    await updateDoc(doc(firestore, "rooms", room.roomCode), {
      status: "PLAYING",
      currentIndex: nextIndex,
      roundStartedAt: serverTimestamp(),
      updatedAt: serverTimestamp(),
    });
  }
}

export async function setPlayerReady(
  roomCode: string,
  uid: string,
  ready: boolean
): Promise<void> {
  const firestore = requireDb();
  await updateDoc(doc(firestore, "rooms", roomCode, "players", uid), {
    readyFlag: ready,
    updatedAt: serverTimestamp(),
  });
}

export async function sendPlayerReaction(
  roomCode: string,
  uid: string,
  emoji: string
): Promise<void> {
  const firestore = requireDb();
  await updateDoc(doc(firestore, "rooms", roomCode, "players", uid), {
    reactionEmoji: emoji.slice(0, 16),
    updatedAt: serverTimestamp(),
  });
}

export async function submitAnswer(
  roomCode: string,
  uid: string,
  roundIndex: number,
  optionIndex: number,
  isCorrect: boolean,
  remainingSec: number,
  durationSec: number
): Promise<{ points: number; streak: number }> {
  const firestore = requireDb();
  const safeDuration = Math.max(10, durationSec);
  const ratio = Math.max(0, Math.min(1, remainingSec / safeDuration));
  const playerRef = doc(firestore, "rooms", roomCode, "players", uid);

  return runTransaction(firestore, async (tx) => {
    const snap = await tx.get(playerRef);
    if (!snap.exists()) {
      throw new Error("Jugador no encontrado en la sala.");
    }
    const current = mapPlayer(snap.data(), snap.id);
    if (current.lastAnsweredRound === roundIndex) {
      return { points: current.lastPointsEarned, streak: current.streak };
    }

    const nextStreak = isCorrect ? Math.min(30, current.streak + 1) : 0;
    const speedBonus = isCorrect ? Math.round(ratio * 450) : 0;
    const streakBonus = isCorrect ? Math.min(300, (nextStreak - 1) * 60) : 0;
    const pointsEarned = isCorrect ? 500 + speedBonus + streakBonus : 0;
    const nextScore = Math.min(100000, current.score + pointsEarned);
    const nextCorrect = isCorrect ? Math.min(30, current.correctCount + 1) : current.correctCount;

    tx.update(playerRef, {
      score: nextScore,
      streak: nextStreak,
      correctCount: nextCorrect,
      lastAnswerIndex: Math.max(-1, Math.min(3, optionIndex)),
      lastAnsweredRound: Math.max(-1, Math.min(20, roundIndex)),
      lastPointsEarned: Math.max(0, Math.min(2000, pointsEarned)),
      updatedAt: serverTimestamp(),
    });

    return { points: pointsEarned, streak: nextStreak };
  });
}
