import React, { useCallback, useEffect, useMemo, useRef, useState } from "react";
import {
  onAuthStateChanged,
  signInWithPopup,
  signOut as firebaseSignOut,
  type User,
} from "firebase/auth";
import { auth, googleProvider, isFirebaseConfigured } from "./lib/firebase";
import {
  advanceRoomQuestion,
  createRoom,
  ensureUserProfile,
  joinRoom,
  leaveRoom,
  normalizeRoomCode,
  recordGameResult,
  revealRoomQuestion,
  sanitizeNickname,
  saveUserProfile,
  sendPlayerReaction,
  setPlayerReady,
  startRoomGame,
  submitAnswer,
  subscribeMyRooms,
  subscribeRoom,
  subscribeRoomPlayers,
  subscribeUserProfile,
  updateRoomCategory,
} from "./lib/repository";
import { getQuestionById, pickQuestionIds } from "./data/questions";
import type {
  PracticeState,
  RoomPlayer,
  TriviaCategoryId,
  TriviaQuestion,
  TriviaRoom,
  UserProfile,
} from "./data/types";
import { AuthScreen } from "./screens/AuthScreen";
import { HomeScreen } from "./screens/HomeScreen";
import { LobbyScreen } from "./screens/LobbyScreen";
import {
  MultiplayerGameScreen,
  PracticeGameScreen,
} from "./screens/GameScreen";
import { PodiumScreen } from "./screens/PodiumScreen";

const GUEST_STORAGE_KEY = "triviaboom_guest_profile";

function loadGuestProfile(): UserProfile {
  try {
    const raw = localStorage.getItem(GUEST_STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as Partial<UserProfile>;
      return {
        userId: "guest",
        nickname: sanitizeNickname(parsed.nickname || "Invitado Pop"),
        avatarId: parsed.avatarId || "fox",
        avatarColorId: parsed.avatarColorId || "coral",
        avatarAccessory: parsed.avatarAccessory || "crown",
        totalScore: typeof parsed.totalScore === "number" ? parsed.totalScore : 0,
        gamesPlayed: typeof parsed.gamesPlayed === "number" ? parsed.gamesPlayed : 0,
        wins: typeof parsed.wins === "number" ? parsed.wins : 0,
      };
    }
  } catch {
    // Ignore storage issues
  }
  return {
    userId: "guest",
    nickname: "Invitado Pop",
    avatarId: "fox",
    avatarColorId: "coral",
    avatarAccessory: "crown",
    totalScore: 0,
    gamesPlayed: 0,
    wins: 0,
  };
}

function saveGuestProfile(profile: UserProfile) {
  try {
    localStorage.setItem(GUEST_STORAGE_KEY, JSON.stringify(profile));
  } catch {
    // Ignore storage issues
  }
}

