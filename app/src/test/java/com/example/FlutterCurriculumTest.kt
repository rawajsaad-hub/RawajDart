package com.example

import com.example.data.curriculum.CurriculumGate
import com.example.data.curriculum.DartCurriculum
import com.example.data.curriculum.DartPracticeEvaluator
import com.example.data.curriculum.DiplomaTrack
import com.example.data.curriculum.FlutterCurriculum
import com.example.data.curriculum.GamificationEngine
import com.example.data.curriculum.LevelId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FlutterCurriculumTest {

    private val allDartLessonIds: Set<String> = DartCurriculum.allLessons.map { it.id }.toSet()
    private val allDartProjectIds: Set<String> =
        DartCurriculum.levelProjects.values.map { it.id }.toSet() + DartCurriculum.diplomaCapstone.id
    private val allFlutterLessonIds: Set<String> = FlutterCurriculum.allLessons.map { it.id }.toSet()
    private val allFlutterProjectIds: Set<String> =
        FlutterCurriculum.levelProjects.values.map { it.id }.toSet() + FlutterCurriculum.diplomaCapstone.id

    @Test
    fun flutterCurriculum_hasAllThreeLevelsLessonsProjectsAndQuizzes() {
        assertEquals(3, FlutterCurriculum.levels.size)
        assertEquals(24, FlutterCurriculum.allLessons.size)
        assertEquals(24, FlutterCurriculum.allLessons.map { it.id }.toSet().size)
        assertEquals(8, FlutterCurriculum.lessonsByLevel[LevelId.BEGINNER]?.size)
        assertEquals(8, FlutterCurriculum.lessonsByLevel[LevelId.INTERMEDIATE]?.size)
        assertEquals(8, FlutterCurriculum.lessonsByLevel[LevelId.ADVANCED]?.size)
        assertEquals(3, FlutterCurriculum.levelProjects.size)
        assertEquals(3, FlutterCurriculum.levelQuizzes.size)

        assertTrue(FlutterCurriculum.allLessons.all { it.track == DiplomaTrack.FLUTTER })
        assertTrue(FlutterCurriculum.allLessons.all { it.deepDiveSections.size >= 4 })
        assertTrue(FlutterCurriculum.levelProjects.values.all { it.track == DiplomaTrack.FLUTTER })
        assertEquals(DiplomaTrack.FLUTTER, FlutterCurriculum.diplomaCapstone.track)
        assertTrue(FlutterCurriculum.levelQuizzes.values.all { it.track == DiplomaTrack.FLUTTER })
        assertTrue(FlutterCurriculum.levelQuizzes.values.all { it.questions.size == 6 && it.passingScore == 4 })
        assertNotNull(FlutterCurriculum.findLesson("fb1"))
        assertNotNull(FlutterCurriculum.findLesson("fb8"))
        assertNotNull(FlutterCurriculum.findLesson("fi8"))
        assertNotNull(FlutterCurriculum.findLesson("fa8"))
        assertNotNull(FlutterCurriculum.findProject("flutter_proj_capstone"))
        assertNotNull(FlutterCurriculum.findQuizByQuestionId("fqb_6"))
        assertNotNull(FlutterCurriculum.findQuizByQuestionId("fqi_6"))
        assertNotNull(FlutterCurriculum.findQuizByQuestionId("fqa_6"))
    }

    @Test
    fun flutterDiploma_staysLockedUntilFullDartDiplomaCompleted() {
        // Empty progress -> locked
        assertFalse(
            CurriculumGate.isFlutterDiplomaUnlocked(
                completedLessons = emptySet(),
                completedProjects = emptySet()
            )
        )

        // All Dart lessons + 3 Dart level projects, but missing Dart capstone -> still locked
        val withoutCapstone = DartCurriculum.levelProjects.values.map { it.id }.toSet()
        assertFalse(
            CurriculumGate.isFlutterDiplomaUnlocked(
                completedLessons = allDartLessonIds,
                completedProjects = withoutCapstone
            )
        )

        // Completing Dart Diploma unlocks Flutter Diploma
        assertTrue(
            CurriculumGate.isFlutterDiplomaUnlocked(
                completedLessons = allDartLessonIds,
                completedProjects = allDartProjectIds
            )
        )
    }

    @Test
    fun flutterLevels_areSequentiallyGatedAfterDartUnlock() {
        val flutterUnlocked = CurriculumGate.isFlutterDiplomaUnlocked(allDartLessonIds, allDartProjectIds)
        assertTrue(flutterUnlocked)

        // Beginner unlocked, Intermediate & Advanced still locked
        assertTrue(
            CurriculumGate.isLevelUnlocked(
                level = LevelId.BEGINNER,
                completedLessons = allDartLessonIds,
                completedProjects = allDartProjectIds,
                lessonsByLevel = FlutterCurriculum.lessonsByLevel,
                levelProjects = FlutterCurriculum.levelProjects,
                prerequisiteUnlocked = flutterUnlocked
            )
        )
        assertFalse(
            CurriculumGate.isLevelUnlocked(
                level = LevelId.INTERMEDIATE,
                completedLessons = allDartLessonIds,
                completedProjects = allDartProjectIds,
                lessonsByLevel = FlutterCurriculum.lessonsByLevel,
                levelProjects = FlutterCurriculum.levelProjects,
                prerequisiteUnlocked = flutterUnlocked
            )
        )

        // Complete all Flutter Beginner lessons -> Beginner project unlocks, Intermediate still locked
        val beginnerLessonIds = FlutterCurriculum.lessonsByLevel[LevelId.BEGINNER]!!.map { it.id }.toSet()
        assertTrue(
            CurriculumGate.isLevelProjectUnlocked(
                level = LevelId.BEGINNER,
                completedLessons = allDartLessonIds + beginnerLessonIds,
                completedProjects = allDartProjectIds,
                lessonsByLevel = FlutterCurriculum.lessonsByLevel,
                levelProjects = FlutterCurriculum.levelProjects,
                prerequisiteUnlocked = flutterUnlocked
            )
        )
        assertFalse(
            CurriculumGate.isLevelUnlocked(
                level = LevelId.INTERMEDIATE,
                completedLessons = allDartLessonIds + beginnerLessonIds,
                completedProjects = allDartProjectIds,
                lessonsByLevel = FlutterCurriculum.lessonsByLevel,
                levelProjects = FlutterCurriculum.levelProjects,
                prerequisiteUnlocked = flutterUnlocked
            )
        )

        // Complete Flutter Beginner project -> Intermediate unlocks
        val withBeginnerProject = allDartProjectIds + FlutterCurriculum.levelProjects[LevelId.BEGINNER]!!.id
        assertTrue(
            CurriculumGate.isLevelUnlocked(
                level = LevelId.INTERMEDIATE,
                completedLessons = allDartLessonIds + beginnerLessonIds,
                completedProjects = withBeginnerProject,
                lessonsByLevel = FlutterCurriculum.lessonsByLevel,
                levelProjects = FlutterCurriculum.levelProjects,
                prerequisiteUnlocked = flutterUnlocked
            )
        )

        // Complete all Flutter lessons & projects -> Flutter diploma completed
        assertTrue(
            CurriculumGate.isDiplomaCompleted(
                completedLessons = allDartLessonIds + allFlutterLessonIds,
                completedProjects = allDartProjectIds + allFlutterProjectIds,
                lessonsByLevel = FlutterCurriculum.lessonsByLevel,
                levelProjects = FlutterCurriculum.levelProjects,
                capstoneId = FlutterCurriculum.diplomaCapstone.id,
                prerequisiteUnlocked = flutterUnlocked
            )
        )
    }

    @Test
    fun flutterEvaluator_validatesLessonQuizAndProjectCode() {
        val fb1 = FlutterCurriculum.findLesson("fb1")!!
        val validLessonCode = """
            class WelcomeCard extends StatelessWidget {
              const WelcomeCard({super.key});
              @override
              Widget build(BuildContext context) {
                return Scaffold(
                  body: Center(child: Text('مرحباً بك في Flutter')),
                );
              }
            }
        """.trimIndent()
        val lessonResult = DartPracticeEvaluator.evaluateCode(fb1, validLessonCode)
        assertTrue(lessonResult.feedbackAr, lessonResult.passed)

        val invalidLessonResult = DartPracticeEvaluator.evaluateCode(fb1, "int x = 5;")
        assertFalse(invalidLessonResult.passed)

        val fqb1 = FlutterCurriculum.levelQuizzes[LevelId.BEGINNER]!!.questions.first()
        val validQuizCode = """
            class InfoScreen extends StatelessWidget {
              const InfoScreen({super.key});
              @override
              Widget build(BuildContext context) {
                return const Scaffold(body: Center(child: Text('Flutter')));
              }
            }
        """.trimIndent()
        val quizResult = DartPracticeEvaluator.evaluateLevelQuestionCode(fqb1, validQuizCode)
        assertTrue(quizResult.feedbackAr, quizResult.passed)

        val beginnerProj = FlutterCurriculum.levelProjects[LevelId.BEGINNER]!!
        val validProjectCode = """
            class TasksScreen extends StatefulWidget {
              const TasksScreen({super.key});
              @override
              State<TasksScreen> createState() => _TasksScreenState();
            }
            class _TasksScreenState extends State<TasksScreen> {
              final List<String> items = ['دراسة Flutter'];
              void addItem() => setState(() => items.add('مشروع جديد'));
              @override
              Widget build(BuildContext context) {
                return Scaffold(
                  appBar: AppBar(title: const Text('مهامي')),
                  body: ListView.builder(
                    itemCount: items.length,
                    itemBuilder: (_, i) => Text(items[i]),
                  ),
                );
              }
            }
        """.trimIndent()
        val projResult = DartPracticeEvaluator.evaluateProjectCode(beginnerProj, validProjectCode)
        assertTrue(projResult.feedbackAr, projResult.passed)

        val capstoneResult = DartPracticeEvaluator.evaluateProjectCode(
            FlutterCurriculum.diplomaCapstone,
            FlutterCurriculum.diplomaCapstone.starterCode
        )
        assertTrue(capstoneResult.feedbackAr, capstoneResult.passed)
    }

    @Test
    fun flutterEvaluator_acceptsAll24LessonCodeExamplesAndExpandedQuizTasks() {
        FlutterCurriculum.allLessons.forEach { lesson ->
            val res = DartPracticeEvaluator.evaluateCode(lesson, lesson.codeExample)
            assertTrue("Lesson ${lesson.id} failed evaluation: ${res.feedbackAr}", res.passed)
        }

        val fqb5 = FlutterCurriculum.levelQuizzes[LevelId.BEGINNER]!!.questions.first { it.id == "fqb_5" }
        val fqb5Res = DartPracticeEvaluator.evaluateLevelQuestionCode(
            fqb5,
            """
                class ConfirmBtn extends StatelessWidget {
                  const ConfirmBtn({super.key});
                  @override
                  Widget build(BuildContext context) {
                    return ElevatedButton(
                      onPressed: () => showDialog(
                        context: context,
                        builder: (_) => const AlertDialog(title: Text('تأكيد')),
                      ),
                      child: const Text('حذف'),
                    );
                  }
                }
            """.trimIndent()
        )
        assertTrue(fqb5Res.feedbackAr, fqb5Res.passed)

        val fqi5 = FlutterCurriculum.levelQuizzes[LevelId.INTERMEDIATE]!!.questions.first { it.id == "fqi_5" }
        val fqi5Res = DartPracticeEvaluator.evaluateLevelQuestionCode(
            fqi5,
            """
                abstract class UserRepo {
                  Future<String> getName();
                }
                class LocalUserRepo implements UserRepo {
                  @override
                  Future<String> getName() async => 'Rawaj';
                }
                class UserService {
                  final UserRepo repo;
                  UserService(this.repo);
                }
            """.trimIndent()
        )
        assertTrue(fqi5Res.feedbackAr, fqi5Res.passed)

        val fqa5 = FlutterCurriculum.levelQuizzes[LevelId.ADVANCED]!!.questions.first { it.id == "fqa_5" }
        val fqa5Res = DartPracticeEvaluator.evaluateLevelQuestionCode(
            fqa5,
            """
                class RingPainter extends CustomPainter {
                  @override
                  void paint(Canvas canvas, Size size) {
                    canvas.drawCircle(size.center(Offset.zero), 20, Paint());
                  }
                  @override
                  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
                }
            """.trimIndent()
        )
        assertTrue(fqa5Res.feedbackAr, fqa5Res.passed)

        val fqa6 = FlutterCurriculum.levelQuizzes[LevelId.ADVANCED]!!.questions.first { it.id == "fqa_6" }
        val fqa6Res = DartPracticeEvaluator.evaluateLevelQuestionCode(
            fqa6,
            """
                class NativeBridge {
                  static const MethodChannel ch = MethodChannel('com.rawaj/device');
                  Future<int?> battery() => ch.invokeMethod<int>('getBattery');
                }
            """.trimIndent()
        )
        assertTrue(fqa6Res.feedbackAr, fqa6Res.passed)
    }

    @Test
    fun gamificationEngine_awardsFlutterXpAndUnlocksFlutterBadges() {
        val dartOnlySummary = GamificationEngine.evaluateSummary(
            completedLessons = allDartLessonIds,
            completedProjects = allDartProjectIds,
            passedLevelQuizzes = emptySet(),
            completedChallenges = emptySet(),
            storedStreakDays = 1,
            lastActivityEpochDay = 0L
        )
        assertFalse(dartOnlySummary.badges.first { it.id == "badge_flutter_pioneer" }.isUnlocked)
        assertFalse(dartOnlySummary.badges.first { it.id == "badge_flutter_graduate" }.isUnlocked)

        val fullFlutterSummary = GamificationEngine.evaluateSummary(
            completedLessons = allDartLessonIds + allFlutterLessonIds,
            completedProjects = allDartProjectIds + allFlutterProjectIds,
            passedLevelQuizzes = FlutterCurriculum.levelQuizzes.values.map { it.id }.toSet(),
            completedChallenges = emptySet(),
            storedStreakDays = 3,
            lastActivityEpochDay = 0L
        )
        assertTrue(fullFlutterSummary.totalXp > dartOnlySummary.totalXp)
        assertTrue(fullFlutterSummary.badges.first { it.id == "badge_flutter_pioneer" }.isUnlocked)
        assertTrue(fullFlutterSummary.badges.first { it.id == "badge_flutter_graduate" }.isUnlocked)
        assertEquals("معماري Flutter & Dart محترف", fullFlutterSummary.rankTitleAr)
    }
}
