const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_reddevil_123";
const BOB_UID = "bob_reddevil_456";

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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rogue",
      email: "rogue@example.com",
      preferredLanguage: "en",
      notificationsEnabled: true,
      xpPoints: 0,
      completedLessonsCount: 0,
      solvedChallengesCount: 0,
      securityScansCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("chat_messages").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("learning_progress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("security_reports").get());
});

test("UserProfile: owner create, partial update, immutable guards, and shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Cyber",
      email: "alice@example.com",
      preferredLanguage: "ar",
      notificationsEnabled: true,
      xpPoints: 0,
      completedLessonsCount: 0,
      solvedChallengesCount: 0,
      securityScansCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "en",
      xpPoints: 150,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable email mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      email: "spoofed@example.com",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xpPoints: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject ghost field / @DocumentId id field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_ghost").set({
      id: "msg_ghost",
      userId: ALICE_UID,
      sender: "user",
      content: "Hello",
      topicTag: "general",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's profile or subcollections", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      preferredLanguage: "en",
      notificationsEnabled: true,
      xpPoints: 50,
      completedLessonsCount: 1,
      solvedChallengesCount: 0,
      securityScansCount: 1,
      createdAt: created,
      updatedAt: created,
    });
    await adminDb.collection("users").doc(ALICE_UID).collection("security_reports").doc("rep_1").set({
      userId: ALICE_UID,
      reportType: "device",
      targetSummary: "Pixel Audit",
      riskLevel: "SAFE",
      score: 92,
      findingsSummary: "Device lock active.",
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xpPoints: 999, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("security_reports").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("security_reports").doc("rep_1").delete());
});

test("Subcollections: chat_messages, learning_progress, security_reports Kotlin-aligned CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Chat messages: create, list, delete succeed; update fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_1").set({
      userId: ALICE_UID,
      sender: "user",
      content: "Explain phishing defense in Arabic.",
      topicTag: "phishing",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").orderBy("createdAt").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_1").update({
      content: "Tampered",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chat_messages").doc("msg_1").delete()
  );

  // Learning progress: create, update, list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("lesson_linux").set({
      userId: ALICE_UID,
      itemType: "lesson",
      itemId: "lesson_linux",
      completed: true,
      scoreEarned: 100,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("lesson_linux").update({
      completed: true,
      scoreEarned: 150,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("lesson_linux").update({
      itemType: "ctf",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").get()
  );

  // Security reports: create, list, delete; invalid riskLevel rejected
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("security_reports").doc("rep_url_1").set({
      userId: ALICE_UID,
      reportType: "url",
      targetSummary: "https://example.com",
      riskLevel: "SAFE",
      score: 95,
      findingsSummary: "TLS valid, no spoofed domain indicators.",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("security_reports").doc("rep_bad").set({
      userId: ALICE_UID,
      reportType: "url",
      targetSummary: "https://bad.test",
      riskLevel: "UNKNOWN_LEVEL",
      score: 50,
      findingsSummary: "Invalid enum test",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("security_reports").get()
  );
});
