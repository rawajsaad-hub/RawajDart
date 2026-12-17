package com.example.data.registration

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

object AcademicTranscriptPdfRenderer {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun renderToBytes(context: Context, report: AcademicTranscriptReport): ByteArray {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)

        drawTranscriptPage(context, page.canvas, report)

        document.finishPage(page)
        val out = ByteArrayOutputStream()
        document.writeTo(out)
        document.close()
        return out.toByteArray()
    }

    fun writeToCacheFile(context: Context, report: AcademicTranscriptReport): File {
        val bytes = renderToBytes(context, report)
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, AcademicTranscriptEngine.buildTranscriptPdfFileName(report.username))
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }

    private fun drawTranscriptPage(
        context: Context,
        canvas: Canvas,
        report: AcademicTranscriptReport
    ) {
        val cairoRegular = runCatching {
            ResourcesCompat.getFont(context, R.font.cairo)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val cairoBold = Typeface.create(cairoRegular, Typeface.BOLD)

        // Background
        canvas.drawColor(Color.parseColor("#FFFCF8"))

        // Outer frame border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D98A1A")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRoundRect(RectF(20f, 20f, PAGE_WIDTH - 20f, PAGE_HEIGHT - 20f), 14f, 14f, borderPaint)

        // Header banner (Deep Plum gradient)
        val headerRect = RectF(28f, 28f, PAGE_WIDTH - 28f, 126f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                headerRect.left,
                headerRect.top,
                headerRect.right,
                headerRect.bottom,
                Color.parseColor("#2A0F33"),
                Color.parseColor("#5A1D6D"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 12f, 12f, headerPaint)

        val headerTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = cairoBold
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("أكاديمية Rawaj Dart — كشف الدرجات والأداء الأكاديمي", PAGE_WIDTH - 46f, 64f, headerTitlePaint)

        val headerSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F5D08A")
            textSize = 11f
            typeface = cairoRegular
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            "Official Academic Transcript & Dart/Flutter Competency Report",
            PAGE_WIDTH - 46f,
            84f,
            headerSubPaint
        )
        canvas.drawText(
            "الرقم التسلسلي: ${report.transcriptSerial}   •   تاريخ الإصدار: ${report.issueDateLabel}",
            PAGE_WIDTH - 46f,
            106f,
            headerSubPaint
        )

        // Student Identity Box
        val idRect = RectF(28f, 140f, PAGE_WIDTH - 28f, 248f)
        val cardFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val cardStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E3D7EA")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(idRect, 10f, 10f, cardFillPaint)
        canvas.drawRoundRect(idRect, 10f, 10f, cardStrokePaint)

        val sectionHeadingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4A145B")
            textSize = 12.5f
            typeface = cairoBold
            textAlign = Paint.Align.RIGHT
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#23192B")
            textSize = 11f
            typeface = cairoRegular
            textAlign = Paint.Align.RIGHT
        }
        val bodyBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#23192B")
            textSize = 11.5f
            typeface = cairoBold
            textAlign = Paint.Align.RIGHT
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6B5B75")
            textSize = 10f
            typeface = cairoRegular
            textAlign = Paint.Align.RIGHT
        }

        canvas.drawText("بيانات الطالب الأكاديمية", PAGE_WIDTH - 44f, 162f, sectionHeadingPaint)
        canvas.drawText("الاسم: ${report.studentNameAr}", PAGE_WIDTH - 44f, 184f, bodyBoldPaint)
        if (report.studentNameEn.isNotBlank()) {
            canvas.drawText("Name (EN): ${report.studentNameEn}", PAGE_WIDTH - 44f, 202f, mutedPaint)
        }
        canvas.drawText(
            "اسم المستخدم الفريد: ${report.username}   |   التخصص: ${report.specialization}",
            PAGE_WIDTH - 44f,
            220f,
            bodyPaint
        )
        canvas.drawText(
            "حالة القيد: ${report.approvalStatus.labelAr}   |   التقدير العام: ${report.honorStandingAr} (${report.overallPercent}%)",
            PAGE_WIDTH - 44f,
            238f,
            bodyBoldPaint
        )

        // Summary KPI Strip (4 boxes)
        val kpiTop = 260f
        val kpiBottom = 324f
        val kpiWidth = (PAGE_WIDTH - 56f - 24f) / 4f
        val kpis = listOf(
            "الدروس المنجزة" to "${report.totalCompletedLessons} / ${report.totalLessons}",
            "المشاريع العملية" to "${report.totalCompletedProjects} / ${report.totalProjects}",
            "الاختبارات" to "${report.passedQuizzesCount} / ${report.totalQuizzesCount}",
            "الجاهزية / XP" to "${report.overallReadinessPercent}% • ${report.totalXp} XP"
        )
        kpis.forEachIndexed { idx, (label, value) ->
            val left = 28f + idx * (kpiWidth + 8f)
            val rect = RectF(left, kpiTop, left + kpiWidth, kpiBottom)
            val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#F8F2FB")
            }
            canvas.drawRoundRect(rect, 8f, 8f, bg)
            canvas.drawRoundRect(rect, 8f, 8f, cardStrokePaint)

            val centerValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4A145B")
                textSize = 11.5f
                typeface = cairoBold
                textAlign = Paint.Align.CENTER
            }
            val centerLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#6B5B75")
                textSize = 9.5f
                typeface = cairoRegular
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(value, rect.centerX(), kpiTop + 30f, centerValuePaint)
            canvas.drawText(label, rect.centerX(), kpiTop + 49f, centerLabelPaint)
        }

        // Curriculum Progress Table (Dart + Flutter Levels)
        var cursorY = 348f
        canvas.drawText("تفصيل المنجزات حسب المسار والمستوى (Dart & Flutter)", PAGE_WIDTH - 32f, cursorY, sectionHeadingPaint)
        cursorY += 14f

        val allLevels = report.dartLevels + report.flutterLevels
        val trackBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EFE7F4")
        }
        val dartBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#5A1D6D")
        }
        val flutterBarPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0097A7")
        }

        allLevels.forEach { level ->
            val rowRect = RectF(28f, cursorY, PAGE_WIDTH - 28f, cursorY + 38f)
            canvas.drawRoundRect(rowRect, 7f, 7f, cardFillPaint)
            canvas.drawRoundRect(rowRect, 7f, 7f, cardStrokePaint)

            canvas.drawText(level.titleAr, PAGE_WIDTH - 40f, cursorY + 15f, bodyBoldPaint)
            val statusSummary = buildString {
                append("دروس: ${level.completedLessons}/${level.totalLessons}")
                append("  •  المشروع: ${if (level.projectCompleted) "مكتمل ✓" else "قيد العمل"}")
                append("  •  الاختبار: ${if (level.quizPassed) "ناجح ✓" else "غير مجتاز"}")
            }
            canvas.drawText(statusSummary, PAGE_WIDTH - 40f, cursorY + 31f, mutedPaint)

            // Progress bar on left side
            val barLeft = 42f
            val barWidth = 148f
            val barTop = cursorY + 14f
            canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + barWidth, barTop + 8f), 4f, 4f, trackBgPaint)
            val fillWidth = (barWidth * (level.completionPercent / 100f)).coerceIn(0f, barWidth)
            if (fillWidth > 0f) {
                val fillPaint = if (level.titleAr.startsWith("Flutter")) flutterBarPaint else dartBarPaint
                canvas.drawRoundRect(RectF(barLeft, barTop, barLeft + fillWidth, barTop + 8f), 4f, 4f, fillPaint)
            }
            val pctPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4A145B")
                textSize = 9.5f
                typeface = cairoBold
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText("${level.completionPercent}%", barLeft, barTop + 21f, pctPaint)

            cursorY += 44f
        }

        // Capstone & Engagement Line
        cursorY += 4f
        val capstoneText =
            "مشروع تخرج Dart: ${if (report.dartCapstoneCompleted) "مكتمل ✓" else "قيد الإنجاز"}   •   " +
                "مشروع تخرج Flutter: ${if (report.flutterCapstoneCompleted) "مكتمل ✓" else "قيد الإنجاز"}   •   " +
                "المقابلات المتقنة: ${report.masteredInterviewCount}   •   الشارات: ${report.unlockedBadgesCount}/${report.totalBadgesCount}"
        canvas.drawText(capstoneText, PAGE_WIDTH - 32f, cursorY + 12f, mutedPaint)

        // Bottom Verification Footer with Scannable QR Code
        val footerTop = 678f
        val footerRect = RectF(28f, footerTop, PAGE_WIDTH - 28f, PAGE_HEIGHT - 34f)
        val footerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FBF7FE")
        }
        canvas.drawRoundRect(footerRect, 10f, 10f, footerBg)
        canvas.drawRoundRect(footerRect, 10f, 10f, cardStrokePaint)

        val qrBitmap = runCatching {
            StudentIdQrCodec.renderQrBitmap(
                content = report.verificationQrPayload,
                sizePx = 220,
                darkColor = Color.parseColor("#2A0F33"),
                lightColor = Color.WHITE
            )
        }.getOrNull()
        if (qrBitmap != null) {
            val qrDest = RectF(42f, footerTop + 14f, 144f, footerTop + 116f)
            canvas.drawBitmap(qrBitmap, null, qrDest, null)
            qrBitmap.recycle()
        }

        canvas.drawText("ختم التحقق الرقمي (QR Verification Seal)", PAGE_WIDTH - 44f, footerTop + 30f, sectionHeadingPaint)
        canvas.drawText(
            "امسح الرمز عبر بوابة إدارة Rawaj Dart للتحقق الفوري من صحة الكشف وحالة القيد.",
            PAGE_WIDTH - 44f,
            footerTop + 52f,
            bodyPaint
        )
        canvas.drawText(
            "الرتبة الحالية: ${report.rankTitleAr}  •  السلسلة: ${report.streakDays} يوم",
            PAGE_WIDTH - 44f,
            footerTop + 72f,
            mutedPaint
        )
        val codeSealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#15805D")
            textSize = 9.5f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(report.verificationQrPayload, PAGE_WIDTH - 44f, footerTop + 98f, codeSealPaint)
    }
}
