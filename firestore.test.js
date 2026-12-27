const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_couture_1";
const BOB_UID = "bob_guest_2";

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

test("Unauthenticated users cannot read or write any Virasat Atelier collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("moodboard").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("moodboard")
      .doc("look_1")
      .set({
        userId: ALICE_UID,
        lookRefId: "look_1",
        title: "Unauthorized Look",
        aesthetic: "Royal Rajasthani",
        occasion: "Reception",
        roleFit: "Bride / Groom",
        fabricNote: "Velvet",
        savedAt: now,
      })
  );
});

test("Owner can create and partially update profile; ghost keys and future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      role: "Wedding Guest",
      occasion: "Sangeet",
      customEvent: "",
      bodyHeightPref: "Petite",
      skinUndertone: "Warm Golden",
      venueWeather: "Winter Evening Ballroom",
      comfortLevel: "Light Movement",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      occasion: "Cocktail Night",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost key
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutated createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      role: "Wedding Guest",
      occasion: "Haldi",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can manage moodboard looks; cross-user access and @DocumentId `id` fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("moodboard")
      .doc("look_banarasi_01")
      .set({
        userId: ALICE_UID,
        lookRefId: "look_banarasi_01",
        title: "Emerald Banarasi Palazzo",
        aesthetic: "Banarasi Heritage",
        occasion: "Sangeet",
        roleFit: "Wedding Guest",
        fabricNote: "Katan Silk Brocade",
        imageKey: "banarasi",
        stylingHook: "Polki drops and potli clutch",
        paletteHexes: ["#14453D", "#C5A059"],
        savedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("moodboard").get()
  );

  // Reject Bob reading or deleting Alice's moodboard
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("moodboard")
      .doc("look_banarasi_01")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("moodboard").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("moodboard")
      .doc("look_banarasi_01")
      .delete()
  );

  // Reject extra `id` field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("moodboard")
      .doc("look_bad")
      .set({
        id: "look_bad",
        userId: ALICE_UID,
        lookRefId: "look_bad",
        title: "Bad Look",
        aesthetic: "Pastel Minimalist",
        occasion: "Haldi",
        roleFit: "Guest",
        fabricNote: "Organza",
        savedAt: now,
      })
  );
});

test("Owner can save couture sessions and bilingual tech-packs; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sessions")
      .doc("sess_1")
      .set({
        userId: ALICE_UID,
        sessionTitle: "Friend Sangeet Cape Set",
        role: "Wedding Guest",
        occasion: "Sangeet",
        briefText: "Classy Indo-western chahiye, full sleeves rakhna",
        referenceLink: "https://instagram.com/reel/example",
        extractionNote: "Neckline and ivory palette",
        remixedLookTitle: "Ivory Champagne Cape",
        selectedConceptTitle: "Royal Ivory Draped Cape Set",
        selectedConceptSummary: "Structured cape over draped dhoti skirt.",
        coachNotes: "Balances evening lighting cleanly.",
        tweakSummary: "Full sleeves, light embroidery",
        neckline: "Sweetheart",
        sleeveStyle: "Full Sheer Embroidered",
        lengthSpec: "Hip Length",
        gheraVolume: "Sleek Draped",
        embroideryDensity: "Medium",
        borderWidth: "Narrow 1.5 in",
        colorShade: "Warm Champagne Ivory",
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tech_packs")
      .doc("pack_1")
      .set({
        userId: ALICE_UID,
        title: "Royal Ivory Draped Cape Tech-Pack",
        role: "Wedding Guest",
        occasion: "Sangeet",
        silhouette: "Indo-Western Cape Set",
        colorPaletteLabel: "Ivory & Antique Gold",
        paletteHexes: ["#F8F4EC", "#C5A059", "#4A0E22"],
        tweakSummary: "Full sleeves, sweetheart neck",
        coachNotes: "Breathable georgette with subtle zari.",
        fabricMeterage: ["Outer Cape: 2.5m Organza", "Lining (Aster): 3.0m Shantoon"],
        embroideryMap: ["Neckline: Resham + Zardozi", "Cuffs: Antique Gold Beading"],
        stylingChecklist: ["Pearl drop earrings", "Low champagne heels"],
        englishInstructions: "Cut structured princess-line cape with concealed hook closure.",
        hindiInstructions: "Princess-line cape ki cutting karein aur andar invisible hook lagayein.",
        createdAt: now,
        updatedAt: now,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tech_packs").get()
  );

  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("tech_packs")
      .doc("pack_1")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sessions").get()
  );
});