export const App: React.FC = () => {
  const [authReady, setAuthReady] = useState(!isFirebaseConfigured);
  const [user, setUser] = useState<User | null>(null);
  const [guestMode, setGuestMode] = useState(false);
  const [profile, setProfile] = useState<UserProfile>(() => loadGuestProfile());

  const [myRooms, setMyRooms] = useState<TriviaRoom[]>([]);
  const [activeRoomCode, setActiveRoomCode] = useState<string | null>(null);
  const [activeRoom, setActiveRoom] = useState<TriviaRoom | null>(null);
  const [roomPlayers, setRoomPlayers] = useState<RoomPlayer[]>([]);
  const [timeLeftSec, setTimeLeftSec] = useState(15);

  const [practice, setPractice] = useState<PracticeState | null>(null);
  const [busy, setBusy] = useState(false);
  const [savingAvatar, setSavingAvatar] = useState(false);
  const [submitting, setSubmitting] = useState(false);
  const [authError, setAuthError] = useState<string | null>(null);
  const [toast, setToast] = useState<string | null>(null);

  const toastTimer = useRef<number | null>(null);
  const revealedRoundRef = useRef<string>("");
  const recordedGameRef = useRef<string>("");
  const pendingRoomRef = useRef<string | null>(null);

  const showToast = useCallback((msg: string) => {
    setToast(msg);
    if (toastTimer.current) window.clearTimeout(toastTimer.current);
    toastTimer.current = window.setTimeout(() => setToast(null), 3200);
  }, []);

  // Capture ?room=CODE invitation link if present
  useEffect(() => {
    try {
      const params = new URLSearchParams(window.location.search);
      const code = params.get("room");
      if (code) {
        pendingRoomRef.current = normalizeRoomCode(code);
      }
    } catch {
      // Ignore URL errors
    }
  }, []);

  // Listen to Firebase Auth state
  useEffect(() => {
    if (!auth) {
      setAuthReady(true);
      return;
    }
    const unsub = onAuthStateChanged(auth, async (nextUser) => {
      setUser(nextUser);
      setAuthReady(true);
      if (!nextUser) {
        setMyRooms([]);
        setActiveRoomCode(null);
        setActiveRoom(null);
        setRoomPlayers([]);
        return;
      }
      setGuestMode(false);
      setAuthError(null);
      try {
        const p = await ensureUserProfile(nextUser.uid, nextUser.displayName);
        setProfile(p);

        if (pendingRoomRef.current) {
          const inviteCode = pendingRoomRef.current;
          pendingRoomRef.current = null;
          try {
            const joined = await joinRoom(nextUser.uid, p, inviteCode);
            setActiveRoomCode(joined);
            showToast(`¡Entraste a la sala ${joined}!`);
          } catch (err) {
            showToast(err instanceof Error ? err.message : "No se pudo entrar a la sala");
          }
        }
      } catch (err) {
        setAuthError(
          err instanceof Error ? err.message : "Error cargando tu perfil."
        );
      }
    });
    return () => unsub();
  }, [showToast]);

  // Subscribe to profile & myRooms when signed in
  useEffect(() => {
    if (!user) return;
    const unsubProfile = subscribeUserProfile(
      user.uid,
      (p) => setProfile(p),
      () => {}
    );
    const unsubRooms = subscribeMyRooms(
      user.uid,
      (rooms) => setMyRooms(rooms),
      () => {}
    );
    return () => {
      unsubProfile();
      unsubRooms();
    };
  }, [user]);

  // Subscribe to active room document
  useEffect(() => {
    if (!user || !activeRoomCode) {
      setActiveRoom(null);
      return;
    }
    return subscribeRoom(
      activeRoomCode,
      (room) => {
        if (!room) {
          setActiveRoom(null);
          setActiveRoomCode(null);
          setRoomPlayers([]);
          showToast("La sala fue cerrada por el anfitrión.");
          return;
        }
        setActiveRoom(room);
      },
      () => {}
    );
  }, [user, activeRoomCode, showToast]);

  // Subscribe to each member player doc (allow list is false in firestore.rules)
  const memberKey = useMemo(
    () => activeRoom?.memberUids.slice().sort().join(",") || "",
    [activeRoom?.memberUids]
  );

  useEffect(() => {
    if (!user || !activeRoomCode || !activeRoom) {
      setRoomPlayers([]);
      return;
    }
    return subscribeRoomPlayers(
      activeRoomCode,
      activeRoom.memberUids,
      (players) => setRoomPlayers(players),
      () => {}
    );
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user, activeRoomCode, memberKey]);

  // Synced countdown timer for multiplayer PLAYING phase
  useEffect(() => {
    if (!activeRoom || activeRoom.status !== "PLAYING") return;

    const computeLeft = () => {
      const startedMs = activeRoom.roundStartedAt?.toMillis?.();
      if (!startedMs) return activeRoom.questionDurationSec;
      const elapsedSec = Math.floor((Date.now() - startedMs) / 1000);
      return Math.max(0, activeRoom.questionDurationSec - elapsedSec);
    };

    setTimeLeftSec(computeLeft());
    const id = window.setInterval(() => {
      setTimeLeftSec(computeLeft());
    }, 400);
    return () => window.clearInterval(id);
  }, [
    activeRoom?.roomCode,
    activeRoom?.status,
    activeRoom?.currentIndex,
    activeRoom?.roundStartedAt,
    activeRoom?.questionDurationSec,
  ]);

  // Host auto-reveal when timer ends or everyone answered
  useEffect(() => {
    if (!user || !activeRoom || activeRoom.status !== "PLAYING") return;
    if (activeRoom.hostId !== user.uid) return;

    const key = `${activeRoom.roomCode}_${activeRoom.currentIndex}`;
    const everyoneAnswered =
      roomPlayers.length > 0 &&
      roomPlayers.every((p) => p.lastAnsweredRound === activeRoom.currentIndex);

    if ((timeLeftSec <= 0 || everyoneAnswered) && revealedRoundRef.current !== key) {
      revealedRoundRef.current = key;
      revealRoomQuestion(activeRoom.roomCode).catch(() => {
        revealedRoundRef.current = "";
      });
    }
  }, [user, activeRoom, roomPlayers, timeLeftSec]);

  // Record finished game stats once per room
  useEffect(() => {
    if (!user || !activeRoom || activeRoom.status !== "FINISHED") return;
    if (roomPlayers.length === 0) return;
    if (recordedGameRef.current === activeRoom.roomCode) return;

    recordedGameRef.current = activeRoom.roomCode;
    const sorted = [...roomPlayers].sort((a, b) => b.score - a.score);
    const me = sorted.find((p) => p.playerId === user.uid);
    if (me) {
      const won = sorted[0]?.playerId === user.uid && me.score > 0;
      recordGameResult(user.uid, me.score, won).catch(() => {});
    }
  }, [user, activeRoom, roomPlayers]);

  // Practice mode countdown timer
  useEffect(() => {
    if (!practice || practice.finished || practice.selectedOption !== null) {
      return;
    }
    const id = window.setInterval(() => {
      setPractice((prev) => {
        if (!prev || prev.finished || prev.selectedOption !== null) return prev;
        if (prev.timeLeftSec <= 1) {
          return { ...prev, timeLeftSec: 0, selectedOption: -1, streak: 0 };
        }
        return { ...prev, timeLeftSec: prev.timeLeftSec - 1 };
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [practice?.finished, practice?.selectedOption, practice?.currentIndex]);

  // --- Handlers ---
  const handleGoogleSignIn = async () => {
    if (!auth || !googleProvider) {
      showToast("Configura Firebase en .env para iniciar sesión.");
      return;
    }
    setBusy(true);
    setAuthError(null);
    try {
      await signInWithPopup(auth, googleProvider);
    } catch (err) {
      setAuthError(
        err instanceof Error
          ? `No se pudo iniciar sesión: ${err.message}`
          : "No se pudo iniciar sesión con Google."
      );
    } finally {
      setBusy(false);
    }
  };

  const handleSignOut = async () => {
    if (guestMode) {
      setGuestMode(false);
      setPractice(null);
      return;
    }
    if (auth) {
      await firebaseSignOut(auth);
    }
    setProfile(loadGuestProfile());
    setActiveRoomCode(null);
    setActiveRoom(null);
    setRoomPlayers([]);
    setPractice(null);
  };

  const handleSaveAvatar = async (
    nickname: string,
    avatarId: string,
    colorId: string,
    accessoryId: string
  ) => {
    if (guestMode || !user) {
      const updated: UserProfile = {
        ...profile,
        nickname: sanitizeNickname(nickname),
        avatarId,
        avatarColorId: colorId,
        avatarAccessory: accessoryId,
      };
      setProfile(updated);
      saveGuestProfile(updated);
      showToast("Avatar guardado localmente ✨");
      return;
    }
    setSavingAvatar(true);
    try {
      await saveUserProfile(user.uid, nickname, avatarId, colorId, accessoryId);
      showToast("¡Avatar actualizado! ✨");
    } catch (err) {
      showToast(err instanceof Error ? err.message : "Error guardando avatar");
    } finally {
      setSavingAvatar(false);
    }
  };

  const handleStartPractice = (cat: TriviaCategoryId) => {
    const ids = pickQuestionIds(cat, 8);
    const questions = ids
      .map((id) => getQuestionById(id))
      .filter((q): q is TriviaQuestion => Boolean(q));
    if (questions.length === 0) {
      showToast("No hay preguntas disponibles para esta categoría.");
      return;
    }
    setPractice({
      category: cat,
      questions,
      currentIndex: 0,
      selectedOption: null,
      timeLeftSec: 15,
      durationSec: 15,
      score: 0,
      streak: 0,
      correctCount: 0,
      finished: false,
    });
  };

  const handlePracticeSelect = (optionIndex: number) => {
    setPractice((prev) => {
      if (!prev || prev.selectedOption !== null || prev.finished) return prev;
      const q = prev.questions[prev.currentIndex];
      const isCorrect = optionIndex === q.correctIndex;
      const nextStreak = isCorrect ? prev.streak + 1 : 0;
      const ratio = Math.max(0, Math.min(1, prev.timeLeftSec / prev.durationSec));
      const pts = isCorrect
        ? 500 + Math.round(ratio * 450) + Math.min(300, (nextStreak - 1) * 60)
        : 0;
      return {
        ...prev,
        selectedOption: optionIndex,
        score: prev.score + pts,
        streak: nextStreak,
        correctCount: isCorrect ? prev.correctCount + 1 : prev.correctCount,
      };
    });
  };

  const handlePracticeNext = () => {
    setPractice((prev) => {
      if (!prev) return null;
      const nextIdx = prev.currentIndex + 1;
      if (nextIdx >= prev.questions.length) {
        if (guestMode) {
          const updated: UserProfile = {
            ...profile,
            totalScore: profile.totalScore + prev.score,
            gamesPlayed: profile.gamesPlayed + 1,
            wins: prev.correctCount >= Math.ceil(prev.questions.length * 0.6)
              ? profile.wins + 1
              : profile.wins,
          };
          setProfile(updated);
          saveGuestProfile(updated);
        }
        return { ...prev, finished: true };
      }
      return {
        ...prev,
        currentIndex: nextIdx,
        selectedOption: null,
        timeLeftSec: prev.durationSec,
      };
    });
  };

  const handleCreateRoom = async (
    roomName: string,
    cat: TriviaCategoryId,
    questionCount: number,
    durationSec: number
  ) => {
    if (!user) return;
    setBusy(true);
    try {
      const code = await createRoom(
        user.uid,
        profile,
        roomName,
        cat,
        questionCount,
        durationSec
      );
      setActiveRoomCode(code);
      showToast(`¡Sala ${code} creada!`);
    } catch (err) {
      showToast(err instanceof Error ? err.message : "No se pudo crear la sala");
    } finally {
      setBusy(false);
    }
  };

  const handleJoinRoom = async (code: string) => {
    if (!user) return;
    setBusy(true);
    try {
      const joined = await joinRoom(user.uid, profile, code);
      setActiveRoomCode(joined);
      showToast(`¡Entraste a la sala ${joined}!`);
    } catch (err) {
      showToast(err instanceof Error ? err.message : "No se pudo unir a la sala");
    } finally {
      setBusy(false);
    }
  };

  const handleLeaveRoom = async () => {
    if (!user || !activeRoom) {
      setActiveRoomCode(null);
      return;
    }
    setBusy(true);
    try {
      await leaveRoom(activeRoom, user.uid);
      setActiveRoomCode(null);
      setActiveRoom(null);
      setRoomPlayers([]);
    } catch (err) {
      showToast(err instanceof Error ? err.message : "Error al salir de la sala");
    } finally {
      setBusy(false);
    }
  };

  const copyText = async (text: string, okMsg: string) => {
    try {
      await navigator.clipboard.writeText(text);
      showToast(okMsg);
    } catch {
      showToast(text);
    }
  };

  const shareText = async (title: string, text: string, url?: string) => {
    if (navigator.share) {
      try {
        await navigator.share({ title, text, url });
        return;
      } catch {
        // User cancelled or unsupported — fall back to clipboard
      }
    }
    await copyText(url ? `${text} ${url}` : text, "¡Invitación copiada!");
  };

  const handleSelectOption = async (optionIndex: number) => {
    if (!user || !activeRoom || submitting) return;
    const q = getQuestionById(activeRoom.questionIds[activeRoom.currentIndex]);
    if (!q) return;

    setSubmitting(true);
    try {
      const isCorrect = optionIndex === q.correctIndex;
      await submitAnswer(
        activeRoom.roomCode,
        user.uid,
        activeRoom.currentIndex,
        optionIndex,
        isCorrect,
        timeLeftSec,
        activeRoom.questionDurationSec
      );
    } catch (err) {
      showToast(err instanceof Error ? err.message : "Error enviando respuesta");
    } finally {
      setSubmitting(false);
    }
  };

  // --- Screen Routing ---
  if (!authReady) {
    return (
      <div className="tb-loading-screen">
        <div className="tb-spinner" />
        <p>Cargando TriviaBoom...</p>
      </div>
    );
  }

  let screen: React.ReactNode;

  if (practice) {
    screen = (
      <PracticeGameScreen
        state={practice}
        onSelectOption={handlePracticeSelect}
        onNext={handlePracticeNext}
        onPlayAgain={() => handleStartPractice(practice.category)}
        onExit={() => setPractice(null)}
      />
    );
  } else if (!user && !guestMode) {
    screen = (
      <AuthScreen
        loading={busy}
        onGoogleSignIn={handleGoogleSignIn}
        onGuestPractice={() => {
          setGuestMode(true);
          setProfile(loadGuestProfile());
        }}
        errorMessage={authError}
      />
    );
  } else if (user && activeRoom) {
    if (activeRoom.status === "WAITING") {
      const inviteUrl = `${window.location.origin}/?room=${activeRoom.roomCode}`;
      screen = (
        <LobbyScreen
          room={activeRoom}
          players={roomPlayers}
          currentUid={user.uid}
          busy={busy}
          onBack={() => setActiveRoomCode(null)}
          onLeave={handleLeaveRoom}
          onCopyCode={() =>
            copyText(activeRoom.roomCode, `Código ${activeRoom.roomCode} copiado`)
          }
          onShareCode={() =>
            shareText(
              "TriviaBoom",
              `¡Únete a mi sala "${activeRoom.roomName}" en TriviaBoom! Código: ${activeRoom.roomCode}`,
              inviteUrl
            )
          }
          onToggleReady={(ready) =>
            setPlayerReady(activeRoom.roomCode, user.uid, ready).catch(() => {})
          }
          onChangeCategory={(cat) =>
            updateRoomCategory(
              activeRoom.roomCode,
              cat,
              activeRoom.questionIds.length
            ).catch(() => showToast("No se pudo cambiar la categoría"))
          }
          onSendReaction={(emoji) =>
            sendPlayerReaction(activeRoom.roomCode, user.uid, emoji).catch(() => {})
          }
          onStartGame={() =>
            startRoomGame(activeRoom.roomCode).catch(() =>
              showToast("No se pudo iniciar la partida")
            )
          }
        />
      );
    } else if (activeRoom.status === "FINISHED") {
      const sorted = [...roomPlayers].sort((a, b) => b.score - a.score);
      const summary = sorted
        .slice(0, 3)
        .map((p, i) => `${i + 1}. ${p.nickname} (${p.score} pts)`)
        .join(" | ");
      screen = (
        <PodiumScreen
          room={activeRoom}
          players={roomPlayers}
          currentUid={user.uid}
          onShare={() =>
            shareText(
              "Podio TriviaBoom",
              `🏆 Resultados de "${activeRoom.roomName}" en TriviaBoom: ${summary}`
            )
          }
          onHome={() => {
            setActiveRoomCode(null);
            setActiveRoom(null);
            setRoomPlayers([]);
          }}
        />
      );
    } else {
      const qId = activeRoom.questionIds[activeRoom.currentIndex];
      const question = qId ? getQuestionById(qId) : undefined;
      if (question) {
        screen = (
          <MultiplayerGameScreen
            room={activeRoom}
            question={question}
            players={roomPlayers}
            currentUid={user.uid}
            timeLeftSec={timeLeftSec}
            submitting={submitting}
            onSelectOption={handleSelectOption}
            onReveal={() =>
              revealRoomQuestion(activeRoom.roomCode).catch(() => {})
            }
            onNext={() =>
              advanceRoomQuestion(activeRoom).catch(() =>
                showToast("No se pudo avanzar la pregunta")
              )
            }
            onLeave={handleLeaveRoom}
          />
        );
      } else {
        screen = (
          <div className="tb-loading-screen">
            <p>Sincronizando pregunta...</p>
          </div>
        );
      }
    }
  } else {
    screen = (
      <HomeScreen
        profile={profile}
        guestMode={guestMode}
        myRooms={myRooms}
        busy={busy}
        savingAvatar={savingAvatar}
        onStartPractice={handleStartPractice}
        onCreateRoom={handleCreateRoom}
        onJoinRoom={handleJoinRoom}
        onOpenRoom={(code) => setActiveRoomCode(code)}
        onSaveAvatar={handleSaveAvatar}
        onSignOut={handleSignOut}
        onRequireAuth={() => {
          setGuestMode(false);
          if (isFirebaseConfigured) {
            handleGoogleSignIn();
          }
        }}
        onToast={showToast}
      />
    );
  }

  return (
    <>
      {screen}
      {toast && (
        <div className="tb-toast" role="status" aria-live="polite">
          {toast}
        </div>
      )}
    </>
  );
};

export default App;
