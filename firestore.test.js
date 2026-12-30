const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_driver_1";
const BOB_UID = "bob_driver_2";
const ADMIN_EMAIL = "pavelprodhan8@gmail.com";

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

function sampleProfile(uid, ts) {
  return {
    userId: uid,
    playerName: "Pavel Driver",
    coins: 5200,
    selectedCarId: "corolla_grande",
    highestUnlockedRound: 4,
    completedCount: 3,
    totalStars: 8,
    createdAt: ts,
    updatedAt: ts,
  };
}

function sampleCar(carId, ts) {
  return {
    carId,
    paintIndex: 2,
    wheelIndex: 1,
    engineLevel: 2,
    brakeLevel: 2,
    nitroLevel: 1,
    fuelPercent: 85.5,
    damagePercent: 10.0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function sampleCert(roundNumber, ts) {
  return {
    roundNumber,
    playerName: "Pavel Driver",
    roadTitle: "Padma Bridge Crossing",
    carName: "Corolla Grande BD",
    completionTimeSec: 64,
    coinsEarned: 950,
    stars: 3,
    completedAt: ts,
  };
}

test("Unauthenticated users are blocked from all collections", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(sampleProfile(ALICE_UID, ts)));
  await assertFails(db.collection("leaderboard").limit(50).get());
  await assertFails(db.collection("app_config").doc("latest_release").get());
});

test("Owner can create, read, and update profile with immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(sampleProfile(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 6500,
      highestUnlockedRound: 5,
      completedCount: 4,
      totalStars: 11,
      updatedAt: updated,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 7000,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject unexpected @DocumentId 'id' key
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      id: ALICE_UID,
      updatedAt: updated,
    })
  );
});

test("Cross-user isolation on users, ownedCars, and certificates", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(sampleProfile(BOB_UID, ts));
    await db.collection("users").doc(BOB_UID).collection("ownedCars").doc("dhaka_compact").set(sampleCar("dhaka_compact", ts));
    await db.collection("users").doc(BOB_UID).collection("certificates").doc("round_1").set(sampleCert(1, ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("ownedCars").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("certificates").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ coins: 999999, updatedAt: new Date(Date.now() - 1000) }));
});

test("Owner can manage ownedCars and certificates subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ownedCars").doc("nitol_swift").set(sampleCar("nitol_swift", ts))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ownedCars").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ownedCars").doc("nitol_swift").update({
      engineLevel: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("ownedCars").doc("bad_car").set({
      ...sampleCar("bad_car", ts),
      engineLevel: 99,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("round_1").set(sampleCert(1, ts))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("certificates").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("round_2").set({
      ...sampleCert(2, ts),
      stars: 5,
    })
  );
});

test("Leaderboard allows bounded signed-in reads and owner-only writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const aliceEntry = {
    userId: ALICE_UID,
    displayName: "Alice BD",
    highestRound: 12,
    completedCount: 11,
    totalStars: 30,
    selectedCarName: "Padma Cruiser 4x4",
    updatedAt: ts,
  };

  await assertSucceeds(aliceDb.collection("leaderboard").doc(ALICE_UID).set(aliceEntry));
  await assertSucceeds(bobDb.collection("leaderboard").orderBy("highestRound", "desc").limit(50).get());
  await assertFails(bobDb.collection("leaderboard").doc(ALICE_UID).update({ highestRound: 1, updatedAt: ts }));
  await assertFails(aliceDb.collection("leaderboard").limit(500).get());
});

test("App update config is readable by signed-in users and writable only by verified admin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "player@example.com", email_verified: true }).firestore();
  const unverifiedAdminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const ts = new Date(Date.now() - 2000);

  const releaseDoc = {
    latestVersionCode: 2,
    latestVersionName: "1.1",
    apkDownloadUrl: "https://example.com/dhaka-drive-1.1.apk",
    releaseNotes: "New bridges and faster cars!",
    mandatory: false,
    updatedAt: ts,
  };

  await assertFails(aliceDb.collection("app_config").doc("latest_release").set(releaseDoc));
  await assertFails(unverifiedAdminDb.collection("app_config").doc("latest_release").set(releaseDoc));
  await assertSucceeds(adminDb.collection("app_config").doc("latest_release").set(releaseDoc));

  // Signed-in players can read latest_release, cannot list or read other config docs
  await assertSucceeds(aliceDb.collection("app_config").doc("latest_release").get());
  await assertFails(aliceDb.collection("app_config").get());
  await assertFails(aliceDb.collection("app_config").doc("secret_config").get());

  // Non-HTTPS APK download URL rejected even for admin
  await assertFails(
    adminDb.collection("app_config").doc("latest_release").set({
      ...releaseDoc,
      apkDownloadUrl: "http://insecure.example.com/app.apk",
    })
  );
});
