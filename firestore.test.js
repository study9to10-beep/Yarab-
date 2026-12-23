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

test("Unauthenticated users cannot read or write any user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("topics").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("profile")
      .doc("settings")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .doc("s1")
      .set({
        userId: ALICE_UID,
        topicId: "t1",
        topicName: "Assamese Literature",
        durationMinutes: 25,
        dateKey: "2026-12-22",
        createdAt: new Date(Date.now() - 1000),
      })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topics")
      .doc("topic_1")
      .set({
        userId: ALICE_UID,
        name: "Physics",
        category: "Science",
        targetMinutesPerDay: 60,
        totalMinutes: 0,
        sessionsCount: 0,
        lastStudiedDate: "",
        accentKey: "CRIMSON",
        archived: false,
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("topics").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topics")
      .doc("topic_1")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topics")
      .doc("topic_1")
      .update({
        name: "Hacked",
        updatedAt: new Date(Date.now() - 500),
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("topics")
      .doc("topic_1")
      .delete()
  );
});

test("UserSettings create, partial update, invalid intensity and immutable guards", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("profile")
    .doc("settings");
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      displayName: "Dipankar",
      dailyGoalMinutes: 120,
      roastIntensity: "SAVAGE",
      scriptMode: "BOTH",
      rivalName: "বৰুৱাৰ ল'ৰা",
      remindersEnabled: true,
      reminderHour: 19,
      reminderMinute: 30,
      reminderIntervalHours: 3,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    ref.update({
      roastIntensity: "SPICY",
      dailyGoalMinutes: 180,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid docId
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("profile")
      .doc("other")
      .set({
        userId: ALICE_UID,
        displayName: "Dipankar",
        dailyGoalMinutes: 120,
        roastIntensity: "SAVAGE",
        scriptMode: "BOTH",
        rivalName: "Rival",
        remindersEnabled: true,
        reminderHour: 19,
        reminderMinute: 30,
        reminderIntervalHours: 3,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject ghost field
  await assertFails(
    ref.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid intensity enum
  await assertFails(
    ref.update({
      roastIntensity: "EXTREME",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("StudyTopic lifecycle mirrors Kotlin payloads and rejects @DocumentId id or bad updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const topics = aliceDb.collection("users").doc(ALICE_UID).collection("topics");
  const created = new Date(Date.now() - 5000);

  // Empty list query succeeds on user-scoped subcollection
  await assertSucceeds(topics.get());

  // Valid create (NO "id" field)
  await assertSucceeds(
    topics.doc("topic_math").set({
      userId: ALICE_UID,
      name: "Calculus",
      category: "Mathematics",
      targetMinutesPerDay: 45,
      totalMinutes: 0,
      sessionsCount: 0,
      lastStudiedDate: "",
      accentKey: "BRASS",
      archived: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject create containing @DocumentId "id" key
  await assertFails(
    topics.doc("topic_bad").set({
      id: "topic_bad",
      userId: ALICE_UID,
      name: "Invalid",
      category: "General",
      targetMinutesPerDay: 30,
      totalMinutes: 0,
      sessionsCount: 0,
      lastStudiedDate: "",
      accentKey: "CRIMSON",
      archived: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid progress increment update
  await assertSucceeds(
    topics.doc("topic_math").update({
      totalMinutes: 45,
      sessionsCount: 1,
      lastStudiedDate: "2026-12-22",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Valid metadata edit update
  await assertSucceeds(
    topics.doc("topic_math").update({
      name: "Integral Calculus",
      category: "Mathematics",
      targetMinutesPerDay: 60,
      accentKey: "FOREST",
      archived: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    topics.doc("topic_math").update({
      archived: true,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Valid archive toggle
  await assertSucceeds(
    topics.doc("topic_math").update({
      archived: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("StudySession and CustomRoast enforce schema and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 2000);
  const sessions = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("sessions");
  const roasts = aliceDb.collection("users").doc(ALICE_UID).collection("roasts");

  await assertSucceeds(
    sessions.doc("sess_1").set({
      userId: ALICE_UID,
      topicId: "topic_math",
      topicName: "Calculus",
      durationMinutes: 30,
      dateKey: "2026-12-22",
      note: "Solved 10 integrals",
      roastUsed: "ওই এলাহুৱা, বহি থাকিলে নহ'ব!",
      createdAt: created,
    })
  );

  // Invalid dateKey format rejected
  await assertFails(
    sessions.doc("sess_2").set({
      userId: ALICE_UID,
      topicId: "topic_math",
      topicName: "Calculus",
      durationMinutes: 30,
      dateKey: "22-12-2026",
      createdAt: created,
    })
  );

  // Only note can be updated on session
  await assertSucceeds(
    sessions.doc("sess_1").update({ note: "Solved 12 integrals" })
  );
  await assertFails(
    sessions.doc("sess_1").update({ durationMinutes: 999 })
  );

  // CustomRoast create + update + delete
  await assertSucceeds(
    roasts.doc("roast_1").set({
      userId: ALICE_UID,
      assameseText: "ওই গাধা, মোবাইল থৈ কিতাপ মেল!",
      romanText: "Oi gadha, mobile thoi kitap mel!",
      comparisonLabel: "বৰুৱাৰ ল'ৰা",
      intensity: "SAVAGE",
      createdAt: created,
    })
  );
  await assertSucceeds(
    roasts.doc("roast_1").update({
      intensity: "SPICY",
    })
  );
  await assertFails(
    roasts.doc("roast_1").update({
      userId: BOB_UID,
    })
  );
  await assertSucceeds(roasts.doc("roast_1").delete());
});
