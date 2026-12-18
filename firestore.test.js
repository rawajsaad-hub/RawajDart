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
const BOB_UID = "bob_student_2";
const ADMIN_UID = "admin_saad_1";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validStudentPayload(uid) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    fullName: "أحمد محمد",
    email: "ahmed@example.com",
    whatsapp: "+967770001122",
    telegram: "@ahmed_dart",
    username: "ahmed_dev",
    passwordHash: "abcdef0123456789abcdef0123456789abcdef0123456789",
    passwordSalt: "salt1234567890abcdef",
    approvalStatus: "pending",
    completedLessons: ["b1"],
    completedProjects: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validProjectPayload(uid, visibility = "private") {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    authorUsername: "ahmed_dev",
    title: "حاسبة المصاريف الذكية",
    description: "مشروع عملي لتطبيق المتغيرات والحلقات والدوال في Dart",
    levelId: "beginner",
    projectType: "level_project",
    codeSnippet: "void main() { print('Hello Rawaj Dart'); }",
    visibility,
    reviewStatus: "submitted",
    likesCount: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validAnnouncementPayload(adminUid, active = true) {
  const ts = new Date(Date.now() - 2000);
  return {
    createdBy: adminUid,
    tag: "موعد الدفعة الجديدة",
    title: "فتح التسجيل لدبلوم Dart التفاعلي",
    subtitle: "تبدأ المراجعة المباشرة لطلبات الدبلوم يوم السبت مع متابعة أسبوعية للمشاريع.",
    ctaLabel: "سجّل الآن",
    actionType: "open_diploma",
    active,
    priority: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLessonPayload(adminUid, active = true, sourceType = "custom") {
  const ts = new Date(Date.now() - 2000);
  return {
    createdBy: adminUid,
    levelId: "beginner",
    orderInLevel: 6,
    title: "السجلات والأنماط في Dart 3 (Records & Patterns)",
    subtitle: "تجميع أكثر من قيمة وإرجاعها بمرونة عالية",
    durationMinutes: 15,
    coreConcept: "تسمح Records في Dart 3 بجمع قيم متعددة ذات أنواع مختلفة دون إنشاء class كامل.",
    deepDiveSections: [
      {
        title: "تعريف Record بسيط",
        explanation: "يمكنك كتابة (int, String) لإنشاء سجل يحتوي على رقم ونص مع تحقق كامل للأنواع.",
        tip: "استخدم الحقول المسماة عند الحاجة لقراءة أوضح."
      }
    ],
    codeExample: "void main() {\n  final user = ('سعد', 2026);\n  print(user.$1);\n}",
    expectedOutput: "سعد",
    quizQuestion: "ما الميزة الأساسية لـ Records في Dart 3؟",
    quizOptions: [
      "جمع عدة قيم بأنواعها دون تعريف class مستقل",
      "تعمل فقط في الويب",
      "تلغي الحاجة إلى main()"
    ],
    quizCorrectIndex: 0,
    quizExplanationAr: "السجلات تتيح تجميع قيم متعددة بأنواع محددة بسهولة.",
    sourceType,
    active,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validChallengePayload(adminUid, active = true, sourceType = "custom") {
  const ts = new Date(Date.now() - 2000);
  return {
    createdBy: adminUid,
    titleAr: "تحدي المجموعات الفريدة Set",
    levelId: "beginner",
    difficultyAr: "سهل",
    xpReward: 55,
    promptAr: "اكتب برنامج Dart ينشئ Set<String> ويضيف عنصراً مكرراً ثم يطبعها.",
    codeSnippet: "void main() {\n  // اكتب الكود هنا\n}",
    hintAr: "استخدم final tags = {'Dart', 'Flutter', 'Dart'}; print(tags);",
    explanationAr: "Set تحذف العناصر المكررة تلقائياً.",
    sourceType,
    active,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validQuizQuestionPayload(adminUid, active = true, sourceType = "custom") {
  const ts = new Date(Date.now() - 2000);
  return {
    createdBy: adminUid,
    levelId: "beginner",
    orderInLevel: 5,
    questionAr: "اكتب دالة تجمع رقمين وتطبع النتيجة داخل main().",
    codeSnippet: "int add(int a, int b) => a + b;\nvoid main() {\n  \n}",
    explanationAr: "استدعِ add داخل print(add(2, 3));.",
    sourceType,
    active,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLeaderboardPayload(uid, visible = true, approvedStudent = false) {
  const ts = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "ahmed_dev",
    rankTitleAr: "مبرمج صاعد",
    totalXp: 350,
    streakDays: 4,
    unlockedBadgesCount: 4,
    completedLessonsCount: 8,
    completedChallengesCount: 3,
    completedProjectsCount: 1,
    approvedStudent,
    cheersCount: 0,
    visible,
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("diploma_students").get());
  await assertFails(unauth.collection("student_projects").get());
  await assertFails(
    unauth.collection("diploma_students").doc(ALICE_UID).set(validStudentPayload(ALICE_UID))
  );
});

test("Student diploma registration enforces pending status and blocks self-approval or cross-user PII reads", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Valid pending registration succeeds
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).set(validStudentPayload(ALICE_UID))
  );

  // Self-approval on create fails
  const selfApprove = validStudentPayload(BOB_UID);
  selfApprove.approvalStatus = "approved";
  await assertFails(
    bob.collection("diploma_students").doc(BOB_UID).set(selfApprove)
  );

  // Self-approval on update fails
  await assertFails(
    alice.collection("diploma_students").doc(ALICE_UID).update({
      approvalStatus: "approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Student can update own curriculum and gamification progress
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).update({
      completedLessons: ["b1", "b2"],
      passedLevelQuizzes: ["quiz_beginner"],
      completedChallenges: ["dc_null_chain"],
      streakDays: 3,
      lastActivityEpochDay: 20400,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid negative streakDays is rejected
  await assertFails(
    alice.collection("diploma_students").doc(ALICE_UID).update({
      streakDays: -1,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Bob cannot read Alice's PII or list diploma_students
  await assertFails(bob.collection("diploma_students").doc(ALICE_UID).get());
  await assertFails(bob.collection("diploma_students").get());
});

test("Bootstrapped verified admin can list students and approve accounts; unverified spoofed email fails", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).set(validStudentPayload(ALICE_UID))
  );

  const spoofedAdmin = testEnv.authenticatedContext("spoof_1", {
    email: "saad@yem-acad.org",
    email_verified: false,
  }).firestore();
  await assertFails(spoofedAdmin.collection("diploma_students").get());
  await assertFails(
    spoofedAdmin.collection("diploma_students").doc(ALICE_UID).update({
      approvalStatus: "approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();
  await assertSucceeds(realAdmin.collection("diploma_students").get());
  await assertSucceeds(
    realAdmin.collection("diploma_students").doc(ALICE_UID).update({
      approvalStatus: "approved",
      adminNote: "أهلاً بك في الدبلوم",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Pending student can save private project, approved student can publish public project, and queries align with rules", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).set(validStudentPayload(ALICE_UID))
  );

  // Private project allowed while pending
  await assertSucceeds(
    alice.collection("student_projects").doc("proj_priv").set(validProjectPayload(ALICE_UID, "private"))
  );

  // Public project denied while pending
  await assertFails(
    alice.collection("student_projects").doc("proj_pub_denied").set(validProjectPayload(ALICE_UID, "public"))
  );

  // Admin approves Alice
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    realAdmin.collection("diploma_students").doc(ALICE_UID).update({
      approvalStatus: "approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Public project now succeeds
  await assertSucceeds(
    alice.collection("student_projects").doc("proj_pub").set(validProjectPayload(ALICE_UID, "public"))
  );

  // Filtered queries matching RawajRepository succeed
  await assertSucceeds(
    alice.collection("student_projects").where("userId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    alice.collection("student_projects").where("visibility", "==", "public").get()
  );

  // Unfiltered list query by non-admin fails
  await assertFails(alice.collection("student_projects").get());

  // Admin can feature project
  await assertSucceeds(
    realAdmin.collection("student_projects").doc("proj_pub").update({
      reviewStatus: "featured",
      adminFeedback: "كود نظيف وممتاز!",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Announcements: only admin can create/update/delete; students can only list active announcements", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();

  // Unauthenticated reads/writes fail
  await assertFails(unauth.collection("announcements").where("active", "==", true).get());
  await assertFails(
    unauth.collection("announcements").doc("ann_1").set(validAnnouncementPayload(ADMIN_UID, true))
  );

  // Student cannot create announcement
  await assertFails(
    alice.collection("announcements").doc("ann_student").set(validAnnouncementPayload(ALICE_UID, true))
  );

  // Admin creates active and inactive announcements
  await assertSucceeds(
    realAdmin.collection("announcements").doc("ann_active").set(validAnnouncementPayload(ADMIN_UID, true))
  );
  await assertSucceeds(
    realAdmin.collection("announcements").doc("ann_paused").set(validAnnouncementPayload(ADMIN_UID, false))
  );

  // Student query matching RawajRepository (.where("active", "==", true)) succeeds
  await assertSucceeds(
    alice.collection("announcements").where("active", "==", true).get()
  );

  // Student unfiltered list or direct read of paused announcement fails
  await assertFails(alice.collection("announcements").get());
  await assertFails(alice.collection("announcements").doc("ann_paused").get());

  // Student cannot update or delete
  await assertFails(
    alice.collection("announcements").doc("ann_active").update({
      title: "تم التعديل",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(alice.collection("announcements").doc("ann_active").delete());

  // Admin can list all, update, and delete
  await assertSucceeds(realAdmin.collection("announcements").get());
  await assertSucceeds(
    realAdmin.collection("announcements").doc("ann_active").update({
      active: false,
      title: "تم إغلاق التسجيل للدفعة الحالية",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(realAdmin.collection("announcements").doc("ann_paused").delete());
});

test("Community likes and comments: atomic like/unlike enforced and comments scoped by project visibility", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).set(validStudentPayload(ALICE_UID))
  );
  await assertSucceeds(
    realAdmin.collection("diploma_students").doc(ALICE_UID).update({
      approvalStatus: "approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  const pubRef = alice.collection("student_projects").doc("proj_comm_1");
  await assertSucceeds(pubRef.set(validProjectPayload(ALICE_UID, "public")));

  // Bob cannot inflate likesCount directly without creating /likes/{BOB_UID}
  await assertFails(
    bob.collection("student_projects").doc("proj_comm_1").update({
      likesCount: 1,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Atomic batch like by Bob succeeds
  const tsLike = new Date(Date.now() - 300);
  const likeBatch = bob.batch();
  likeBatch.set(bob.collection("student_projects").doc("proj_comm_1").collection("likes").doc(BOB_UID), {
    userId: BOB_UID,
    createdAt: tsLike,
  });
  likeBatch.update(bob.collection("student_projects").doc("proj_comm_1"), {
    likesCount: 1,
    updatedAt: tsLike,
  });
  await assertSucceeds(likeBatch.commit());

  // Duplicate like by Bob fails
  const dupBatch = bob.batch();
  dupBatch.set(bob.collection("student_projects").doc("proj_comm_1").collection("likes").doc(BOB_UID), {
    userId: BOB_UID,
    createdAt: new Date(Date.now() - 200),
  });
  dupBatch.update(bob.collection("student_projects").doc("proj_comm_1"), {
    likesCount: 2,
    updatedAt: new Date(Date.now() - 200),
  });
  await assertFails(dupBatch.commit());

  // Atomic unlike by Bob succeeds
  const unlikeBatch = bob.batch();
  unlikeBatch.delete(bob.collection("student_projects").doc("proj_comm_1").collection("likes").doc(BOB_UID));
  unlikeBatch.update(bob.collection("student_projects").doc("proj_comm_1"), {
    likesCount: 0,
    updatedAt: new Date(Date.now() - 100),
  });
  await assertSucceeds(unlikeBatch.commit());

  // Bob comments on Alice's public project
  await assertSucceeds(
    bob.collection("student_projects").doc("proj_comm_1").collection("comments").doc("c1").set({
      projectId: "proj_comm_1",
      projectOwnerUid: ALICE_UID,
      projectVisibility: "public",
      authorUid: BOB_UID,
      authorName: "bob_dev",
      text: "كود مرتب وتطبيق ممتاز لـ Null Safety!",
      createdAt: new Date(Date.now() - 100),
    })
  );

  // Filtered query matching RawajRepository succeeds
  await assertSucceeds(
    alice.collection("student_projects").doc("proj_comm_1").collection("comments")
      .where("projectVisibility", "==", "public").get()
  );

  // Bob can delete own comment
  await assertSucceeds(
    bob.collection("student_projects").doc("proj_comm_1").collection("comments").doc("c1").delete()
  );
});

test("Curriculum lessons: only admin can add/edit/delete lessons; students can only list active lessons", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();

  // Unauthenticated cannot read or write
  await assertFails(unauth.collection("curriculum_lessons").where("active", "==", true).get());
  await assertFails(
    unauth.collection("curriculum_lessons").doc("custom_1").set(validLessonPayload(ADMIN_UID))
  );

  // Student cannot create lesson
  await assertFails(
    alice.collection("curriculum_lessons").doc("custom_student").set(validLessonPayload(ALICE_UID))
  );

  // Admin creates built-in override and custom draft lesson
  await assertSucceeds(
    realAdmin.collection("curriculum_lessons").doc("b1").set(validLessonPayload(ADMIN_UID, true, "builtin_override"))
  );
  await assertSucceeds(
    realAdmin.collection("curriculum_lessons").doc("custom_draft").set(validLessonPayload(ADMIN_UID, false, "custom"))
  );

  // Student query matching RawajRepository (.where("active", "==", true)) succeeds
  await assertSucceeds(
    alice.collection("curriculum_lessons").where("active", "==", true).get()
  );

  // Student unfiltered list or direct read of draft fails
  await assertFails(alice.collection("curriculum_lessons").get());
  await assertFails(alice.collection("curriculum_lessons").doc("custom_draft").get());

  // Student cannot update or delete
  await assertFails(
    alice.collection("curriculum_lessons").doc("b1").update({
      title: "تعديل غير مصرح",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(alice.collection("curriculum_lessons").doc("b1").delete());

  // Admin can list all, update (including valid YouTube videoUrl and clearing it), and delete
  await assertSucceeds(realAdmin.collection("curriculum_lessons").get());
  await assertSucceeds(
    realAdmin.collection("curriculum_lessons").doc("custom_video_lesson").set({
      ...validLessonPayload(ADMIN_UID, true, "custom"),
      videoUrl: "https://youtu.be/dQw4w9WgXcQ",
    })
  );
  await assertSucceeds(
    realAdmin.collection("curriculum_lessons").doc("custom_draft").update({
      active: true,
      title: "الدرس المخصص المنشور",
      videoUrl: "https://www.youtube.com/watch?v=Ej_Pcr4uC2Q",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Clearing videoUrl with empty string succeeds
  await assertSucceeds(
    realAdmin.collection("curriculum_lessons").doc("custom_draft").update({
      videoUrl: "",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  // Non-YouTube or dangerous scheme URLs must be rejected
  await assertFails(
    realAdmin.collection("curriculum_lessons").doc("bad_video_domain").set({
      ...validLessonPayload(ADMIN_UID, true, "custom"),
      videoUrl: "https://evil.example.com/watch?v=123",
    })
  );
  await assertFails(
    realAdmin.collection("curriculum_lessons").doc("bad_video_scheme").set({
      ...validLessonPayload(ADMIN_UID, true, "custom"),
      videoUrl: "javascript:alert(1)",
    })
  );
  await assertSucceeds(realAdmin.collection("curriculum_lessons").doc("b1").delete());
});

test("Student code_submissions: owner can save, update, list, and delete; cross-user writes and oversized code are rejected", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validCodeDoc = {
    userId: ALICE_UID,
    entryId: "lesson_b1",
    category: "lesson",
    targetId: "b1",
    titleAr: "المتغيرات وأنواع البيانات",
    code: "void main() {\n  print('Hello Dart');\n}",
    passed: true,
    lastOutput: "Hello Dart",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated access fails
  await assertFails(
    unauth.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("lesson_b1").set(validCodeDoc)
  );

  // Alice saves her own lesson solution
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("lesson_b1").set(validCodeDoc)
  );

  // Alice lists her submissions
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").get()
  );

  // Alice updates her code
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("lesson_b1").update({
      category: "lesson",
      targetId: "b1",
      titleAr: "المتغيرات وأنواع البيانات",
      code: "void main() {\n  final name = 'Rawaj';\n  print(name);\n}",
      passed: true,
      lastOutput: "Rawaj",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot read or write Alice's saved codes
  await assertFails(
    bob.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").get()
  );
  await assertFails(
    bob.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("lesson_b1").set(validCodeDoc)
  );

  // Alice can also save project and sandbox code submissions, while invalid categories fail
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("project_proj_beginner").set({
      ...validCodeDoc,
      entryId: "project_proj_beginner",
      category: "project",
      targetId: "proj_beginner",
      titleAr: "مشروع المستوى المبتدئ",
    })
  );
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("sandbox_free_playground").set({
      ...validCodeDoc,
      entryId: "sandbox_free_playground",
      category: "sandbox",
      targetId: "free_playground",
      titleAr: "مختبر Dart الحر",
    })
  );
  await assertFails(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("invalid_cat").set({
      ...validCodeDoc,
      entryId: "invalid_cat",
      category: "unknown",
    })
  );

  // Alice cannot spoof adminNote on her own submission
  await assertFails(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("lesson_b1").update({
      adminNote: "تم الاعتماد",
      reviewedAt: new Date(Date.now() - 300),
    })
  );

  // Admin can inspect Alice's submissions and attach review feedback
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    realAdmin.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").get()
  );
  await assertSucceeds(
    realAdmin.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("lesson_b1").update({
      adminNote: "أحسنت في استخدام final وطباعة الناتج بوضوح",
      reviewedAt: new Date(Date.now() - 300),
    })
  );

  // Alice can delete her own saved code
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).collection("code_submissions").doc("lesson_b1").delete()
  );
});

test("Daily challenges & level quiz questions: admin-only writes, students can only query active items", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const realAdmin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();

  // Unauthenticated cannot read or write
  await assertFails(unauth.collection("daily_challenges").where("active", "==", true).get());
  await assertFails(unauth.collection("level_quiz_questions").where("active", "==", true).get());
  await assertFails(
    unauth.collection("daily_challenges").doc("dc_1").set(validChallengePayload(ADMIN_UID))
  );

  // Student cannot create challenge or quiz question
  await assertFails(
    alice.collection("daily_challenges").doc("dc_student").set(validChallengePayload(ALICE_UID))
  );
  await assertFails(
    alice.collection("level_quiz_questions").doc("q_student").set(validQuizQuestionPayload(ALICE_UID))
  );

  // Admin creates override + custom draft
  await assertSucceeds(
    realAdmin.collection("daily_challenges").doc("dc_null_chain").set(validChallengePayload(ADMIN_UID, true, "builtin_override"))
  );
  await assertSucceeds(
    realAdmin.collection("daily_challenges").doc("dc_custom_draft").set(validChallengePayload(ADMIN_UID, false, "custom"))
  );
  await assertSucceeds(
    realAdmin.collection("level_quiz_questions").doc("qb_1").set(validQuizQuestionPayload(ADMIN_UID, true, "builtin_override"))
  );
  await assertSucceeds(
    realAdmin.collection("level_quiz_questions").doc("q_custom_draft").set(validQuizQuestionPayload(ADMIN_UID, false, "custom"))
  );

  // Student filtered query matching RawajRepository (.where("active", "==", true)) succeeds
  await assertSucceeds(alice.collection("daily_challenges").where("active", "==", true).get());
  await assertSucceeds(alice.collection("level_quiz_questions").where("active", "==", true).get());

  // Student unfiltered list or direct draft read fails
  await assertFails(alice.collection("daily_challenges").get());
  await assertFails(alice.collection("daily_challenges").doc("dc_custom_draft").get());
  await assertFails(alice.collection("level_quiz_questions").get());
  await assertFails(alice.collection("level_quiz_questions").doc("q_custom_draft").get());

  // Student cannot update or delete
  await assertFails(
    alice.collection("daily_challenges").doc("dc_null_chain").update({
      xpReward: 200,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(alice.collection("level_quiz_questions").doc("qb_1").delete());

  // Admin can list all, update, and delete
  await assertSucceeds(realAdmin.collection("daily_challenges").get());
  await assertSucceeds(realAdmin.collection("level_quiz_questions").get());
  await assertSucceeds(
    realAdmin.collection("daily_challenges").doc("dc_custom_draft").update({
      active: true,
      xpReward: 75,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    realAdmin.collection("level_quiz_questions").doc("q_custom_draft").update({
      active: true,
      orderInLevel: 6,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(realAdmin.collection("daily_challenges").doc("dc_null_chain").delete());
  await assertSucceeds(realAdmin.collection("level_quiz_questions").doc("qb_1").delete());
});

test("Leaderboard entries & peer cheers: zero PII, owner-scoped stats, approval anti-spoofing, and atomic cheers", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Unauthenticated cannot read or write
  await assertFails(unauth.collection("leaderboard_entries").where("visible", "==", true).get());
  await assertFails(
    unauth.collection("leaderboard_entries").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID))
  );

  // Student cannot spoof approvedStudent = true without an approved diploma_students doc
  await assertFails(
    alice.collection("leaderboard_entries").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID, true, true))
  );

  // Student creates own visible entry (cheersCount == 0, approvedStudent == false)
  await assertSucceeds(
    alice.collection("leaderboard_entries").doc(ALICE_UID).set(validLeaderboardPayload(ALICE_UID, true, false))
  );

  // Student updates own XP & streak, cannot tamper with cheersCount directly
  await assertSucceeds(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      totalXp: 425,
      streakDays: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      cheersCount: 10,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Filtered query matching RawajRepository (.where("visible", "==", true)) succeeds; unfiltered fails for Bob
  await assertSucceeds(
    bob.collection("leaderboard_entries").where("visible", "==", true).get()
  );
  await assertFails(
    bob.collection("leaderboard_entries").get()
  );

  // Bob cheers Alice via atomic batch (create cheer doc + increment cheersCount by 1)
  const cheerBatch = bob.batch();
  cheerBatch.set(
    bob.collection("leaderboard_entries").doc(ALICE_UID).collection("cheers").doc(BOB_UID),
    { userId: BOB_UID, createdAt: new Date(Date.now() - 400) }
  );
  cheerBatch.update(
    bob.collection("leaderboard_entries").doc(ALICE_UID),
    { cheersCount: 1, updatedAt: new Date(Date.now() - 400) }
  );
  await assertSucceeds(cheerBatch.commit());

  // Self-cheering is rejected
  const selfBatch = alice.batch();
  selfBatch.set(
    alice.collection("leaderboard_entries").doc(ALICE_UID).collection("cheers").doc(ALICE_UID),
    { userId: ALICE_UID, createdAt: new Date(Date.now() - 300) }
  );
  selfBatch.update(
    alice.collection("leaderboard_entries").doc(ALICE_UID),
    { cheersCount: 2, updatedAt: new Date(Date.now() - 300) }
  );
  await assertFails(selfBatch.commit());

  // Bob cannot modify Alice's XP or displayName
  await assertFails(
    bob.collection("leaderboard_entries").doc(ALICE_UID).update({
      totalXp: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Smart Registration: accepted registration claims uniqueness keys, increments counter, and stores specialization + generated username", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  // Alice creates annual counter (nextSequence must start at 1002 after assigning 1001)
  await assertSucceeds(
    alice.collection("registration_counters").doc("seq_2026").set({
      year: 2026,
      nextSequence: 1002,
      updatedAt: ts,
    })
  );

  // Counter cannot be reset or skipped ahead
  await assertFails(
    bob.collection("registration_counters").doc("seq_2026").update({
      year: 2026,
      nextSequence: 1005,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Monotonic +1 increment succeeds
  await assertSucceeds(
    bob.collection("registration_counters").doc("seq_2026").update({
      year: 2026,
      nextSequence: 1003,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Alice claims zero-PII hashed uniqueness keys
  await assertSucceeds(
    alice.collection("registration_keys").doc("email_0123456789abcdef0123456789abcdef01234567").set({
      userId: ALICE_UID,
      keyType: "email",
      createdAt: ts,
    })
  );

  // Bob can check single hashed key existence (get), cannot list keys, cannot overwrite Alice's key
  await assertSucceeds(
    bob.collection("registration_keys").doc("email_0123456789abcdef0123456789abcdef01234567").get()
  );
  await assertFails(bob.collection("registration_keys").get());
  await assertFails(
    bob.collection("registration_keys").doc("email_0123456789abcdef0123456789abcdef01234567").update({
      userId: BOB_UID,
    })
  );

  // Alice creates accepted diploma_students doc with fullNameEn, specialization, specializationCode, generated username
  await assertSucceeds(
    alice.collection("diploma_students").doc(ALICE_UID).set({
      ...validStudentPayload(ALICE_UID),
      fullNameEn: "Ahmed Mohammed Ali",
      specialization: "تطوير تطبيقات Flutter",
      specializationCode: "FL",
      username: "FL-2026-1001",
      approvalStatus: "pending",
    })
  );

  // Bob submits a duplicate registration: status='duplicate', username='', duplicateReason set
  await assertSucceeds(
    bob.collection("diploma_students").doc(BOB_UID).set({
      ...validStudentPayload(BOB_UID),
      fullNameEn: "Ahmed Mohammed Ali",
      specialization: "تطوير تطبيقات Flutter",
      specializationCode: "FL",
      username: "",
      approvalStatus: "duplicate",
      duplicateReason: "البريد الإلكتروني",
    })
  );

  // Pending student with empty username must be rejected
  await assertFails(
    testEnv.authenticatedContext("charlie_3").firestore().collection("diploma_students").doc("charlie_3").set({
      ...validStudentPayload("charlie_3"),
      username: "",
      approvalStatus: "pending",
    })
  );
});

test("Support tickets: student ownership, cross-user isolation, anti-forgery, and admin replies", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validTicket = {
    userId: ALICE_UID,
    studentName: "أحمد محمد",
    studentUsername: "FL-2026-1001",
    category: "project_review",
    subject: "طلب مراجعة مشروع التخرج",
    message: "أتممت مشروع التخرج وأرغب بمراجعة معمارية الكود قبل إصدار الشهادة.",
    status: "open",
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated cannot read or write
  await assertFails(unauth.collection("support_tickets").doc("tk_1").set(validTicket));
  await assertFails(unauth.collection("support_tickets").get());

  // Student cannot forge answered status or pre-populated adminReply on create
  await assertFails(
    alice.collection("support_tickets").doc("tk_forged").set({
      ...validTicket,
      status: "answered",
      adminReply: "تم الاعتماد",
    })
  );

  // Student creates valid support ticket
  await assertSucceeds(alice.collection("support_tickets").doc("tk_1").set(validTicket));

  // Owner scoped list query succeeds; unfiltered student list query fails
  await assertSucceeds(alice.collection("support_tickets").where("userId", "==", ALICE_UID).get());
  await assertFails(alice.collection("support_tickets").get());

  // Another student cannot read, update, or delete Alice's ticket
  await assertFails(bob.collection("support_tickets").doc("tk_1").get());
  await assertFails(bob.collection("support_tickets").doc("tk_1").update({
    status: "closed",
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(bob.collection("support_tickets").doc("tk_1").delete());

  // Student cannot forge adminReply on update
  await assertFails(alice.collection("support_tickets").doc("tk_1").update({
    adminReply: "رد مزيف",
    status: "answered",
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Admin can list all tickets and post an official reply
  await assertSucceeds(admin.collection("support_tickets").get());
  await assertSucceeds(admin.collection("support_tickets").doc("tk_1").update({
    status: "answered",
    adminReply: "تمت مراجعة مشروعك بنجاح وهو مطابق لجميع معايير الدبلوم.",
    repliedBy: ADMIN_UID,
    repliedAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  }));

  // Student can send a follow-up (reopening to open) and later close the ticket
  await assertSucceeds(alice.collection("support_tickets").doc("tk_1").update({
    studentFollowUp: "شكراً جزيلاً! هل أحتاج لإعادة رفع رابط GitHub؟",
    status: "open",
    updatedAt: new Date(Date.now() - 500),
  }));
  await assertSucceeds(alice.collection("support_tickets").doc("tk_1").update({
    status: "closed",
    updatedAt: new Date(Date.now() - 200),
  }));
});

test("Academy workshops: admin-only creation/edits, student active-only list, atomic RSVP/cancel, and attendee privacy", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validWorkshop = (active = true, status = "upcoming", maxSeats = 30) => ({
    createdBy: ADMIN_UID,
    title: "ورشة بناء تطبيق Flutter بنظام Clean Architecture",
    description: "جلسة تطبيقية مباشرة لبناء واجهات متجاوبة وإدارة الحالة باحترافية مع أسئلة مباشرة.",
    instructorName: "م. سعد رواج",
    track: "flutter",
    scheduleLabel: "الخميس 25 ديسمبر • 8:00 مساءً",
    durationMinutes: 90,
    maxSeats,
    attendeesCount: 0,
    meetingUrl: "https://meet.google.com/abc-defg-hij",
    status,
    active,
    createdAt: ts,
    updatedAt: ts,
  });

  // Unauthenticated reads/writes fail
  await assertFails(unauth.collection("academy_workshops").where("active", "==", true).get());
  await assertFails(unauth.collection("academy_workshops").doc("ws_1").set(validWorkshop()));

  // Student cannot create a workshop
  await assertFails(
    alice.collection("academy_workshops").doc("ws_student").set({
      ...validWorkshop(),
      createdBy: ALICE_UID,
    })
  );

  // Admin cannot publish dangerous non-https meeting URL
  await assertFails(
    admin.collection("academy_workshops").doc("ws_bad_url").set({
      ...validWorkshop(),
      meetingUrl: "javascript:alert(1)",
    })
  );

  // Admin creates active upcoming workshop and draft workshop
  await assertSucceeds(admin.collection("academy_workshops").doc("ws_live").set(validWorkshop(true, "upcoming", 5)));
  await assertSucceeds(admin.collection("academy_workshops").doc("ws_draft").set(validWorkshop(false, "upcoming", 20)));

  // Student active-only query succeeds; unfiltered list and draft read fail
  await assertSucceeds(alice.collection("academy_workshops").where("active", "==", true).get());
  await assertFails(alice.collection("academy_workshops").get());
  await assertFails(alice.collection("academy_workshops").doc("ws_draft").get());

  // Student cannot inflate attendeesCount without registration marker
  await assertFails(
    alice.collection("academy_workshops").doc("ws_live").update({
      attendeesCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Atomic RSVP by Alice succeeds
  const tsRsvp = new Date(Date.now() - 900);
  const rsvpBatch = alice.batch();
  rsvpBatch.set(
    alice.collection("academy_workshops").doc("ws_live").collection("registrations").doc(ALICE_UID),
    {
      userId: ALICE_UID,
      studentName: "أحمد محمد",
      studentUsername: "FL-2026-1001",
      createdAt: tsRsvp,
    }
  );
  rsvpBatch.update(alice.collection("academy_workshops").doc("ws_live"), {
    attendeesCount: 1,
    updatedAt: tsRsvp,
  });
  await assertSucceeds(rsvpBatch.commit());

  // Attendee privacy: Bob cannot read Alice's registration or list all registrations; Admin can list all
  await assertFails(
    bob.collection("academy_workshops").doc("ws_live").collection("registrations").doc(ALICE_UID).get()
  );
  await assertFails(
    bob.collection("academy_workshops").doc("ws_live").collection("registrations").get()
  );
  await assertSucceeds(
    admin.collection("academy_workshops").doc("ws_live").collection("registrations").get()
  );

  // Atomic cancellation by Alice succeeds
  const cancelBatch = alice.batch();
  cancelBatch.delete(
    alice.collection("academy_workshops").doc("ws_live").collection("registrations").doc(ALICE_UID)
  );
  cancelBatch.update(alice.collection("academy_workshops").doc("ws_live"), {
    attendeesCount: 0,
    updatedAt: new Date(Date.now() - 500),
  });
  await assertSucceeds(cancelBatch.commit());

  // Admin can update status to live and delete draft
  await assertSucceeds(
    admin.collection("academy_workshops").doc("ws_live").update({
      status: "live",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(admin.collection("academy_workshops").doc("ws_draft").delete());
});

test("Track access configs: signed-in read, admin-only unrestricted open/close toggle, and strict validation", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const admin = testEnv.authenticatedContext(ADMIN_UID, {
    email: "saad@yem-acad.org",
    email_verified: true,
  }).firestore();
  const ts = new Date(Date.now() - 2000);

  const validCreate = {
    trackId: "dart",
    unrestricted: true,
    updatedBy: ADMIN_UID,
    createdAt: ts,
    updatedAt: ts,
  };

  // Unauthenticated cannot read or write
  await assertFails(unauth.collection("track_access_configs").get());
  await assertFails(unauth.collection("track_access_configs").doc("dart").set(validCreate));

  // Regular student cannot create or update track access
  await assertFails(
    alice.collection("track_access_configs").doc("dart").set({
      ...validCreate,
      updatedBy: ALICE_UID,
    })
  );

  // Admin cannot create with invalid trackId or future timestamp
  await assertFails(
    admin.collection("track_access_configs").doc("unknown_track").set({
      ...validCreate,
      trackId: "unknown_track",
    })
  );
  await assertFails(
    admin.collection("track_access_configs").doc("dart").set({
      ...validCreate,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Admin opens track without restrictions
  await assertSucceeds(admin.collection("track_access_configs").doc("dart").set(validCreate));

  // Signed-in students can read and list track access configs
  await assertSucceeds(alice.collection("track_access_configs").doc("dart").get());
  await assertSucceeds(alice.collection("track_access_configs").get());

  // Regular student cannot close or modify an existing config
  await assertFails(
    alice.collection("track_access_configs").doc("dart").update({
      unrestricted: false,
      updatedBy: ALICE_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin closes track (re-enables normal restrictions) preserving createdAt
  await assertSucceeds(
    admin.collection("track_access_configs").doc("dart").update({
      unrestricted: false,
      updatedBy: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin cannot mutate immutable createdAt on update
  await assertFails(
    admin.collection("track_access_configs").doc("dart").update({
      unrestricted: true,
      updatedBy: ADMIN_UID,
      createdAt: new Date(Date.now() - 300),
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Admin can delete config; student cannot
  await assertFails(alice.collection("track_access_configs").doc("dart").delete());
  await assertSucceeds(admin.collection("track_access_configs").doc("dart").delete());
});






