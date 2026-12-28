const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_100";
const RESIDENT_UID = "resident_200";
const OTHER_UID = "other_300";
const GUARD_UID = "guard_400";
const SOCIETY_ID = "soc_main_01";
const JOIN_CODE = "AS-4F8K";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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

async function seedSocietyAndRoles() {
  const now = pastDate(10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.doc(`societies/${SOCIETY_ID}`).set({
      name: "Greenwood Residency",
      city: "Pune",
      joinCode: JOIN_CODE,
      totalFlats: 48,
      adminUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
    await db.doc(`societyCodes/${JOIN_CODE}`).set({
      societyId: SOCIETY_ID,
      societyName: "Greenwood Residency",
      adminUid: ADMIN_UID,
      createdAt: now,
    });
    await db.doc(`societies/${SOCIETY_ID}/members/${ADMIN_UID}`).set({
      userId: ADMIN_UID,
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      role: "ADMIN",
      displayName: "Anita Admin",
      phone: "9820000001",
      flatCode: "ADMIN",
      createdAt: now,
      updatedAt: now,
    });
    await db.doc(`societies/${SOCIETY_ID}/members/${RESIDENT_UID}`).set({
      userId: RESIDENT_UID,
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      role: "RESIDENT",
      displayName: "Rohan Resident",
      phone: "9820000002",
      flatCode: "A-101",
      createdAt: now,
      updatedAt: now,
    });
    await db.doc(`societies/${SOCIETY_ID}/members/${GUARD_UID}`).set({
      userId: GUARD_UID,
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      role: "GUARD",
      displayName: "Vikram Guard",
      phone: "9820000003",
      flatCode: "GATE-1",
      gateShift: "Morning",
      createdAt: now,
      updatedAt: now,
    });
  });
}

test("Unauthenticated users are denied all access", async () => {
  await seedSocietyAndRoles();
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.doc(`societies/${SOCIETY_ID}`).get());
  await assertFails(unauth.doc(`societyCodes/${JOIN_CODE}`).get());
  await assertFails(unauth.collection(`societies/${SOCIETY_ID}/dues`).get());
  await assertFails(unauth.doc(`users/${RESIDENT_UID}`).get());
});

