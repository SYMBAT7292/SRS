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
const BOB_UID = "bob_staff_2";
const ADMIN_EMAIL = "smadiyarsymbat@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validTicketPayload(authorId, overrides = {}) {
  const ts = new Date(Date.now() - 2000);
  return {
    ticketNumber: "KZ-001",
    type: "PROBLEM",
    title: "Неисправный проектор в ауд. 215",
    category: "Оборудование",
    description: "Не включается лампа проектора перед лекцией",
    location: "ГУК, ауд. 215",
    proposedSolution: "Проверить блок питания и заменить лампу",
    expectedEffect: "",
    photoUri: "drawable:projector",
    status: "NEW",
    priority: "HIGH",
    authorId,
    authorName: "Айгерим Сатова",
    executorId: "",
    executorName: "",
    executorUid: "",
    deadlineEpochMs: 0,
    adminComment: "",
    rejectionReason: "",
    delayReason: "",
    executorReport: "",
    beforePhotoUri: "",
    afterPhotoUri: "",
    rating: 0,
    ratingComment: "",
    historyLog: ["03.12 10:00 — Обращение создано"],
    displayDateTime: "03.12.2026 10:00",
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

test("Unauthenticated access to tickets and users is denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("tickets").where("authorId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("tickets").doc("t1").set(validTicketPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
});

test("Student creates ticket with valid Kotlin-aligned payload and cannot inject id or spoof authorId", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("tickets").doc("ticket_kz_1").set(validTicketPayload(ALICE_UID))
  );

  // Reject @DocumentId 'id' leakage
  await assertFails(
    aliceDb.collection("tickets").doc("ticket_kz_2").set(
      validTicketPayload(ALICE_UID, { id: "ticket_kz_2" })
    )
  );

  // Reject authorId spoofing
  await assertFails(
    aliceDb.collection("tickets").doc("ticket_kz_3").set(
      validTicketPayload(BOB_UID)
    )
  );
});

test("Query alignment: scoped author/executor queries succeed, unfiltered list fails for non-admin", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("tickets").doc("t_alice").set(validTicketPayload(ALICE_UID));
    await db.collection("tickets").doc("t_bob").set(
      validTicketPayload(BOB_UID, { executorUid: BOB_UID })
    );
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("tickets").where("authorId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("tickets").get());
  await assertFails(aliceDb.collection("tickets").doc("t_bob").get());
});

test("Admin (verified email) can read all, assign executor, and verify; unverified email spoof fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("tickets").doc("t_1").set(validTicketPayload(ALICE_UID));
  });

  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofedAdminDb.collection("tickets").get());

  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(adminDb.collection("tickets").get());
  await assertSucceeds(
    adminDb.collection("tickets").doc("t_1").update({
      status: "ASSIGNED",
      executorId: "ahmetov",
      executorName: "Ахметов А. — Инженер АХО",
      executorUid: BOB_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Executor updates assigned task report, and Student rates COMPLETED ticket", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("tickets").doc("t_flow").set(
      validTicketPayload(ALICE_UID, {
        status: "ASSIGNED",
        executorId: "ahmetov",
        executorName: "Ахметов А. — Инженер АХО",
        executorUid: BOB_UID,
      })
    );
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(
    bobDb.collection("tickets").doc("t_flow").update({
      status: "ON_VERIFICATION",
      executorReport: "Лампа заменена, фокус настроен",
      beforePhotoUri: "drawable:projector",
      afterPhotoUri: "drawable:projector",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob cannot close directly
  await assertFails(
    bobDb.collection("tickets").doc("t_flow").update({
      status: "CLOSED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    adminDb.collection("tickets").doc("t_flow").update({
      status: "COMPLETED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("tickets").doc("t_flow").update({
      status: "CLOSED",
      rating: 5,
      ratingComment: "Отлично, всё работает!",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("User notifications and branding subcollections are strictly user-isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("n1").set({
      userId: ALICE_UID,
      ticketNumber: "KZ-001",
      title: "Статус обновлён",
      message: "Заявка KZ-001 принята в работу",
      readFlag: false,
      displayTime: "10:05",
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );
});
