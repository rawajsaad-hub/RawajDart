package com.example.data.curriculum

/**
 * Represents a single programming symbol/operator/syntax token with its Arabic function and example.
 */
data class ProgrammingSymbolEntry(
    val id: String,
    val track: DiplomaTrack,
    val symbol: String,
    val nameAr: String,
    val categoryAr: String,
    val functionAr: String,
    val usageExample: String
)

/**
 * Dedicated section of programming symbols belonging to one platform diploma.
 */
data class DiplomaSymbolsSection(
    val track: DiplomaTrack,
    val sectionTitleAr: String,
    val subtitleAr: String,
    val symbols: List<ProgrammingSymbolEntry>
)

/**
 * Central catalog housing dedicated programming-symbol sections for every diploma in the platform.
 */
object ProgrammingSymbolsCatalog {

    val sections: List<DiplomaSymbolsSection> = listOf(
        DiplomaSymbolsSection(
            track = DiplomaTrack.DART,
            sectionTitleAr = "رموز دبلوم Dart",
            subtitleAr = "رموز أمان القيم الفارغة (Null Safety)، الدوال المختصرة، السلاسل، والـ Cascade",
            symbols = ProgrammingSymbolsCatalogPart1.dartSymbols
        ),
        DiplomaSymbolsSection(
            track = DiplomaTrack.FLUTTER,
            sectionTitleAr = "رموز دبلوم Flutter",
            subtitleAr = "رموز بناء شجرة الواجهات (Widgets)، الأداء، التضمين الشرطي، والخصائص",
            symbols = ProgrammingSymbolsCatalogPart1.flutterSymbols
        ),
        DiplomaSymbolsSection(
            track = DiplomaTrack.KOTLIN,
            sectionTitleAr = "رموز دبلوم Kotlin",
            subtitleAr = "رموز الاستدعاء الآمن، معامل إلفيس، النطاقات، اللامبدا، والمراجع الدالية",
            symbols = ProgrammingSymbolsCatalogPart1.kotlinSymbols
        ),
        DiplomaSymbolsSection(
            track = DiplomaTrack.PYTHON,
            sectionTitleAr = "رموز دبلوم Python",
            subtitleAr = "رموز التكتّل، التقطيع، تفكيك المعاملات، المزخرفات، وتلميحات الأنواع",
            symbols = ProgrammingSymbolsCatalogPart1.pythonSymbols
        ),
        DiplomaSymbolsSection(
            track = DiplomaTrack.HTML,
            sectionTitleAr = "رموز دبلوم HTML5",
            subtitleAr = "رموز الوسوم، السمات، التعليقات، الكيانات النصية، وروابط التنقل",
            symbols = ProgrammingSymbolsCatalogPart2.htmlSymbols
        ),
        DiplomaSymbolsSection(
            track = DiplomaTrack.CSS,
            sectionTitleAr = "رموز دبلوم CSS3",
            subtitleAr = "رموز المحددات، التوافق العلائقي، المتغيرات، القواعد المتقدمة، والتداخل",
            symbols = ProgrammingSymbolsCatalogPart2.cssSymbols
        ),
        DiplomaSymbolsSection(
            track = DiplomaTrack.BOOTSTRAP,
            sectionTitleAr = "رموز دبلوم Bootstrap 5",
            subtitleAr = "رموز نظام الشبكة، المسافات الداعمة لـ RTL، السمات التفاعلية، ومتغيرات الثيم",
            symbols = ProgrammingSymbolsCatalogPart2.bootstrapSymbols
        ),
        DiplomaSymbolsSection(
            track = DiplomaTrack.JAVASCRIPT,
            sectionTitleAr = "رموز دبلوم JavaScript",
            subtitleAr = "رموز ES6+ الحديثة: الدوال السهمية، التفكيك، الربط الاختياري، والحقول الخاصة",
            symbols = ProgrammingSymbolsCatalogPart2.javascriptSymbols
        )
    )

    val allSymbols: List<ProgrammingSymbolEntry> = sections.flatMap { it.symbols }

    fun sectionFor(track: DiplomaTrack): DiplomaSymbolsSection =
        sections.first { it.track == track }

    fun filterSections(
        selectedTrack: DiplomaTrack?,
        query: String
    ): List<DiplomaSymbolsSection> {
        val trimmed = query.trim().lowercase()
        val base = if (selectedTrack == null) sections else sections.filter { it.track == selectedTrack }
        if (trimmed.isEmpty()) return base
        return base.mapNotNull { section ->
            val matched = section.symbols.filter { entry ->
                entry.symbol.lowercase().contains(trimmed) ||
                    entry.nameAr.lowercase().contains(trimmed) ||
                    entry.categoryAr.lowercase().contains(trimmed) ||
                    entry.functionAr.lowercase().contains(trimmed) ||
                    entry.usageExample.lowercase().contains(trimmed) ||
                    section.track.cardTitleEn.lowercase().contains(trimmed) ||
                    section.track.shortTitleAr.lowercase().contains(trimmed)
            }
            if (matched.isEmpty()) null else section.copy(symbols = matched)
        }
    }
}
