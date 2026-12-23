const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_singer_1";
const BOB_UID = "bob_singer_2";
const ADMIN_EMAIL = "kishortumdam90@gmail.com";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("recordings").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("liveRooms").where("roomVisibility", "==", "public").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      handle: "unauth",
      preferredLanguage: "Hindi",
      coins: 100,
      accountStatus: "active",
      vipMember: false,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("User profile isolation and privilege escalation prevention", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav Sharma",
      handle: "aarav_sings",
      preferredLanguage: "Hindi",
      darkTheme: true,
      coins: 200,
      followersCount: 0,
      followingCount: 0,
      recordingsCount: 0,
      streakDays: 1,
      privacyLevel: "public",
      accountStatus: "active",
      parentalSafety: false,
      vipMember: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot read or mutate Alice's private profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 99999, updatedAt: new Date(Date.now() - 1000) }));

  // Alice cannot self-promote to VIP
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      vipMember: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice can update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Classical & Bollywood vocalist",
      coins: 250,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Time traveler",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Recordings create, aligned query, like update, and cross-user protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("recordings").doc("rec_1").set({
      userId: ALICE_UID,
      artistDisplayName: "Aarav Sharma",
      artistHandle: "aarav_sings",
      songId: "song_kesar",
      songTitle: "Kesar Saanjh",
      originalArtist: "Swar Studio",
      language: "Hindi",
      caption: "Evening raga practice!",
      vocalStyle: "Studio Hall",
      mode: "solo",
      durationSec: 95,
      pitchScore: 88,
      rhythmScore: 91,
      overallScore: 90,
      aiFeedbackSummary: "Warm resonance with steady taal.",
      audioEffectsSummary: "Echo 25% · Reverb 45%",
      likesCount: 0,
      commentsCount: 0,
      sharesCount: 0,
      visibility: "public",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject @DocumentId `id` key in payload
  await assertFails(
    aliceDb.collection("recordings").doc("rec_bad").set({
      id: "rec_bad",
      userId: ALICE_UID,
      artistDisplayName: "Aarav Sharma",
      songId: "song_kesar",
      songTitle: "Kesar Saanjh",
      language: "Hindi",
      mode: "solo",
      overallScore: 80,
      visibility: "public",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Aligned query succeeds; unfiltered query fails
  await assertSucceeds(bobDb.collection("recordings").where("visibility", "==", "public").get());
  await assertFails(bobDb.collection("recordings").get());

  // Bob can like but cannot change caption
  await assertSucceeds(
    bobDb.collection("recordings").doc("rec_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("recordings").doc("rec_1").update({
      caption: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Live rooms lifecycle and terminal ended state locking", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("liveRooms").doc("room_1").set({
      hostId: ALICE_UID,
      hostName: "Aarav",
      title: "Friday Sufi Mehfil",
      language: "Hindi",
      theme: "Unplugged Acoustics",
      roomVisibility: "public",
      roomType: "mehfil",
      status: "live",
      listenersCount: 1,
      giftsTotalCoins: 0,
      seatsSummary: ["Aarav"],
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(bobDb.collection("liveRooms").where("roomVisibility", "==", "public").get());
  await assertFails(bobDb.collection("liveRooms").get());

  await assertSucceeds(
    aliceDb.collection("liveRooms").doc("room_1").update({
      status: "ended",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ended room locked for non-admins
  await assertFails(
    bobDb.collection("liveRooms").doc("room_1").update({
      listenersCount: 2,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Admin email spoofing blocked; verified admin allowed on catalog", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const past = new Date(Date.now() - 2000);

  const songPayload = {
    title: "Monsoon Thumri",
    artist: "Swar Originals",
    language: "Hindi",
    category: "Classical",
    durationSec: 180,
    licenseStatus: "original_demo",
    status: "active",
    createdAt: past,
    updatedAt: past,
  };

  await assertFails(spoofDb.collection("catalogSongs").doc("song_1").set(songPayload));
  await assertSucceeds(adminDb.collection("catalogSongs").doc("song_1").set(songPayload));
});
