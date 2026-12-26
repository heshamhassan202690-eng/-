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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any MEDICORE collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("questions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("flashcards").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("attempts").get());
});

test("Owner can create/update profile, questions, sessions, flashcards, attempts, and focusLogs", async () => {
  const db = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr. Alice",
      email: "alice@example.com",
      studyStreakDays: 1,
      totalFocusMinutes: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("questions").doc("q1").set({
      userId: ALICE_UID,
      stem: "What nerve supplies serratus anterior?",
      options: ["Long thoracic nerve", "Axillary nerve", "Radial nerve", "Median nerve"],
      answerIndex: 0,
      explanation: "Long thoracic nerve (C5-C7).",
      subject: "Anatomy",
      topic: "Upper limb",
      difficulty: "medium",
      premium: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("questions").doc("q1").update({
      difficulty: "hard",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("sessions").doc("s1").set({
      userId: ALICE_UID,
      title: "Brachial plexus review",
      date: "2026-12-26",
      time: "09:00",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("sessions").doc("s1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("flashcards").doc("f1").set({
      userId: ALICE_UID,
      front: "Insertion of pectoralis minor?",
      back: "Coracoid process.",
      subject: "Anatomy",
      mastered: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("attempts").doc("a1").set({
      userId: ALICE_UID,
      score: 4,
      totalQuestions: 5,
      durationSeconds: 300,
      createdAt: now,
    })
  );

  await assertSucceeds(
    db.collection("users").doc(ALICE_UID).collection("focusLogs").doc("l1").set({
      userId: ALICE_UID,
      mode: "Focus",
      durationMinutes: 25,
      objective: "Upper limb MCQs",
      createdAt: now,
    })
  );

  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("questions").get());
  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("sessions").get());
  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("flashcards").get());
  await assertSucceeds(db.collection("users").doc(ALICE_UID).collection("attempts").get());
});

test("Cross-user access, extra fields, future timestamps, and immutable mutations are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const future = new Date(Date.now() + 60000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("a1").set({
      userId: ALICE_UID,
      score: 3,
      totalQuestions: 5,
      durationSeconds: 180,
      createdAt: now,
    })
  );

  // Bob cannot read or write Alice's data
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("attempts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("questions").doc("q9").set({
    userId: BOB_UID,
    stem: "Hijack",
    options: ["A", "B"],
    answerIndex: 0,
    explanation: "",
    subject: "Anatomy",
    topic: "",
    difficulty: "easy",
    premium: false,
    createdAt: now,
    updatedAt: now,
  }));

  // Attempts cannot be updated
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("a1").update({ score: 5 })
  );

  // Reject score > totalQuestions
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("a2").set({
      userId: ALICE_UID,
      score: 6,
      totalQuestions: 5,
      durationSeconds: 180,
      createdAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("attempts").doc("a3").set({
      userId: ALICE_UID,
      score: 2,
      totalQuestions: 5,
      durationSeconds: 180,
      createdAt: future,
    })
  );

  // Reject unexpected @DocumentId 'id' field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("flashcards").doc("f2").set({
      id: "f2",
      userId: ALICE_UID,
      front: "Q",
      back: "A",
      subject: "Pathology",
      mastered: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});
