const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ugashop_1";
const BOB_UID = "bob_ugashop_2";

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

function buildListingPayload(sellerId, overrides = {}) {
  const now = new Date(Date.now() - 2000);
  return {
    sellerId,
    title: "Samsung Galaxy A15 5G (128GB)",
    compareKey: "samsung-a15",
    category: "Phones",
    priceUgx: 520000,
    condition: "New",
    description: "Sealed Samsung A15 with warranty.",
    shopName: "TechHub UG",
    verifiedShop: true,
    shopSalesCount: 340,
    locationArea: "Kikuubo",
    city: "Kampala",
    latitude: 0.3133,
    longitude: 32.5815,
    rating: 4.8,
    shopContact: "256772410885",
    imageUrls: ["https://images.unsplash.com/photo-1610945415295-d9bbf067e59c"],
    freeDelivery: true,
    marketStatus: "ACTIVE",
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Unauthenticated user: cannot read or write listings, likes, or notifications", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("listings").where("marketStatus", "==", "ACTIVE").get());
  await assertFails(unauthDb.collection("listings").doc("item_1").set(buildListingPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("likes").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notifications").get());
});

test("Authenticated user: filtered active listing queries succeed; unfiltered scan fails", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("listings").doc("kampala_phone").set(buildListingPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Matches Kotlin query: .whereEqualTo("marketStatus", "ACTIVE").whereEqualTo("city", "Kampala")
  await assertSucceeds(
    aliceDb.collection("listings")
      .where("marketStatus", "==", "ACTIVE")
      .where("city", "==", "Kampala")
      .get()
  );

  // Unfiltered query must fail
  await assertFails(aliceDb.collection("listings").get());
});

test("Listings: owner create, partial update succeed; ghost field, @DocumentId id, and cross-user edit fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_1").set(buildListingPayload(ALICE_UID))
  );

  // Partial price update succeeds
  await assertSucceeds(
    aliceDb.collection("listings").doc("listing_1").update({
      priceUgx: 495000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Shadow update with ghost field must fail
  await assertFails(
    aliceDb.collection("listings").doc("listing_2").set({
      ...buildListingPayload(ALICE_UID),
      isVerified: true,
    })
  );

  // Including @DocumentId `id` inside payload must fail
  await assertFails(
    aliceDb.collection("listings").doc("listing_3").set({
      id: "listing_3",
      ...buildListingPayload(ALICE_UID),
    })
  );

  // Non-owner Bob cannot edit or delete Alice's listing
  await assertFails(
    bobDb.collection("listings").doc("listing_1").update({
      priceUgx: 1000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("listings").doc("listing_1").delete());
});

test("Owner-only likes & arrival notifications: cross-user isolation enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("likes").doc("p_a15_kikuubo").set({
      productId: "p_a15_kikuubo",
      title: "Samsung Galaxy A15 5G (128GB)",
      compareKey: "samsung-a15",
      category: "Phones",
      priceUgx: 520000,
      shopName: "TechHub UG",
      locationArea: "Rubirizi",
      city: "Rubirizi",
      imageUrl: "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c",
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      title: "Liked item nearby in Kampala!",
      body: "Samsung Galaxy A15 is at TechHub UG (Kikuubo, 0.8 km away) for UGX 520,000.",
      originCity: "Rubirizi",
      arrivedCity: "Kampala",
      nearbyArea: "Kikuubo",
      matchedProductId: "p_a15_kikuubo",
      matchedCategory: "Phones",
      distanceKm: 0.8,
      imageUrl: "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c",
      read: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or write Alice's likes or notifications
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("likes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({
      read: true,
      updatedAt: now,
    })
  );
});

test("Email spoofing test: unverified admin email cannot modify another seller's verifiedShop", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("listings").doc("alice_item").set(buildListingPayload(ALICE_UID));
  });

  const spoofedDb = testEnv.authenticatedContext(BOB_UID, {
    email: "januariobillgates@gmail.com",
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofedDb.collection("listings").doc("alice_item").update({
      verifiedShop: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
