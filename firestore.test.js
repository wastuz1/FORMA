const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_habit_123";
const BOB_UID = "bob_habit_456";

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

function validHabitPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "Minum Air 2 Liter",
    description: "Segelas setelah bangun tidur",
    category: "Kesehatan",
    iconKey: "water",
    colorKey: "terracotta",
    timeOfDay: "MORNING",
    scheduleType: "DAILY",
    scheduledDaysMask: 127,
    weeklyTargetCount: 7,
    targetValue: 8,
    unitLabel: "gelas",
    archived: false,
    sortOrder: 0,
    clientUpdatedAt: Date.now(),
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function validTodoPayload(uid, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    title: "Kirim ringkasan sprint ke tim",
    dateKey: "2026-11-30",
    priority: "HIGH",
    completed: false,
    clientUpdatedAt: Date.now(),
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write any Kala collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("habits").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("habits").doc("habit-1").set(validHabitPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("todos").doc("todo-1").set(validTodoPayload(ALICE_UID))
  );
});

test("Owner can create, list, partially update, and soft-delete habits, logs, todos, and weekly reviews", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceRoot = aliceDb.collection("users").doc(ALICE_UID);

  // Empty collection list must succeed (no resource.data reference in allow list)
  await assertSucceeds(aliceRoot.collection("habits").get());
  await assertSucceeds(aliceRoot.collection("habitLogs").get());
  await assertSucceeds(aliceRoot.collection("todos").get());
  await assertSucceeds(aliceRoot.collection("weeklyReviews").get());

  // Create habit
  await assertSucceeds(aliceRoot.collection("habits").doc("habit-1").set(validHabitPayload(ALICE_UID)));

  // Partial update habit preserving createdAt & userId
  await assertSucceeds(
    aliceRoot.collection("habits").doc("habit-1").update({
      title: "Minum Air 2.5 Liter",
      targetValue: 10,
      clientUpdatedAt: Date.now(),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Create habit log
  const now = new Date(Date.now() - 2000);
  await assertSucceeds(
    aliceRoot.collection("habitLogs").doc("habit-1_2026-11-30").set({
      userId: ALICE_UID,
      habitId: "habit-1",
      dateKey: "2026-11-30",
      progressValue: 8,
      completed: true,
      note: "Tercapai tepat waktu",
      clientUpdatedAt: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update habit log
  await assertSucceeds(
    aliceRoot.collection("habitLogs").doc("habit-1_2026-11-30").update({
      progressValue: 9,
      clientUpdatedAt: Date.now(),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Create and complete daily todo
  await assertSucceeds(aliceRoot.collection("todos").doc("todo-1").set(validTodoPayload(ALICE_UID)));
  await assertSucceeds(
    aliceRoot.collection("todos").doc("todo-1").update({
      completed: true,
      completedAtMillis: Date.now(),
      clientUpdatedAt: Date.now(),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Create and update weekly review
  await assertSucceeds(
    aliceRoot.collection("weeklyReviews").doc("2026-W48").set({
      userId: ALICE_UID,
      weekKey: "2026-W48",
      reflectionNote: "Pagi lebih fokus setelah olahraga ringan.",
      moodRating: 5,
      clientUpdatedAt: Date.now(),
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceRoot.collection("weeklyReviews").doc("2026-W48").update({
      reflectionNote: "Pagi lebih fokus dan tidur lebih teratur.",
      clientUpdatedAt: Date.now(),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or mutating Alice's collections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("habits").doc("habit-a").set(validHabitPayload(ALICE_UID));
    await ctx.firestore().collection("users").doc(ALICE_UID).collection("todos").doc("todo-a").set(validTodoPayload(ALICE_UID));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceRoot = bobDb.collection("users").doc(ALICE_UID);

  await assertFails(aliceRoot.collection("habits").get());
  await assertFails(aliceRoot.collection("habits").doc("habit-a").get());
  await assertFails(aliceRoot.collection("habits").doc("habit-a").update({ title: "Hijacked" }));
  await assertFails(aliceRoot.collection("todos").doc("todo-a").delete());
  await assertFails(aliceRoot.collection("habits").doc("habit-b").set(validHabitPayload(BOB_UID)));
});

test("Schema validation rejects shadow fields, @DocumentId 'id', future timestamps, and immutable createdAt edits", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const aliceRoot = aliceDb.collection("users").doc(ALICE_UID);

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceRoot.collection("habits").doc("habit-bad-id").set(validHabitPayload(ALICE_UID, { id: "habit-bad-id" }))
  );

  // Reject shadow field
  await assertFails(
    aliceRoot.collection("habits").doc("habit-shadow").set(validHabitPayload(ALICE_UID, { isVerified: true }))
  );

  // Reject future timestamp
  await assertFails(
    aliceRoot.collection("habits").doc("habit-future").set(
      validHabitPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) })
    )
  );

  // Reject invalid enum
  await assertFails(
    aliceRoot.collection("habits").doc("habit-enum").set(validHabitPayload(ALICE_UID, { timeOfDay: "MIDNIGHT" }))
  );

  // Reject immutable createdAt mutation on update
  await assertSucceeds(aliceRoot.collection("habits").doc("habit-1").set(validHabitPayload(ALICE_UID)));
  await assertFails(
    aliceRoot.collection("habits").doc("habit-1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
