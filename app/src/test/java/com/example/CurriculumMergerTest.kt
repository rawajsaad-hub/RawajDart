package com.example

import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.CurriculumMerger
import com.example.data.curriculum.DartAssessments
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.LevelId
import com.example.data.model.CloudDailyChallenge
import com.example.data.model.CloudDeepDiveSection
import com.example.data.model.CloudLesson
import com.example.data.model.CloudQuizQuestion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumMergerTest {

    @Test
    fun mergeLessons_overridesBuiltinLessonAndAddsCustomLessonInOrder() {
        val overrideB1 = CloudLesson(
            id = "b1",
            sourceType = "builtin_override",
            levelId = "beginner",
            orderInLevel = 1L,
            title = "المتغيرات المحدثة",
            subtitle = "نسخة معدلة من لوحة الإدارة",
            durationMinutes = 25L,
            coreConcept = "شرح محدث للمتغيرات والثوابت في Dart.",
            deepDiveSections = listOf(
                CloudDeepDiveSection(title = "المتغيرات", explanation = "استخدم var و final بوضوح.", tip = "فضل final دائماً")
            ),
            codeExample = "void main() { final x = 1; print(x); }",
            expectedOutput = "1",
            quizQuestion = "ما الأفضل للقيم الثابتة؟",
            quizOptions = listOf("final", "var"),
            quizCorrectIndex = 0L,
            quizExplanationAr = "final تمنع إعادة التعيين.",
            active = true
        )
        val customBeginner = CloudLesson(
            id = "custom_b6",
            sourceType = "custom",
            levelId = "beginner",
            orderInLevel = 6L,
            title = "درس إضافي: المجموعات",
            subtitle = "مقدمة حول Set و Map",
            durationMinutes = 18L,
            coreConcept = "التعامل مع المجموعات الفريدة والخرائط.",
            deepDiveSections = listOf(
                CloudDeepDiveSection(title = "Set", explanation = "لا تسمح بتكرار العناصر.", tip = "")
            ),
            codeExample = "void main() { print({1, 2}); }",
            expectedOutput = "{1, 2}",
            quizQuestion = "ما وظيفة Set؟",
            quizOptions = listOf("منع التكرار", "ترتيب القيم عشوائياً"),
            quizCorrectIndex = 0L,
            quizExplanationAr = "المجموعة تحفظ قيماً فريدة فقط.",
            active = true
        )

        val merged = CurriculumMerger.mergeLessons(
            builtinByLevel = DartCurriculum.lessonsByLevel,
            activeCloudLessons = listOf(overrideB1, customBeginner)
        )

        val builtinBeginnerCount = DartCurriculum.lessonsByLevel[LevelId.BEGINNER]!!.size
        val beginnerLessons = merged[LevelId.BEGINNER].orEmpty()
        assertEquals(builtinBeginnerCount + 1, beginnerLessons.size)
        assertEquals("المتغيرات المحدثة", beginnerLessons.first { it.id == "b1" }.title)
        assertEquals(25, beginnerLessons.first { it.id == "b1" }.durationMinutes)
        assertEquals("custom_b6", beginnerLessons.last().id)
        assertEquals(7, beginnerLessons.first { it.id == "b0" }.resourceLinks.size)

        // Adding a custom beginner lesson requires completing it before intermediate unlocks
        val builtinBeginnerDone = DartCurriculum.lessonsByLevel[LevelId.BEGINNER]!!.map { it.id }.toSet()
        val beginnerProj = setOf(DartCurriculum.levelProjects[LevelId.BEGINNER]!!.id)
        assertFalse(
            CurriculumGate.isLevelUnlocked(
                level = LevelId.INTERMEDIATE,
                completedLessons = builtinBeginnerDone,
                completedProjects = beginnerProj,
                lessonsByLevel = merged,
                levelProjects = DartCurriculum.levelProjects
            )
        )
        assertTrue(
            CurriculumGate.isLevelUnlocked(
                level = LevelId.INTERMEDIATE,
                completedLessons = builtinBeginnerDone + "custom_b6",
                completedProjects = beginnerProj,
                lessonsByLevel = merged,
                levelProjects = DartCurriculum.levelProjects
            )
        )
    }

    @Test
    fun mergeDailyChallenges_overridesBuiltinAndAppendsCustomWithCustomPrompt() {
        val overrideChallenge = CloudDailyChallenge(
            id = "dc_null_chain",
            titleAr = "تحدي Null Safety المعدل",
            levelId = "beginner",
            difficultyAr = "متوسط",
            xpReward = 80L,
            promptAr = "اكتب برنامجاً يستخدم ?? لطباعة قيمة افتراضية.",
            codeSnippet = "void main() {\n  String? name;\n  // أكمل هنا\n}",
            hintAr = "استخدم معامل ?? مع print.",
            explanationAr = "المعامل ?? يعيد القيمة اليمنى عندما يكون المتغير null.",
            sourceType = "builtin_override",
            active = true
        )
        val customChallenge = CloudDailyChallenge(
            id = "dc_custom_map",
            titleAr = "تحدي الخرائط المخصص",
            levelId = "intermediate",
            difficultyAr = "متوسط",
            xpReward = 90L,
            promptAr = "أنشئ خريطة Map تربط اسم الطالب بدرجته ثم اطبعها.",
            codeSnippet = "void main() {\n  // اكتب الحل\n}",
            hintAr = "استخدم Map<String, int> مع print.",
            explanationAr = "الخريطة تخزن أزواج مفتاح وقيمة.",
            sourceType = "custom",
            active = true
        )

        val merged = CurriculumMerger.mergeDailyChallenges(
            builtin = DartAssessments.dailyChallenges,
            activeCloud = listOf(overrideChallenge, customChallenge)
        )

        assertEquals(DartAssessments.dailyChallenges.size + 1, merged.size)
        val updatedBuiltin = merged.first { it.id == "dc_null_chain" }
        assertEquals("تحدي Null Safety المعدل", updatedBuiltin.titleAr)
        assertEquals(80, updatedBuiltin.xpReward)
        assertTrue(updatedBuiltin.useCustomPrompt)

        val spec = DartPracticeEvaluator.taskForDailyChallenge(updatedBuiltin)
        assertEquals(overrideChallenge.promptAr, spec.promptAr)
        assertEquals(overrideChallenge.codeSnippet, spec.starterCode)
        assertEquals(overrideChallenge.hintAr, spec.hintAr)

        val evalPass = DartPracticeEvaluator.evaluateDailyChallengeCode(
            updatedBuiltin,
            "void main() {\n  String? name;\n  print(name ?? 'زائر');\n}"
        )
        assertTrue(evalPass.passed)

        val untouchedBuiltin = merged.first { it.id == "dc_list_where_map" }
        assertFalse(untouchedBuiltin.useCustomPrompt)
        assertTrue(merged.any { it.id == "dc_custom_map" && it.levelId == LevelId.INTERMEDIATE })
    }

    @Test
    fun mergeLevelQuizzes_overridesQuestionsMovesLevelsAndPreservesPassingScore() {
        val overrideQb1 = CloudQuizQuestion(
            id = "qb_1",
            levelId = "beginner",
            orderInLevel = 1L,
            questionAr = "مهمة معدلة: عرّف ثابتاً باستخدام const واطبعه.",
            codeSnippet = "void main() {\n  // اكتب الكود\n}",
            explanationAr = "const تُحسب وقت الترجمة.",
            sourceType = "builtin_override",
            active = true
        )
        val movedQb4 = CloudQuizQuestion(
            id = "qb_4",
            levelId = "intermediate",
            orderInLevel = 5L,
            questionAr = "مهمة منقولة للمتوسط: اكتب دالة بمعامل required.",
            codeSnippet = "void main() {}",
            explanationAr = "required تلزم بتمرير المعامل.",
            sourceType = "builtin_override",
            active = true
        )
        val customBeginnerQ = CloudQuizQuestion(
            id = "q_custom_b5",
            levelId = "beginner",
            orderInLevel = 5L,
            questionAr = "مهمة إضافية: اطبع عناصر قائمة باستخدام for-in.",
            codeSnippet = "void main() {\n  final items = [1, 2, 3];\n}",
            explanationAr = "حلقة for-in تمر على عناصر القائمة.",
            sourceType = "custom",
            active = true
        )

        val merged = CurriculumMerger.mergeLevelQuizzes(
            builtinQuizzes = DartAssessments.levelQuizzes,
            activeCloudQuestions = listOf(overrideQb1, movedQb4, customBeginnerQ)
        )

        val beginnerQuiz = merged[LevelId.BEGINNER]!!
        // qb_1 updated, qb_4 moved out, q_custom_b5 added => same count (4)
        assertEquals(4, beginnerQuiz.questions.size)
        assertTrue(beginnerQuiz.questions.none { it.id == "qb_4" })
        val qb1 = beginnerQuiz.questions.first { it.id == "qb_1" }
        assertTrue(qb1.useCustomPrompt)
        assertEquals(overrideQb1.questionAr, DartPracticeEvaluator.taskForLevelQuestion(qb1).promptAr)
        assertEquals("q_custom_b5", beginnerQuiz.questions.last().id)
        assertTrue(beginnerQuiz.passingScore in 1..beginnerQuiz.questions.size)

        val intermediateQuiz = merged[LevelId.INTERMEDIATE]!!
        assertEquals(5, intermediateQuiz.questions.size)
        assertTrue(intermediateQuiz.questions.any { it.id == "qb_4" })
    }
}
