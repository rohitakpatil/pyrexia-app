const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_user_1";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

const past = () => new Date(Date.now() - 5000);

function validUserPayload(uid) {
  const now = past();
  return {
    userId: uid,
    displayName: "Priya Sharma",
    email: "priya@example.com",
    targetExam: "NORCET",
    planTier: "FREE",
    totalSolved: 0,
    totalCorrect: 0,
    testsTaken: 0,
    studyStreakDays: 1,
    createdAt: now,
    updatedAt: now,
  };
}

function validQuestionPayload(published = true) {
  const now = past();
  return {
    subject: "Fundamentals of Nursing",
    examTag: "NORCET",
    questionText: "Which bag is used for blood-soaked cotton swabs?",
    options: ["Red", "Yellow", "White", "Blue"],
    correctIndex: 1,
    rationale: "Yellow bag is designated for soiled anatomical waste.",
    accessTier: "FREE",
    published,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("questions").where("published", "==", true).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("Student creates own FREE profile, cannot self-upgrade to PRO, cannot read another student", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Reject self-upgrade to PRO
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      planTier: "PRO",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read (PII isolation)
  await assertFails(bob.collection("users").doc(ALICE_UID).get());

  // Allow valid stats update
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      totalSolved: 5,
      totalCorrect: 4,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Bookmarks and immutable test attempts are strictly user-isolated", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = past();

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("bookmarks").doc("q_fon_01").set({
      userId: ALICE_UID,
      questionId: "q_fon_01",
      subject: "Fundamentals of Nursing",
      questionPreview: "Position after lumbar puncture?",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("test_attempts").doc("att_1").set({
      userId: ALICE_UID,
      testId: "test_norcet_free_01",
      testTitle: "NORCET Starter Grand Mock",
      subject: "Full Syllabus",
      totalQuestions: 5,
      correctCount: 3,
      wrongCount: 1,
      skippedCount: 1,
      marksObtained: 2.67,
      maxMarks: 5.0,
      accuracyPercent: 75.0,
      negativeMarking: true,
      durationSeconds: 320,
      createdAt: now,
    })
  );

  // Immutable: student cannot alter a submitted test attempt
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("test_attempts").doc("att_1").update({
      correctCount: 5,
    })
  );
});

test("Students can only list published curriculum and cannot write; verified admin has full CRUD", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("questions").doc("q_pub").set(validQuestionPayload(true));
    await db.collection("questions").doc("q_draft").set(validQuestionPayload(false));
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  // Aligned student query succeeds
  await assertSucceeds(alice.collection("questions").where("published", "==", true).get());
  // Unfiltered query denied
  await assertFails(alice.collection("questions").get());
  // Draft read denied
  await assertFails(alice.collection("questions").doc("q_draft").get());
  // Student write denied
  await assertFails(alice.collection("questions").doc("q_hack").set(validQuestionPayload(true)));

  // Spoofed unverified bootstrap admin email denied
  const spoofAdmin = testEnv.authenticatedContext("spoof_uid", {
    email: "rohitakpatil@gmail.com",
    email_verified: false,
  }).firestore();
  await assertFails(spoofAdmin.collection("questions").doc("q_spoof").set(validQuestionPayload(true)));

  // Verified admin succeeds creating, updating, and reading drafts
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "rohitakpatil@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(admin.collection("questions").doc("q_admin").set(validQuestionPayload(true)));
  await assertSucceeds(admin.collection("questions").doc("q_draft").get());
  await assertSucceeds(
    admin.collection("questions").doc("q_admin").update({
      questionText: "Updated BMW soiled waste color code question?",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject future timestamp
  await assertFails(
    admin.collection("questions").doc("q_future").set({
      ...validQuestionPayload(true),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
