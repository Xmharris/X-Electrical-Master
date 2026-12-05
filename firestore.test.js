const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_electrician_01";
const BOB_UID = "bob_electrician_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

function validProfile(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Alex Rivera",
    examGoal: "JOURNEYMAN",
    necEdition: "2023",
    targetScorePercent: 80,
    studyStreakDays: 3,
    totalQuestionsAnswered: 25,
    totalCorrectAnswers: 21,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validAttempt(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    category: "Grounding & Bonding",
    articleFocus: "Art. 250",
    totalQuestions: 10,
    correctCount: 8,
    scorePercent: 80,
    durationSeconds: 340,
    examMode: "PRACTICE",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validFlashcard(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    articleRef: "NEC 210.8(A)",
    category: "Branch Circuits",
    masteryLevel: "LEARNING",
    correctStreak: 2,
    reviewCount: 4,
    bookmarked: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validBookmark(uid, ts = new Date(Date.now() - 2000), withNote = false) {
  const doc = {
    userId: uid,
    articleNumber: "250.24",
    title: "Grounding Service-Supplied Alternating-Current Systems",
    category: "Grounding & Bonding",
    createdAt: ts,
    updatedAt: ts,
  };
  if (withNote) {
    doc.personalNote = "Main bonding jumper only at service disconnect, never in subpanel.";
  }
  return doc;
}

function validFeedback(uid, ts = new Date(Date.now() - 2000), withEmail = false) {
  const doc = {
    userId: uid,
    reporterName: "Alex Rivera",
    category: "BUG",
    subject: "Diagram zoom clipping on landscape tablet",
    message: "When rotating to landscape in NEC 250.24 detail view, the schematic legend wraps tightly.",
    screenContext: "NEC Code Database",
    appVersion: "2.0 (2)",
    deviceInfo: "Android 15 (SDK 35) • Pixel 8",
    createdAt: ts,
    updatedAt: ts,
  };
  if (withEmail) {
    doc.contactEmail = "alex.tester@example.com";
  }
  return doc;
}

test("Unauthenticated users cannot read or write any NEC X-PLORER collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("flashcardProgress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(unauthDb.collection("feedbackReports").doc("rep_01").set(validFeedback(ALICE_UID)));
  await assertFails(unauthDb.collection("feedbackReports").where("userId", "==", ALICE_UID).get());
});

test("UserProfile: owner can create and run allowed action updates, but cannot inject ghost fields or mutate createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfile(ALICE_UID, created)));
  await assertSucceeds(profileRef.get());

  // Action 1: Update exam preferences
  await assertSucceeds(
    profileRef.update({
      examGoal: "MASTER",
      targetScorePercent: 85,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: Record study metrics
  await assertSucceeds(
    profileRef.update({
      studyStreakDays: 4,
      totalQuestionsAnswered: 35,
      totalCorrectAnswers: 30,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid totalCorrectAnswers > totalQuestionsAnswered
  await assertFails(
    profileRef.update({
      totalQuestionsAnswered: 10,
      totalCorrectAnswers: 15,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject shadow/ghost field injection
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    profileRef.update({
      examGoal: "INSPECTOR",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject listing /users root collection
  await assertFails(aliceDb.collection("users").get());
});

test("Cross-user isolation: Bob cannot read, list, or write Alice's profile, subcollections, or feedback reports", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID));
    await db.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").set(validAttempt(ALICE_UID));
    await db.collection("users").doc(ALICE_UID).collection("flashcardProgress").doc("fc_210_8").set(validFlashcard(ALICE_UID));
    await db.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_250_24").set(validBookmark(ALICE_UID, new Date(Date.now() - 2000), true));
    await db.collection("feedbackReports").doc("rep_alice_1").set(validFeedback(ALICE_UID, new Date(Date.now() - 2000), true));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quizAttempts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("quizAttempts").doc("att_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("flashcardProgress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_250_24").update({
      personalNote: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobDb.collection("feedbackReports").doc("rep_alice_1").get());
  await assertFails(bobDb.collection("feedbackReports").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("feedbackReports").get());
  await assertFails(bobDb.collection("feedbackReports").doc("rep_alice_1").delete());
});

test("QuizAttempts: owner can create, list, delete; updates and extra @DocumentId 'id' are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const attemptsCol = aliceDb.collection("users").doc(ALICE_UID).collection("quizAttempts");

  await assertSucceeds(attemptsCol.doc("attempt_01").set(validAttempt(ALICE_UID)));
  await assertSucceeds(attemptsCol.orderBy("createdAt", "desc").get());

  // Reject update (attempts are immutable)
  await assertFails(
    attemptsCol.doc("attempt_01").update({
      scorePercent: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject payload containing redundant "id" field
  await assertFails(
    attemptsCol.doc("attempt_02").set({
      ...validAttempt(ALICE_UID),
      id: "attempt_02",
    })
  );

  // Reject correctCount > totalQuestions
  await assertFails(
    attemptsCol.doc("attempt_03").set({
      ...validAttempt(ALICE_UID),
      totalQuestions: 5,
      correctCount: 6,
    })
  );

  await assertSucceeds(attemptsCol.doc("attempt_01").delete());
});

test("FlashcardProgress: owner can create, list, review-update, and toggle bookmark", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const cardsCol = aliceDb.collection("users").doc(ALICE_UID).collection("flashcardProgress");
  const cardRef = cardsCol.doc("fc_210_8_a");

  await assertSucceeds(cardRef.set(validFlashcard(ALICE_UID)));
  await assertSucceeds(cardsCol.get());

  // Action 1: Record review
  await assertSucceeds(
    cardRef.update({
      masteryLevel: "MASTERED",
      correctStreak: 3,
      reviewCount: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Action 2: Toggle bookmark
  await assertSucceeds(
    cardRef.update({
      bookmarked: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Reject invalid masteryLevel enum
  await assertFails(
    cardRef.update({
      masteryLevel: "EXPERT",
      correctStreak: 4,
      reviewCount: 6,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Reject mutating articleRef
  await assertFails(
    cardRef.update({
      articleRef: "NEC 310.16",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Bookmarks: owner can create with or without optional personalNote, update note, list, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bookmarksCol = aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks");

  // Create without optional personalNote (mirrors Kotlin .filterValues { it != null })
  await assertSucceeds(bookmarksCol.doc("art_250_24").set(validBookmark(ALICE_UID, new Date(Date.now() - 5000), false)));
  // Create with personalNote
  await assertSucceeds(bookmarksCol.doc("art_310_16").set(validBookmark(ALICE_UID, new Date(Date.now() - 5000), true)));
  await assertSucceeds(bookmarksCol.get());

  // Update personalNote
  await assertSucceeds(
    bookmarksCol.doc("art_250_24").update({
      personalNote: "Check Table 250.102(C)(1) for sizing MBJ.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject oversized note (> 1000 chars)
  await assertFails(
    bookmarksCol.doc("art_250_24").update({
      personalNote: "x".repeat(1001),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(bookmarksCol.doc("art_250_24").delete());
});

test("FeedbackReports: owner can create with/without contactEmail, list own reports, delete; updates and invalid payloads rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("feedbackReports");

  // Create without optional contactEmail
  await assertSucceeds(col.doc("rep_01").set(validFeedback(ALICE_UID, new Date(Date.now() - 4000), false)));
  // Create with optional contactEmail
  await assertSucceeds(col.doc("rep_02").set(validFeedback(ALICE_UID, new Date(Date.now() - 3000), true)));

  // Scoped list query (matches Kotlin .whereEqualTo("userId", uid))
  await assertSucceeds(col.where("userId", "==", ALICE_UID).get());

  // Unscoped list must fail
  await assertFails(col.get());

  // Update must fail (feedback reports are immutable)
  await assertFails(
    col.doc("rep_01").update({
      subject: "Tampered subject",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject too-short message (< 10 chars)
  await assertFails(
    col.doc("rep_03").set({
      ...validFeedback(ALICE_UID),
      message: "Too short",
    })
  );

  // Reject invalid category enum
  await assertFails(
    col.doc("rep_04").set({
      ...validFeedback(ALICE_UID),
      category: "SPAM",
    })
  );

  // Reject spoofing another user's userId
  await assertFails(
    col.doc("rep_05").set(validFeedback(BOB_UID))
  );

  // Owner can delete own feedback report (used during account deletion)
  await assertSucceeds(col.doc("rep_01").delete());
});
