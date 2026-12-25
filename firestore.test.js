const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_001";
const BOB_UID = "bob_uid_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

function makeProfilePayload(uid, overrides = {}) {
  const now = pastDate(5000);
  return {
    userId: uid,
    displayName: "Viki Member",
    email: "member@example.com",
    photoUrl: "https://vikis-media-house-2cf.pages.dev/brand/vikis-emblem-clean.png",
    membershipStatus: "FREE",
    prefTvAlerts: true,
    prefNewsAlerts: true,
    prefRadioAlerts: true,
    prefMembershipAlerts: true,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(makeProfilePayload(ALICE_UID)));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("follows").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("enquiries").get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("notifications").get());
});

test("Owner can create profile, start trial once, send payment enquiry, and cannot forge PAID status", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Create profile strictly starting as FREE (no `id` field, no forged PAID)
  await assertFails(profileRef.set(makeProfilePayload(ALICE_UID, { membershipStatus: "PAID" })));
  await assertFails(profileRef.set(makeProfilePayload(ALICE_UID, { membershipStatus: "TRIAL_ACTIVE" })));
  await assertFails(profileRef.set(makeProfilePayload(ALICE_UID, { id: ALICE_UID })));
  await assertFails(profileRef.set(makeProfilePayload(ALICE_UID, { role: "admin" })));
  await assertFails(profileRef.set(makeProfilePayload(ALICE_UID, { photoUrl: "http://insecure.example/a.png" })));
  await assertSucceeds(profileRef.set(makeProfilePayload(ALICE_UID, { prefSportsAlerts: true })));

  // Update alert prefs and profile settings (bio, homeRegion, prefSportsAlerts)
  await assertSucceeds(
    profileRef.update({
      prefTvAlerts: false,
      prefSportsAlerts: false,
      bio: "Abia news and Premier League fan.",
      homeRegion: "Umuahia, Abia State",
      updatedAt: pastDate(1000),
    })
  );

  // Reject insecure HTTP photoUrl update
  await assertFails(
    profileRef.update({
      photoUrl: "http://insecure.example/avatar.jpg",
      updatedAt: pastDate(1000),
    })
  );

  // Start 1-month free trial once
  await assertSucceeds(
    profileRef.update({
      membershipStatus: "TRIAL_ACTIVE",
      trialStartedAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Cannot mutate createdAt or forge PAID status
  await assertFails(
    profileRef.update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    profileRef.update({
      membershipStatus: "PAID",
      updatedAt: pastDate(100),
    })
  );

  // Mark payment enquiry sent (still unconfirmed!)
  await assertSucceeds(
    profileRef.update({
      membershipStatus: "PAYMENT_ENQUIRY_SENT",
      updatedAt: pastDate(500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    profileRef.update({
      prefNewsAlerts: false,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user access to profile and subcollections is strictly denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeProfilePayload(ALICE_UID)));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hijack", updatedAt: pastDate(500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("follows").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("enquiries").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertFails(aliceDb.collection("users").get());
});

test("Bookmarks, follows, enquiries, and notifications align with Kotlin payloads and rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(4000);

  // Bookmarks list works even when empty; SPORTS mediaType supported
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());

  const bmRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("match_npfl_01");
  await assertSucceeds(
    bmRef.set({
      userId: ALICE_UID,
      mediaId: "match_npfl_01",
      mediaType: "SPORTS",
      title: "Enyimba vs Rangers",
      subtitle: "NPFL • Aba",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    bmRef.update({
      mediaId: "other_id",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    bmRef.update({
      subtitle: "Updated subtitle",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(bmRef.delete());

  // Follows subcollection CRUD and validation
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("follows").get());
  const followRef = aliceDb.collection("users").doc(ALICE_UID).collection("follows").doc("team_enyimba");
  await assertFails(
    followRef.set({
      userId: ALICE_UID,
      targetId: "team_enyimba",
      targetType: "CLUB",
      sport: "FOOTBALL",
      name: "Enyimba FC",
      subtitle: "NPFL",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    followRef.set({
      userId: ALICE_UID,
      targetId: "team_enyimba",
      targetType: "TEAM",
      sport: "FOOTBALL",
      name: "Enyimba FC",
      subtitle: "NPFL",
      logoUrl: "http://insecure.example/logo.png",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    followRef.set({
      userId: ALICE_UID,
      targetId: "team_enyimba",
      targetType: "TEAM",
      sport: "FOOTBALL",
      name: "Enyimba FC",
      subtitle: "NPFL • Aba",
      logoUrl: "https://a.espncdn.com/i/teamlogos/soccer/500/enyimba.png",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    followRef.update({
      sport: "BASKETBALL",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    followRef.update({
      subtitle: "NPFL • 9x Champions",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(followRef.delete());

  // Enquiries cannot forge CONFIRMED status
  const enqRef = aliceDb.collection("users").doc(ALICE_UID).collection("enquiries").doc("enq_001");
  await assertFails(
    enqRef.set({
      userId: ALICE_UID,
      category: "MEMBERSHIP_PAYMENT",
      title: "Monthly Plan",
      details: "Trying to confirm payment",
      status: "CONFIRMED",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    enqRef.set({
      userId: ALICE_UID,
      category: "MEMBERSHIP_PAYMENT",
      title: "Monthly Membership Enquiry",
      details: "Requesting bank transfer details for NGN 2,000/month.",
      contactPhone: "+2349017134610",
      status: "SUBMITTED_PENDING_REVIEW",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("enquiries").get());

  // Job application and Don FM 103.7 / Ikoro 93.3 FM radio advert enquiries
  const jobRef = aliceDb.collection("users").doc(ALICE_UID).collection("enquiries").doc("job_001");
  await assertSucceeds(
    jobRef.set({
      userId: ALICE_UID,
      category: "JOB_APPLICATION",
      title: "Job: Field News Reporter",
      details: "Applicant: Chinedu Okafor\nRole: Field News Reporter (Umuahia)",
      contactPhone: "+2348012345678",
      status: "SUBMITTED_PENDING_REVIEW",
      createdAt: created,
      updatedAt: created,
    })
  );
  const donFmRef = aliceDb.collection("users").doc(ALICE_UID).collection("enquiries").doc("rad_don_001");
  await assertSucceeds(
    donFmRef.set({
      userId: ALICE_UID,
      category: "RADIO_ADVERT_DONFM",
      title: "Don FM 103.7: Ariaria Shoe Brand",
      details: "Station: Don FM 103.7\nPackage: 30-Second Commercial Jingle Slot",
      status: "SUBMITTED_PENDING_REVIEW",
      createdAt: created,
      updatedAt: created,
    })
  );
  const ikoroRef = aliceDb.collection("users").doc(ALICE_UID).collection("enquiries").doc("rad_ikoro_001");
  await assertSucceeds(
    ikoroRef.set({
      userId: ALICE_UID,
      category: "RADIO_ADVERT_IKORO",
      title: "Ikoro 93.3 FM: Town Union Notice",
      details: "Station: Ikoro 93.3 FM\nPackage: Igbo Language Broadcast",
      status: "SUBMITTED_PENDING_REVIEW",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(
    ikoroRef.set({
      userId: ALICE_UID,
      category: "RADIO_ADVERT_IKORO",
      title: "Forged Approval",
      details: "Trying to self-confirm radio slot",
      status: "CONFIRMED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Notifications create, mark read, list; SPORTS category supported
  const notifRef = aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("sports_001");
  await assertSucceeds(
    notifRef.set({
      userId: ALICE_UID,
      title: "Matchday Update",
      body: "NPFL and NBA live scores are now updating.",
      category: "SPORTS",
      read: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    notifRef.update({
      read: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    notifRef.update({
      title: "Spoofed",
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get());
});
