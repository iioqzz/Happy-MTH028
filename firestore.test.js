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

test("Unauthenticated user: cannot read or write user progress or question records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      currentQuestionIndex: 0,
      answeredCount: 0,
      correctCount: 0,
      totalAttempts: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("records").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_001")
      .set({
        userId: ALICE_UID,
        questionId: "q_001",
        selectedIndex: 0,
        correct: true,
        inWrongBank: false,
        wrongCount: 0,
        flagged: false,
        createdAt: past,
        updatedAt: past,
      })
  );
});

test("Owner user progress: create, partial update, and security bounds enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      currentQuestionIndex: 0,
      answeredCount: 0,
      correctCount: 0,
      totalAttempts: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentQuestionIndex: 4,
      answeredCount: 4,
      correctCount: 3,
      totalAttempts: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      currentQuestionIndex: 5,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject collection list on /users
  await assertFails(aliceDb.collection("users").get());
});

test("Owner question records: create, empty list, partial update, and constraints enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Listing empty subcollection must succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("records").get()
  );

  // Mirror Kotlin payload (no @DocumentId `id` field, omit null optional `note`)
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_001")
      .set({
        userId: ALICE_UID,
        questionId: "q_001",
        selectedIndex: 1,
        correct: false,
        inWrongBank: true,
        wrongCount: 1,
        flagged: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Partial update: resolved in wrong bank, note added
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_001")
      .update({
        selectedIndex: 0,
        correct: true,
        inWrongBank: false,
        flagged: false,
        note: "Row reduction pivot check",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // List populated records succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("records").get()
  );

  // Reject unexpected `id` field on fresh doc
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_002")
      .set({
        id: "q_002",
        userId: ALICE_UID,
        questionId: "q_002",
        selectedIndex: 0,
        correct: true,
        inWrongBank: false,
        wrongCount: 0,
        flagged: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject mismatched questionId vs doc ID
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_003")
      .set({
        userId: ALICE_UID,
        questionId: "q_999",
        selectedIndex: 0,
        correct: true,
        inWrongBank: false,
        wrongCount: 0,
        flagged: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject oversized note (> 300 chars)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_001")
      .update({
        note: "x".repeat(301),
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Cross-user isolation: Bob cannot read, list, create, update, or delete Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const past = new Date(Date.now() - 10000);
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      currentQuestionIndex: 2,
      answeredCount: 2,
      correctCount: 2,
      totalAttempts: 2,
      createdAt: past,
      updatedAt: past,
    });
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_001")
      .set({
        userId: ALICE_UID,
        questionId: "q_001",
        selectedIndex: 0,
        correct: true,
        inWrongBank: false,
        wrongCount: 0,
        flagged: false,
        createdAt: past,
        updatedAt: past,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 1000);

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      currentQuestionIndex: 99,
      updatedAt: past,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("records").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_001")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("records")
      .doc("q_001")
      .delete()
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: ALICE_UID,
      currentQuestionIndex: 0,
      answeredCount: 0,
      correctCount: 0,
      totalAttempts: 0,
      createdAt: past,
      updatedAt: past,
    })
  );
});
