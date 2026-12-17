package com.example

import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartLesson
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DeepDiveSection
import com.example.data.curriculum.LessonQuiz
import com.example.data.curriculum.LevelId
import com.example.data.local.SavedStudentCode
import com.example.data.model.SavedCodeCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DartPracticeEvaluatorTest {

    private fun lessonById(id: String): DartLesson =
        DartCurriculum.allLessons.first { it.id == id }

    @Test
    fun allBuiltinLessons_haveValidPracticeSpecsAndRejectUnmodifiedStarterCode() {
        for (lesson in DartCurriculum.allLessons) {
            val spec = DartPracticeEvaluator.taskForLesson(lesson)
            assertTrue("Prompt should not be blank for ${lesson.id}", spec.promptAr.isNotBlank())
            assertTrue("Starter code should not be blank for ${lesson.id}", spec.starterCode.isNotBlank())
            assertTrue("Hint should not be blank for ${lesson.id}", spec.hintAr.isNotBlank())

            val starterEval = DartPracticeEvaluator.evaluateCode(lesson, spec.starterCode)
            assertFalse(
                "Starter code alone must not pass for ${lesson.id}",
                starterEval.passed
            )
        }
    }

    @Test
    fun emptyOrUnbalancedOrMissingPrint_failsEvaluation() {
        val b1 = lessonById("b1")

        assertFalse(DartPracticeEvaluator.evaluateCode(b1, "   ").passed)
        assertFalse(DartPracticeEvaluator.evaluateCode(b1, "void main() {\n  // comment only\n}").passed)
        assertFalse(DartPracticeEvaluator.evaluateCode(b1, "void main() { String x = 'hi'; print(x);").passed)
        assertFalse(DartPracticeEvaluator.evaluateCode(b1, "void test() { String x = 'hi'; print(x); }").passed)
        assertFalse(DartPracticeEvaluator.evaluateCode(b1, "void main() { String x = 'hi'; }").passed)
    }

    @Test
    fun lessonB2_requiresConstOrFinalAndPassesValidCode() {
        val b2 = lessonById("b2")

        val missingConst = DartPracticeEvaluator.evaluateCode(
            b2,
            "void main() { int a = 10; print(a); }"
        )
        assertFalse(missingConst.passed)

        val valid = DartPracticeEvaluator.evaluateCode(
            b2,
            "void main() { const double tax = 0.15; final price = 100; print('total'); }"
        )
        assertTrue(valid.passed)
        assertTrue(valid.simulatedOutput.contains("total"))
    }

    @Test
    fun intermediateAndAdvancedLessons_enforceConstructsAndApproveSolutions() {
        val i1 = lessonById("i1")
        assertFalse(
            DartPracticeEvaluator.evaluateCode(i1, "void main() { print('no class'); }").passed
        )
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                i1,
                "class Student { final String name; Student(this.name); }\nvoid main() { final s = Student('Ali'); print(s.name); }"
            ).passed
        )

        val a1 = lessonById("a1")
        assertFalse(
            DartPracticeEvaluator.evaluateCode(a1, "void main() { print('sync'); }").passed
        )
        assertTrue(
            DartPracticeEvaluator.evaluateCode(
                a1,
                "Future<String> load() async => 'done';\nFuture<void> main() async { final r = await load(); print(r); }"
            ).passed
        )
    }

    @Test
    fun customAdminLesson_usesTaskAndHintFallbackAndEvaluatesValidCode() {
        val custom = DartLesson(
            id = "custom_x1",
            levelId = LevelId.BEGINNER,
            orderInLevel = 99,
            title = "اختبار مخصص",
            subtitle = "درس من الإدارة",
            durationMinutes = 10,
            coreConcept = "شرح مفهوم مخصص للتجربة.",
            deepDiveSections = listOf(DeepDiveSection("القسم", "تفاصيل الشرح", "نصيحة")),
            codeExample = "void main() { print('hi'); }",
            expectedOutput = "hi",
            quiz = LessonQuiz(
                question = "اكتب برنامجاً يطبع عبارة ترحيب من الإدارة.",
                options = listOf("تطبيق عملي بالكود", "تقييم برمجي"),
                correctIndex = 0,
                explanationAr = "استخدم print('أهلاً بكم') داخل main()."
            )
        )

        val spec = DartPracticeEvaluator.taskForLesson(custom)
        assertTrue(spec.promptAr.contains("عبارة ترحيب"))
        assertTrue(spec.hintAr.contains("print"))

        val eval = DartPracticeEvaluator.evaluateCode(
            custom,
            "void main() { print('أهلاً بكم'); }"
        )
        assertTrue(eval.passed)
    }

    @Test
    fun allDailyChallenges_rejectStarterCodeAndValidateConstructs() {
        for (challenge in DartAssessments.dailyChallenges) {
            val spec = DartPracticeEvaluator.taskForDailyChallenge(challenge)
            assertTrue(spec.promptAr.isNotBlank())
            assertTrue(spec.starterCode.isNotBlank())
            assertTrue(spec.hintAr.isNotBlank())
            assertFalse(
                "Starter code must not pass for ${challenge.id}",
                DartPracticeEvaluator.evaluateDailyChallengeCode(challenge, spec.starterCode).passed
            )
        }

        val nullChallenge = DartAssessments.dailyChallenges.first { it.id == "dc_null_chain" }
        assertFalse(
            DartPracticeEvaluator.evaluateDailyChallengeCode(
                nullChallenge,
                "void main() { final x = 'test'; print(x); }"
            ).passed
        )
        assertTrue(
            DartPracticeEvaluator.evaluateDailyChallengeCode(
                nullChallenge,
                "void main() { String? city; print(city?.toUpperCase() ?? 'صنعاء'); }"
            ).passed
        )

        val cascadeChallenge = DartAssessments.dailyChallenges.first { it.id == "dc_cascade_operator" }
        assertTrue(
            DartPracticeEvaluator.evaluateDailyChallengeCode(
                cascadeChallenge,
                "class Builder { String text = ''; void add(String s) => text += s; }\nvoid main() { final b = Builder()..add('A')..add('B'); print(b.text); }"
            ).passed
        )
    }

    @Test
    fun allLevelQuizTasks_rejectStarterCodeAndValidateConstructs() {
        for (quiz in DartAssessments.levelQuizzes.values) {
            for (q in quiz.questions) {
                val spec = DartPracticeEvaluator.taskForLevelQuestion(q)
                assertTrue(spec.promptAr.isNotBlank())
                assertTrue(spec.starterCode.isNotBlank())
                assertTrue(spec.hintAr.isNotBlank())
                assertFalse(
                    "Starter code must not pass for ${q.id}",
                    DartPracticeEvaluator.evaluateLevelQuestionCode(q, spec.starterCode).passed
                )
            }
        }

        val beginnerQuiz = DartAssessments.levelQuizzes[LevelId.BEGINNER]!!
        val qb1 = beginnerQuiz.questions.first { it.id == "qb_1" }
        assertFalse(
            DartPracticeEvaluator.evaluateLevelQuestionCode(
                qb1,
                "void main() { final x = 5; print(x); }"
            ).passed
        )
        assertTrue(
            DartPracticeEvaluator.evaluateLevelQuestionCode(
                qb1,
                "void main() { const pi = 3.14; final now = 2026; print('\$pi - \$now'); }"
            ).passed
        )

        val advancedQuiz = DartAssessments.levelQuizzes[LevelId.ADVANCED]!!
        val qa4 = advancedQuiz.questions.first { it.id == "qa_4" }
        assertFalse(
            DartPracticeEvaluator.evaluateLevelQuestionCode(
                qa4,
                "void main() { print(42); }"
            ).passed
        )
        assertTrue(
            DartPracticeEvaluator.evaluateLevelQuestionCode(
                qa4,
                "import 'dart:isolate';\nFuture<void> main() async { final r = await Isolate.run(() => 42); print(r); }"
            ).passed
        )
    }

    @Test
    fun savedStudentCode_buildEntryIdSanitizesAndBoundsToFirestoreRules() {
        val idPattern = Regex("^[a-zA-Z0-9_\\-]{1,128}$")
        val sanitized = SavedStudentCode.buildEntryId(
            category = SavedCodeCategory.LESSON.raw,
            targetId = "custom/lesson with spaces & أكثر " + "x".repeat(150)
        )
        assertTrue("Entry ID must match Firestore rule pattern: $sanitized", idPattern.matches(sanitized))
        assertTrue(sanitized.startsWith("lesson_"))
        assertTrue(sanitized.length <= 128)

        assertEquals(SavedCodeCategory.LESSON, SavedCodeCategory.fromRaw("lesson"))
        assertEquals(SavedCodeCategory.CHALLENGE, SavedCodeCategory.fromRaw("challenge"))
        assertEquals(SavedCodeCategory.QUIZ, SavedCodeCategory.fromRaw("quiz"))
        assertEquals(SavedCodeCategory.PROJECT, SavedCodeCategory.fromRaw("project"))
        assertEquals(SavedCodeCategory.SANDBOX, SavedCodeCategory.fromRaw("sandbox"))
        assertEquals(SavedCodeCategory.LESSON, SavedCodeCategory.fromRaw("unknown"))
    }

    @Test
    fun allPracticalProjects_rejectStarterCodeAndValidateProjectConstructs() {
        val allProjects = DartCurriculum.levelProjects.values + DartCurriculum.diplomaCapstone
        for (project in allProjects) {
            val spec = DartPracticeEvaluator.taskForProject(project)
            assertTrue(spec.promptAr.isNotBlank())
            assertTrue(spec.starterCode.isNotBlank())
            assertTrue(spec.hintAr.isNotBlank())
            assertFalse(
                "Starter scaffold must not pass for ${project.id}",
                DartPracticeEvaluator.evaluateProjectCode(project, spec.starterCode).passed
            )
        }

        val beginnerProject = DartCurriculum.levelProjects[LevelId.BEGINNER]!!
        assertFalse(
            DartPracticeEvaluator.evaluateProjectCode(
                beginnerProject,
                "void main() { print('hello'); }"
            ).passed
        )
        assertTrue(
            DartPracticeEvaluator.evaluateProjectCode(
                beginnerProject,
                """
                void main() {
                  final Map<String, double> expenses = {'food': 100.0, 'books': 50.0};
                  double total = 0;
                  for (final v in expenses.values) {
                    total += v;
                  }
                  if (total > 120) {
                    print('ok');
                  }
                }
                """.trimIndent()
            ).passed
        )

        val capstone = DartCurriculum.diplomaCapstone
        assertTrue(
            DartPracticeEvaluator.evaluateProjectCode(
                capstone,
                """
                class Product { final String title; Product(this.title); }
                Future<void> main() async {
                  const limit = 1;
                  try {
                    if (limit == 0) throw Exception('empty');
                    final p = Product('Dart');
                    print(p.title);
                  } catch (e) {
                    print(e);
                  }
                }
                """.trimIndent()
            ).passed
        )
    }

    @Test
    fun sandboxEvaluator_rejectsInvalidSyntaxAndApprovesValidProgram() {
        assertFalse(DartPracticeEvaluator.evaluateSandboxCode("   ").passed)
        assertFalse(DartPracticeEvaluator.evaluateSandboxCode("void main() { print('hi');").passed)
        val valid = DartPracticeEvaluator.evaluateSandboxCode(
            "void main() {\n  final x = 'Rawaj';\n  print('Hello');\n}"
        )
        assertTrue(valid.passed)
        assertTrue(valid.simulatedOutput.contains("Hello"))
    }
}