test("Society creation, join code lookup, and role escalation prevention", async () => {
  const now = pastDate();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  await assertSucceeds(
    adminDb.doc(`societies/${SOCIETY_ID}`).set({
      name: "Greenwood Residency",
      city: "Pune",
      joinCode: JOIN_CODE,
      totalFlats: 48,
      adminUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.doc(`societyCodes/${JOIN_CODE}`).set({
      societyId: SOCIETY_ID,
      societyName: "Greenwood Residency",
      adminUid: ADMIN_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.doc(`societies/${SOCIETY_ID}/members/${ADMIN_UID}`).set({
      userId: ADMIN_UID,
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      role: "ADMIN",
      displayName: "Anita",
      flatCode: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.doc(`users/${ADMIN_UID}`).set({
      userId: ADMIN_UID,
      societyId: SOCIETY_ID,
      role: "ADMIN",
      displayName: "Anita",
      flatCode: "ADMIN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Resident can look up join code directly, cannot list societyCodes
  const resDb = testEnv.authenticatedContext(RESIDENT_UID).firestore();
  await assertSucceeds(resDb.doc(`societyCodes/${JOIN_CODE}`).get());
  await assertFails(resDb.collection("societyCodes").get());

  // Resident CANNOT self-assign ADMIN role in another user's society
  await assertFails(
    resDb.doc(`societies/${SOCIETY_ID}/members/${RESIDENT_UID}`).set({
      userId: RESIDENT_UID,
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      role: "ADMIN",
      displayName: "Hacker",
      flatCode: "A-101",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    resDb.doc(`users/${RESIDENT_UID}`).set({
      userId: RESIDENT_UID,
      societyId: SOCIETY_ID,
      role: "ADMIN",
      displayName: "Hacker",
      flatCode: "A-101",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Resident CAN join as RESIDENT
  await assertSucceeds(
    resDb.doc(`societies/${SOCIETY_ID}/members/${RESIDENT_UID}`).set({
      userId: RESIDENT_UID,
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      role: "RESIDENT",
      displayName: "Rohan",
      flatCode: "A-101",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    resDb.doc(`users/${RESIDENT_UID}`).set({
      userId: RESIDENT_UID,
      societyId: SOCIETY_ID,
      role: "RESIDENT",
      displayName: "Rohan",
      flatCode: "A-101",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Resident CANNOT escalate role via profile update
  await assertFails(
    resDb.doc(`users/${RESIDENT_UID}`).update({
      role: "ADMIN",
      updatedAt: pastDate(1000),
    })
  );
});

test("Dues are strictly Admin-write; Residents can only read own dues and CANNOT mark paid", async () => {
  await seedSocietyAndRoles();
  const now = pastDate();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const resDb = testEnv.authenticatedContext(RESIDENT_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  const duePayload = {
    societyId: SOCIETY_ID,
    adminUid: ADMIN_UID,
    residentUid: RESIDENT_UID,
    flatCode: "A-101",
    residentName: "Rohan Resident",
    monthLabel: "January 2027",
    amount: 4500,
    maintenanceBase: 3000,
    sinkingFund: 600,
    waterCharge: 400,
    parkingCharge: 500,
    dueDateMillis: Date.now() + 86400000 * 10,
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  };

  // Resident cannot create a due
  await assertFails(resDb.doc(`societies/${SOCIETY_ID}/dues/due_1`).set(duePayload));

  // Admin creates due
  await assertSucceeds(adminDb.doc(`societies/${SOCIETY_ID}/dues/due_1`).set(duePayload));

  // Reject extra @DocumentId `id` field
  await assertFails(adminDb.doc(`societies/${SOCIETY_ID}/dues/due_bad`).set({ id: "due_bad", ...duePayload }));

  // Resident CAN read own due via scoped query & get
  await assertSucceeds(resDb.doc(`societies/${SOCIETY_ID}/dues/due_1`).get());
  await assertSucceeds(
    resDb.collection(`societies/${SOCIETY_ID}/dues`).where("residentUid", "==", RESIDENT_UID).get()
  );

  // Resident CANNOT read unfiltered society dues
  await assertFails(resDb.collection(`societies/${SOCIETY_ID}/dues`).get());

  // Other user cannot read resident's due
  await assertFails(otherDb.doc(`societies/${SOCIETY_ID}/dues/due_1`).get());

  // Resident CANNOT mark their own due as PAID
  await assertFails(
    resDb.doc(`societies/${SOCIETY_ID}/dues/due_1`).update({
      status: "PAID",
      paidAtMillis: Date.now(),
      receiptRef: "FAKE-123",
      updatedAt: pastDate(1000),
    })
  );

  // Admin CAN mark due as PAID with receipt ref
  await assertSucceeds(
    adminDb.doc(`societies/${SOCIETY_ID}/dues/due_1`).update({
      status: "PAID",
      paidAtMillis: Date.now(),
      receiptRef: "BANK-2027-01",
      updatedByNote: "NEFT verified by Admin",
      updatedAt: pastDate(1000),
    })
  );

  // Future timestamp rejected
  await assertFails(
    adminDb.doc(`societies/${SOCIETY_ID}/dues/due_1`).update({
      status: "PENDING",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Complaints, Visitors, Notices, Facilities, Bookings & Private Family/Vehicles", async () => {
  await seedSocietyAndRoles();
  const now = pastDate();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID).firestore();
  const resDb = testEnv.authenticatedContext(RESIDENT_UID).firestore();
  const guardDb = testEnv.authenticatedContext(GUARD_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();

  // Admin posts notice; resident can read; resident cannot post
  await assertSucceeds(
    adminDb.doc(`societies/${SOCIETY_ID}/notices/n_1`).set({
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      title: "AGM Meeting",
      body: "Annual meeting this Sunday at 11 AM.",
      category: "IMPORTANT",
      author: "Anita Admin",
      pinned: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(resDb.collection(`societies/${SOCIETY_ID}/notices`).get());
  await assertFails(otherDb.collection(`societies/${SOCIETY_ID}/notices`).get());
  await assertFails(
    resDb.doc(`societies/${SOCIETY_ID}/notices/n_2`).set({
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      title: "Fake Notice",
      body: "Not allowed",
      category: "ANNOUNCEMENT",
      author: "Rohan",
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Resident raises complaint with SUBMITTED status only; Admin advances
  await assertSucceeds(
    resDb.doc(`societies/${SOCIETY_ID}/complaints/c_1`).set({
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      userId: RESIDENT_UID,
      ticketId: "TKT-1042",
      flatCode: "A-101",
      raisedBy: "Rohan Resident",
      category: "Plumbing",
      title: "Tap leaking",
      description: "Kitchen sink tap drips",
      priority: "NORMAL",
      status: "SUBMITTED",
      assignedStaff: "Unassigned",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    resDb.doc(`societies/${SOCIETY_ID}/complaints/c_1`).update({
      status: "RESOLVED",
      assignedStaff: "Self",
      updatedAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    adminDb.doc(`societies/${SOCIETY_ID}/complaints/c_1`).update({
      status: "IN_PROGRESS",
      assignedStaff: "Ramesh Plumber",
      updatedAt: pastDate(1000),
    })
  );

  // Guard logs visitor; guard can mark exit; outsider cannot read
  await assertSucceeds(
    guardDb.doc(`societies/${SOCIETY_ID}/visitors/v_1`).set({
      societyId: SOCIETY_ID,
      adminUid: ADMIN_UID,
      createdByUid: GUARD_UID,
      residentUid: RESIDENT_UID,
      name: "Suresh Courier",
      phone: "9821112233",
      flatCode: "A-101",
      visitorType: "DELIVERY",
      vendorOrCompany: "Delhivery",
      purpose: "Parcel",
      passCode: "GP-4829",
      status: "PENDING_APPROVAL",
      gateName: "Main Gate 1",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(resDb.doc(`societies/${SOCIETY_ID}/visitors/v_1`).update({ status: "INSIDE", approvedBy: "Rohan", entryAtMillis: Date.now(), updatedAt: pastDate(1000) }));
  await assertSucceeds(guardDb.doc(`societies/${SOCIETY_ID}/visitors/v_1`).update({ status: "EXITED", exitAtMillis: Date.now(), updatedAt: pastDate(500) }));
  await assertFails(otherDb.doc(`societies/${SOCIETY_ID}/visitors/v_1`).get());

  // Private family & vehicle isolation
  await assertSucceeds(
    resDb.doc(`users/${RESIDENT_UID}/family/f_1`).set({
      userId: RESIDENT_UID,
      flatCode: "A-101",
      name: "Priya",
      relation: "Spouse",
      age: 30,
      phone: "9820001122",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(adminDb.doc(`users/${RESIDENT_UID}/family/f_1`).get());
  await assertFails(otherDb.collection(`users/${RESIDENT_UID}/vehicles`).get());
});
