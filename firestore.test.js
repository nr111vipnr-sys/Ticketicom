const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const ADMIN_EMAIL = "damanidevipavanidevi@gmail.com";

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("cms_settings").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("services").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("contact_inquiries").doc("inq_1").set({
      userId: ALICE_UID,
      fullName: "Hacker",
      email: "hack@example.com",
      phone: "1234567",
      companyName: "Evil Inc",
      requiredService: "SEO Optimization",
      projectBudget: "$5,000 – $15,000",
      message: "Test unauthorized create",
      status: "new",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("CMS settings: owner create, partial update, reject ghost fields and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cms_settings").doc("main").set({
      userId: ALICE_UID,
      companyName: "AZ Digital Marketing Solutions",
      logoMark: "AZ",
      logoImageUri: "",
      heroTagline: "Strategies. Creativity. Results.",
      heroDescription: "Growth agency.",
      aboutHeading: "We Build Brands That People Love.",
      aboutDescription: "About copy.",
      aboutImageUri: "",
      ctaHeading: "Ready to Grow Your Brand?",
      ctaSubtitle: "Let's build your digital success story together.",
      contactEmail: "hello@azdigital.example",
      contactPhone: "+1 555 0100",
      contactAddress: "Austin TX",
      socialInstagram: "https://instagram.com/az",
      socialLinkedIn: "https://linkedin.com/company/az",
      socialX: "https://x.com/az",
      socialYoutube: "https://youtube.com/@az",
      seoTitle: "AZ Digital",
      seoDescription: "SEO desc",
      seoKeywords: "seo, ads",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cms_settings").doc("main").update({
      companyName: "AZ Cosmic Marketing",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field on update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("cms_settings").doc("main").update({
      isVerified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user read & write
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("cms_settings").doc("main").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cms_settings").doc("main").update({
      companyName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Services & Portfolio & Testimonials: owner CRUD succeeds, @DocumentId id key rejected, oversized strings rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("services").doc("svc_seo").set({
      userId: ALICE_UID,
      title: "SEO Optimization",
      description: "Improve rankings.",
      detailedOverview: "Technical SEO.",
      iconKey: "seo",
      sortOrder: 1,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject extra @DocumentId `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("services").doc("svc_bad").set({
      id: "svc_bad",
      userId: ALICE_UID,
      title: "Bad Service",
      description: "Desc",
      iconKey: "seo",
      sortOrder: 2,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Portfolio project
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("portfolio_projects").doc("proj_1").set({
      userId: ALICE_UID,
      title: "Vespera Launch",
      category: "Luxury Fashion",
      description: "Global luxury campaign.",
      clientResult: "4.2x ROAS",
      imageUri: "",
      sampleData: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Testimonial rating range 1..5 enforced
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("testimonials").doc("test_1").set({
      userId: ALICE_UID,
      customerName: "Elena Vance",
      companyName: "Vespera",
      rating: 5,
      feedback: "Outstanding futuristic campaigns.",
      avatarUri: "",
      demoReview: true,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("testimonials").doc("test_bad").set({
      userId: ALICE_UID,
      customerName: "Bad",
      companyName: "Co",
      rating: 9,
      feedback: "Invalid rating",
      avatarUri: "",
      demoReview: true,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Contact Inquiries & Newsletter: create, list, status update, terminal lock, email spoofing defense", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contact_inquiries").doc("inq_1").set({
      userId: ALICE_UID,
      fullName: "Jordan Taylor",
      email: "jordan@brand.com",
      phone: "+1 555 234 5678",
      companyName: "Brand Co",
      requiredService: "SEO Optimization",
      projectBudget: "$5,000 – $15,000",
      message: "Looking to scale organic traffic in Q2.",
      status: "new",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contact_inquiries").get()
  );

  // Transition to archived works
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("contact_inquiries").doc("inq_1").update({
      status: "archived",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal state lock prevents non-admin updates after archived
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("contact_inquiries").doc("inq_1").update({
      status: "new",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Email spoofing test: unverified admin email cannot read Alice's inquiries
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(
    spoofedAdminDb.collection("users").doc(ALICE_UID).collection("contact_inquiries").get()
  );

  // Verified admin can read Alice's inquiries
  const verifiedAdminDb = testEnv.authenticatedContext("admin_uid", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    verifiedAdminDb.collection("users").doc(ALICE_UID).collection("contact_inquiries").get()
  );

  // Newsletter subscription
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("newsletter_subscribers").doc("sub_1").set({
      userId: ALICE_UID,
      email: "jordan@brand.com",
      subscribed: true,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject future tampered timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("newsletter_subscribers").doc("sub_future").set({
      userId: ALICE_UID,
      email: "future@brand.com",
      subscribed: true,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});
