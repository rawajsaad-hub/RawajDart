package com.example.data.curriculum

import org.json.JSONObject

enum class InterviewLevel(val id: String, val labelAr: String, val subtitleAr: String) {
    JUNIOR("junior", "مبتدئ (Junior)", "أساسيات اللغة والـ Widgets وإدارة الحالة المحلية"),
    MID("mid", "متوسط (Mid-Level)", "إدارة الحالة المتقدمة، الشبكات، التوجيه والتجاوب"),
    SENIOR("senior", "متقدم (Senior)", "المعمارية النظيفة، الأداء 120fps، المنصات الأصلية والأمان");

    companion object {
        fun fromId(raw: String?): InterviewLevel =
            entries.firstOrNull { it.id == raw } ?: JUNIOR
    }
}

enum class InterviewCategory(val id: String, val labelAr: String) {
    DART_CORE("dart_core", "أساسيات Dart 3"),
    FLUTTER_UI("flutter_ui", "واجهات وأداء Flutter"),
    STATE_ARCH("state_arch", "إدارة الحالة والمعمارية"),
    SYSTEM_RELEASE("system_release", "الشبكات والأمان والنشر")
}

enum class MockInterviewFocus(val id: String, val labelAr: String) {
    BOTH("both", "شامل (Dart & Flutter)"),
    FLUTTER("flutter", "Flutter فقط"),
    DART("dart", "Dart فقط")
}

data class InterviewQuestion(
    val id: String,
    val track: DiplomaTrack,
    val level: InterviewLevel,
    val category: InterviewCategory,
    val questionAr: String,
    val contextHintAr: String,
    val modelAnswerAr: String,
    val keyPointsAr: List<String>,
    val commonMistakeAr: String,
    val followUpQuestionAr: String,
    val codeExample: String? = null
)

data class InterviewAnswerEvaluation(
    val scoreOutOf10: Int,
    val verdictAr: String,
    val strengthsAr: List<String>,
    val missingPointsAr: List<String>,
    val improvedAnswerAr: String,
    val followUpQuestionAr: String
) {
    val isStrongPass: Boolean get() = scoreOutOf10 >= 7

    companion object {
        fun fromJson(json: JSONObject): InterviewAnswerEvaluation {
            val strengths = json.optJSONArray("strengthsAr")?.let { arr ->
                (0 until arr.length()).mapNotNull { idx -> arr.optString(idx).takeIf { it.isNotBlank() } }
            }.orEmpty()
            val missing = json.optJSONArray("missingPointsAr")?.let { arr ->
                (0 until arr.length()).mapNotNull { idx -> arr.optString(idx).takeIf { it.isNotBlank() } }
            }.orEmpty()
            return InterviewAnswerEvaluation(
                scoreOutOf10 = json.optInt("scoreOutOf10", 5).coerceIn(0, 10),
                verdictAr = json.optString("verdictAr").ifBlank { "إجابة جيدة تحتاج لمزيد من التفصيل العملي." },
                strengthsAr = strengths,
                missingPointsAr = missing,
                improvedAnswerAr = json.optString("improvedAnswerAr").ifBlank { "" },
                followUpQuestionAr = json.optString("followUpQuestionAr").ifBlank { "" }
            )
        }
    }
}

data class MockInterviewMessage(
    val id: String,
    val isInterviewer: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class MockInterviewReport(
    val overallScore: Int,
    val readinessLabelAr: String,
    val summaryAr: String,
    val strongAreasAr: List<String>,
    val improvementAreasAr: List<String>,
    val actionPlanAr: List<String>
) {
    companion object {
        fun fromJson(json: JSONObject): MockInterviewReport {
            fun readList(key: String): List<String> =
                json.optJSONArray(key)?.let { arr ->
                    (0 until arr.length()).mapNotNull { idx -> arr.optString(idx).takeIf { it.isNotBlank() } }
                }.orEmpty()

            return MockInterviewReport(
                overallScore = json.optInt("overallScore", 65).coerceIn(0, 100),
                readinessLabelAr = json.optString("readinessLabelAr").ifBlank { "جاهزية جيدة للمقابلة" },
                summaryAr = json.optString("summaryAr").ifBlank { "قدّمت أداءً متوازناً خلال المقابلة التجريبية." },
                strongAreasAr = readList("strongAreasAr"),
                improvementAreasAr = readList("improvementAreasAr"),
                actionPlanAr = readList("actionPlanAr")
            )
        }
    }
}
