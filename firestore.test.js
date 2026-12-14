const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";
const EVE_UID = "eve_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("unauthenticated access is denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("rooms").doc("room_1").get());
  await assertFails(unauth.collection("rush_scores").get());
  await assertFails(
    unauth.collection("rush_scores").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      bestScore: 10,
      bestStreak: 5,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("user profile, repertoire, and study plan are strictly owner-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com" }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com" }).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "أليس",
      puzzleRushBest: 12,
      dailyStreak: 4,
      syncedGamesCount: 5,
      avgAccuracy: 82,
      syncedSummaryJson: "{}",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyStreak: 5,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "بوب",
      puzzleRushBest: 99,
      dailyStreak: 1,
      syncedGamesCount: 0,
      avgAccuracy: 50,
      syncedSummaryJson: "{}",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Repertoire subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("repertoire").doc("rep_1").set({
      userId: ALICE_UID,
      nameArabic: "الدفاع الصقلي",
      sideColor: "BLACK",
      linesJson: "[[\"e2e4\",\"c7c5\"]]",
      version: 1,
      repetitions: 2,
      intervalDays: 6,
      easeFactor: 2.5,
      nextReviewEpochMs: 1765000000000,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("repertoire").doc("rep_1").get()
  );

  // Study plan subcollection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("study_plans").doc("plan_1").set({
      userId: ALICE_UID,
      summaryArabic: "خطة أسبوعية مركزة",
      focusAreaArabic: "نهايات الرخ",
      planJson: "[]",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("study_plans").doc("plan_1").get()
  );
});

test("Puzzle Rush leaderboard allows signed-in list and owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("rush_scores").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "أليس",
      bestScore: 18,
      bestStreak: 9,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("rush_scores").get());
  await assertFails(
    bobDb.collection("rush_scores").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "مخترق",
      bestScore: 499,
      bestStreak: 99,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Multiplayer rooms enforce create -> join -> move -> terminal FINISHED lock and filtered list queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const roomAlice = aliceDb.collection("rooms").doc("room_123");
  await assertSucceeds(
    roomAlice.set({
      roomCode: "RM-123",
      titleArabic: "مباراة ودية",
      roomType: "REALTIME",
      timeControlHours: 0,
      hostUid: ALICE_UID,
      hostName: "أليس",
      guestUid: "",
      guestName: "",
      hostColor: "WHITE",
      memberUids: [ALICE_UID],
      fen: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
      movesUci: [],
      turnColor: "WHITE",
      status: "WAITING",
      winnerUid: "",
      resultReasonArabic: "",
      lastMoveByUid: ALICE_UID,
      createdAt: created,
      updatedAt: created,
      lastMoveAt: created,
    })
  );

  // Filtered query on WAITING rooms succeeds
  await assertSucceeds(bobDb.collection("rooms").where("status", "==", "WAITING").get());

  // Bob joins WAITING room
  const roomBob = bobDb.collection("rooms").doc("room_123");
  await assertSucceeds(
    roomBob.update({
      guestUid: BOB_UID,
      guestName: "بوب",
      memberUids: [ALICE_UID, BOB_UID],
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 4000),
    })
  );

  // Filtered memberUids query succeeds for Bob
  await assertSucceeds(
    bobDb.collection("rooms").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Unfiltered rooms query fails for Eve (ACTIVE room exists)
  await assertFails(eveDb.collection("rooms").get());
  await assertFails(eveDb.collection("rooms").doc("room_123").get());
  await assertFails(
    eveDb.collection("rooms").doc("room_123").update({
      fen: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1",
      movesUci: ["e2e4"],
      turnColor: "BLACK",
      lastMoveByUid: EVE_UID,
      updatedAt: new Date(Date.now() - 3000),
      lastMoveAt: new Date(Date.now() - 3000),
    })
  );

  // Alice submits a valid move
  await assertSucceeds(
    roomAlice.update({
      fen: "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1",
      movesUci: ["e2e4"],
      turnColor: "BLACK",
      lastMoveByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 2000),
      lastMoveAt: new Date(Date.now() - 2000),
    })
  );

  // Bob resigns / finishes the match
  await assertSucceeds(
    roomBob.update({
      status: "FINISHED",
      winnerUid: ALICE_UID,
      resultReasonArabic: "انسحاب الأسود",
      lastMoveByUid: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
      lastMoveAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock: once FINISHED, no further updates allowed
  await assertFails(
    roomAlice.update({
      winnerUid: BOB_UID,
      lastMoveByUid: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
      lastMoveAt: new Date(Date.now() - 500),
    })
  );
});
