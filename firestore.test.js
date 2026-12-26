const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const HOST_UID = "host_alice_123";
const GUEST_UID = "guest_bob_456";
const OUTSIDER_UID = "outsider_eve_789";
const ROOM_CODE = "BOOM42";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeUserProfile(uid, overrides = {}) {
  const ts = pastDate();
  return {
    userId: uid,
    nickname: "JugadorPop",
    avatarId: "fox",
    avatarColorId: "coral",
    avatarAccessory: "crown",
    totalScore: 0,
    gamesPlayed: 0,
    wins: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeRoom(hostUid, overrides = {}) {
  const ts = pastDate();
  return {
    roomCode: ROOM_CODE,
    roomName: "Noche de Trivia",
    hostId: hostUid,
    status: "WAITING",
    category: "MIX",
    questionIds: ["mus_01", "cin_01", "cul_01", "com_01"],
    currentIndex: 0,
    questionDurationSec: 15,
    playerCount: 1,
    memberUids: [hostUid],
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makePlayer(playerUid, hostFlag, overrides = {}) {
  const ts = pastDate();
  return {
    playerId: playerUid,
    roomCode: ROOM_CODE,
    nickname: hostFlag ? "AliceHost" : "BobGuest",
    avatarId: hostFlag ? "fox" : "robot",
    avatarColorId: hostFlag ? "violet" : "aqua",
    avatarAccessory: hostFlag ? "crown" : "headphones",
    score: 0,
    streak: 0,
    correctCount: 0,
    lastAnswerIndex: -1,
    lastAnsweredRound: -1,
    lastPointsEarned: 0,
    reactionEmoji: "",
    hostFlag,
    readyFlag: false,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write users or rooms", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(HOST_UID).get());
  await assertFails(unauthDb.collection("users").doc(HOST_UID).set(makeUserProfile(HOST_UID)));
  await assertFails(unauthDb.collection("rooms").doc(ROOM_CODE).get());
  await assertFails(unauthDb.collection("rooms").doc(ROOM_CODE).set(makeRoom(HOST_UID)));
});

test("User profile: owner can create/update/read; cross-user blocked; shadow/future rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(GUEST_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(HOST_UID).set(makeUserProfile(HOST_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(HOST_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(HOST_UID).update({
      nickname: "SuperAlice",
      avatarId: "dragon",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(HOST_UID).get());
  await assertFails(bobDb.collection("users").doc(HOST_UID).update({ nickname: "Hack" }));

  // Immutable field & shadow field & future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(HOST_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(HOST_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(GUEST_UID).set(
      makeUserProfile(GUEST_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );
});

test("Room creation & player batch join/update/query alignment succeed and block outsiders", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const guestDb = testEnv.authenticatedContext(GUEST_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();

  // Host atomically creates room + host player doc
  const createBatch = hostDb.batch();
  const roomRef = hostDb.collection("rooms").doc(ROOM_CODE);
  createBatch.set(roomRef, makeRoom(HOST_UID));
  createBatch.set(roomRef.collection("players").doc(HOST_UID), makePlayer(HOST_UID, true));
  await assertSucceeds(createBatch.commit());

  // Filtered memberUids query succeeds; unfiltered query fails
  await assertSucceeds(
    hostDb.collection("rooms").where("memberUids", "array-contains", HOST_UID).get()
  );
  await assertFails(hostDb.collection("rooms").get());

  // Guest gets room by code & atomically joins
  await assertSucceeds(guestDb.collection("rooms").doc(ROOM_CODE).get());
  const joinBatch = guestDb.batch();
  const guestRoomRef = guestDb.collection("rooms").doc(ROOM_CODE);
  joinBatch.update(guestRoomRef, {
    memberUids: [HOST_UID, GUEST_UID],
    playerCount: 2,
    updatedAt: pastDate(1000),
  });
  joinBatch.set(guestRoomRef.collection("players").doc(GUEST_UID), makePlayer(GUEST_UID, false));
  await assertSucceeds(joinBatch.commit());

  // Members can read each other's player doc via allow get; collection list is denied
  await assertSucceeds(guestDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(HOST_UID).get());
  await assertFails(guestDb.collection("rooms").doc(ROOM_CODE).collection("players").get());

  // Outsider cannot read member player doc or modify room
  await assertFails(
    outsiderDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(HOST_UID).get()
  );
  await assertFails(
    outsiderDb.collection("rooms").doc(ROOM_CODE).update({ status: "PLAYING", updatedAt: pastDate(500) })
  );

  // Guest cannot hijack host controls
  await assertFails(
    guestDb.collection("rooms").doc(ROOM_CODE).update({ status: "PLAYING", updatedAt: pastDate(500) })
  );

  // Guest cannot spoof hostFlag on create or update another player's score
  await assertFails(
    guestDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(HOST_UID).update({
      score: 9999,
      updatedAt: pastDate(500),
    })
  );

  // Host starts game and sets roundStartedAt
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "PLAYING",
      currentIndex: 0,
      roundStartedAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Guest answers question and updates own score/streak/reaction
  await assertSucceeds(
    guestDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(GUEST_UID).update({
      score: 850,
      streak: 1,
      correctCount: 1,
      lastAnswerIndex: 2,
      lastAnsweredRound: 0,
      lastPointsEarned: 850,
      reactionEmoji: "🔥",
      updatedAt: pastDate(200),
    })
  );

  // Host finishes room -> terminal state lock rejects further updates
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "FINISHED",
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "PLAYING",
      updatedAt: pastDate(50),
    })
  );
});
