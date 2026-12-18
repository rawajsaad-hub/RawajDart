package com.example.admin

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

object AdminAnalyticsPdfRenderer {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun renderToBytes(context: Context, report: AdminAcademyAnalyticsReport): ByteArray {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)

        drawReportPage(context, page.canvas, report)

        document.finishPage(page)
        val out = ByteArrayOutputStream()
        document.writeTo(out)
        document.close()
        return out.toByteArray()
    }

    private fun drawReportPage(
        context: Context,
        canvas: Canvas,
        report: AdminAcademyAnalyticsReport
    ) {
        val cairoRegular = runCatching {
            ResourcesCompat.getFont(context, R.font.cairo)
        }.getOrNull() ?: Typeface.SANS_SERIF
        val cairoBold = Typeface.create(cairoRegular, Typeface.BOLD)

        canvas.drawColor(Color.parseColor("#F8FAFC"))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawRoundRect(RectF(18f, 18f, PAGE_WIDTH - 18f, PAGE_HEIGHT - 18f), 14f, 14f, borderPaint)

        // Header banner (Admin Slate -> Emerald)
        val headerRect = RectF(28f, 28f, PAGE_WIDTH - 28f, 122f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                headerRect.left,
                headerRect.top,
                headerRect.right,
                headerRect.bottom,
                Color.parseColor("#183153"),
                Color.parseColor("#0D9488"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 12f, 12f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = cairoBold
            textAlign = Paint.Align.RIGHT
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCFBF1")
            textSize = 11f
            typeface = cairoRegular
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("أكاديمية Rawaj Dart — التقرير التنفيذي وتحليلات الأداء", PAGE_WIDTH - 46f, 62f, titlePaint)
        canvas.drawText("Admin Executive Analytics & Operations Report", PAGE_WIDTH - 46f, 82f, subPaint)
        canvas.drawText(
            "تاريخ التقرير: ${report.generatedDateLabel}   •   مؤشر صحة الأكاديمية: ${report.academyHealthScore}%",
            PAGE_WIDTH - 46f,
            104f,
            subPaint
        )

        val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val sectionTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#183153")
            textSize = 13f
            typeface = cairoBold
            textAlign = Paint.Align.RIGHT
        }
        val bodyRight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 11f
            typeface = cairoRegular
            textAlign = Paint.Align.RIGHT
        }
        val metricNum = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D9488")
            textSize = 18f
            typeface = cairoBold
            textAlign = Paint.Align.CENTER
        }
        val metricLbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 10f
            typeface = cairoRegular
            textAlign = Paint.Align.CENTER
        }

        // Row 1: 4 KPI Cards
        val kpis = listOf(
            "إجمالي الطلاب" to "${report.totalStudents}",
            "نسبة القبول" to "${report.approvalRatePercent}%",
            "استجابة الدعم" to "${report.supportResolutionRatePercent}%",
            "إشغال الورش" to "${report.workshopOccupancyPercent}%"
        )
        val kpiWidth = (PAGE_WIDTH - 56f - 24f) / 4f
        kpis.forEachIndexed { idx, (label, value) ->
            val left = 28f + idx * (kpiWidth + 8f)
            val rect = RectF(left, 138f, left + kpiWidth, 206f)
            canvas.drawRoundRect(rect, 10f, 10f, cardFill)
            canvas.drawRoundRect(rect, 10f, 10f, cardStroke)
            val cx = rect.centerX()
            canvas.drawText(value, cx, rect.top + 34f, metricNum)
            canvas.drawText(label, cx, rect.top + 54f, metricLbl)
        }

        // Section 2: Enrollment & Curriculum Summary
        val enrollRect = RectF(28f, 222f, PAGE_WIDTH - 28f, 344f)
        canvas.drawRoundRect(enrollRect, 10f, 10f, cardFill)
        canvas.drawRoundRect(enrollRect, 10f, 10f, cardStroke)
        canvas.drawText("ملخص التسجيل والتقدم الأكاديمي", PAGE_WIDTH - 44f, 248f, sectionTitle)
        canvas.drawText(
            "الطلاب المعتمدون: ${report.approvedStudents}   •   قيد المراجعة: ${report.pendingStudents}   •   مرفوض/مكرر: ${report.rejectedOrDuplicateStudents}",
            PAGE_WIDTH - 44f,
            274f,
            bodyRight
        )
        canvas.drawText(
            "متوسط الدروس المنجزة لكل طالب: ${report.avgLessonsPerStudent} من ${report.totalCurriculumLessons} درس   •   متوسط المشاريع: ${report.avgProjectsPerStudent}",
            PAGE_WIDTH - 44f,
            298f,
            bodyRight
        )
        canvas.drawText(
            "الطلاب أصحاب سلسلة نشاط (Streak): ${report.activeStreakStudentsCount}   •   المؤهلون للتخرج وإصدار الشهادة: ${report.graduationReadyCount}",
            PAGE_WIDTH - 44f,
            322f,
            bodyRight
        )

        // Section 3: Specializations Breakdown
        val specRect = RectF(28f, 360f, PAGE_WIDTH - 28f, 514f)
        canvas.drawRoundRect(specRect, 10f, 10f, cardFill)
        canvas.drawRoundRect(specRect, 10f, 10f, cardStroke)
        canvas.drawText("توزيع الطلاب حسب التخصصات", PAGE_WIDTH - 44f, 386f, sectionTitle)

        val barTrack = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        val barFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0D9488") }
        val specs = report.specializations.take(4)
        if (specs.isEmpty()) {
            canvas.drawText("لا توجد بيانات تخصصات مسجلة حتى الآن.", PAGE_WIDTH - 44f, 418f, bodyRight)
        } else {
            var y = 414f
            specs.forEach { spec ->
                canvas.drawText("${spec.nameAr} — ${spec.count} طالب (${spec.sharePercent}%)", PAGE_WIDTH - 44f, y, bodyRight)
                val barTop = y + 6f
                val trackRect = RectF(44f, barTop, PAGE_WIDTH - 44f, barTop + 7f)
                canvas.drawRoundRect(trackRect, 4f, 4f, barTrack)
                val fillW = (trackRect.width() * (spec.sharePercent / 100f)).coerceAtLeast(4f)
                val fillRect = RectF(trackRect.right - fillW, barTop, trackRect.right, barTop + 7f)
                canvas.drawRoundRect(fillRect, 4f, 4f, barFill)
                y += 26f
            }
        }

        // Section 4: Operations Pulse (Projects, Support, Workshops)
        val opsRect = RectF(28f, 530f, PAGE_WIDTH - 28f, 646f)
        canvas.drawRoundRect(opsRect, 10f, 10f, cardFill)
        canvas.drawRoundRect(opsRect, 10f, 10f, cardStroke)
        canvas.drawText("مؤشرات التشغيل والمشاريع والدعم والورش", PAGE_WIDTH - 44f, 556f, sectionTitle)
        canvas.drawText(
            "المشاريع التطبيقية: ${report.totalProjects} (متميز: ${report.featuredProjects} • عام: ${report.publicProjects} • يحتاج تعديل: ${report.needsRevisionProjects})",
            PAGE_WIDTH - 44f,
            582f,
            bodyRight
        )
        canvas.drawText(
            "مركز الدعم الأكاديمي: ${report.totalTickets} تذكرة (مفتوحة: ${report.openTickets} • تم الرد/إغلاق: ${report.answeredOrClosedTickets} • نسبة الإنجاز: ${report.supportResolutionRatePercent}%)",
            PAGE_WIDTH - 44f,
            606f,
            bodyRight
        )
        canvas.drawText(
            "الورش المباشرة: ${report.totalWorkshops} ورشة (نشطة: ${report.liveOrUpcomingWorkshops} • الحجوزات: ${report.totalWorkshopRsvps}/${report.totalWorkshopCapacity})",
            PAGE_WIDTH - 44f,
            630f,
            bodyRight
        )

        // Section 5: Top Active Students
        val topRect = RectF(28f, 662f, PAGE_WIDTH - 28f, 796f)
        canvas.drawRoundRect(topRect, 10f, 10f, cardFill)
        canvas.drawRoundRect(topRect, 10f, 10f, cardStroke)
        canvas.drawText("أبرز الطلاب نشاطاً وتقدماً في الدبلوم", PAGE_WIDTH - 44f, 688f, sectionTitle)
        val topList = report.topStudents.take(4)
        if (topList.isEmpty()) {
            canvas.drawText("لا توجد سجلات تقدم للطلاب بعد.", PAGE_WIDTH - 44f, 718f, bodyRight)
        } else {
            var ty = 714f
            topList.forEachIndexed { idx, student ->
                val tag = if (student.username.isNotBlank()) "(@${student.username})" else ""
                canvas.drawText(
                    "${idx + 1}. ${student.fullName} $tag — ${student.completedLessons} درس • ${student.completedProjects} مشروع • سلسلة ${student.streakDays} يوم",
                    PAGE_WIDTH - 44f,
                    ty,
                    bodyRight
                )
                ty += 22f
            }
        }

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 9.5f
            typeface = cairoRegular
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "صدر تلقائياً من بوابة إدارة Rawaj Dart المستقلة • ${report.generatedDateLabel}",
            PAGE_WIDTH / 2f,
            PAGE_HEIGHT - 28f,
            footerPaint
        )
    }
}
