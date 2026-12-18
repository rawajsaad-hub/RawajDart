package com.example.data.curriculum

internal val pythonIntermediateLessonsPart1: List<DartLesson> = listOf(
    DartLesson(
        id = "py_i1",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 1,
        title = "البرمجة كائنية التوجه الاحترافية (OOP, @property, @classmethod)",
        subtitle = "تصميم الأصناف، التغليف بـ @property، طرق الصنف المصنعية @classmethod و @staticmethod، وخصائص الصنف مقابل الكائن",
        durationMinutes = 30,
        coreConcept = "تُبنى البرمجة كائنية التوجه في Python على البساطة والمرونة؛ فلا تحتاج إلى كتابة getters/setters روتينية بفضل @property، وتسمح ببناء مُنشئات بديلة أنيقة عبر @classmethod مع الفصل الواضح بين حالة الكائن وحالة الصنف.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "تشريح الصنف: __init__ و self وخصائص الصنف مقابل الكائن",
                explanation = "يمثّل self الكائن الحالي، وتُنشأ خصائصه الفريدة داخل __init__. أما المتغيرات المعرّفة مباشرة في جسم الصنف فهي مشتركة بين كل الكائنات؛ احذر من وضع قائمة قابلة للتعديل كخاصية صنف وإلا تقاسمتها جميع الكائنات!",
                tip = "استخدم الشرطة السفلية الواحدة _balance للإشارة إلى خاصية داخلية محمية بالاتفاق، والشرطتين __secret لتفعيل Name Mangling عند الحاجة لمنع التصادم في الوراثة."
            ),
            DeepDiveSection(
                title = "التغليف الحديث عبر @property و @x.setter",
                explanation = "بدلاً من إجبار المستدعين على استدعاء get_balance()/set_balance()، ابدأ بسمة عادية، وعندما تحتاج للتحقق أو الحساب المشتق حوّلها إلى @property دون كسر أي كود يقرأ obj.balance!",
                tip = "استخدم @property للقراءة فقط للخصائص المشتقة مثل full_name أو completion_rate."
            ),
            DeepDiveSection(
                title = "المُنشئات البديلة عبر @classmethod (Factory Methods)",
                explanation = "تستقبل دالة @classmethod الصنف نفسه (cls) بدلاً من الكائن، مما يمكّنك من بناء طرق إنشاء معبّرة مثل Student.from_dict(payload) أو Student.from_csv_row(line) تعمل بسلاسة حتى مع الأصناف الفرعية الموروثة.",
                tip = "استدعِ cls(...) داخل @classmethod وليس اسم الصنف الثابت حتى تدعم الوراثة بشكل صحيح."
            ),
            DeepDiveSection(
                title = "الفرق بين @staticmethod و @classmethod والدوال المستقلة",
                explanation = "لا تستقبل @staticmethod لا self ولا cls وتُستخدم لوظيفة مساعدة مرتبطة منطقياً بنطاق الصنف (مثل التحقق من صيغة معرّف الطالب). وإذا لم تكن مرتبطة بالصنف فضعها كدالة مستقلة في الوحدة.",
                tip = "تذكّر: التغليف الجيد يحمي ثوابت الكائن (Invariants) بحيث لا يمكن لأي كائن أن يدخل في حالة غير صالحة."
            ),
            DeepDiveSection(
                title = "التحقق الدفاعي داخل المنشئ والخواص",
                explanation = "تحقّق من صحة البيانات فور دخولها (مثل منع الرصيد السالب أو الاسم الفارغ) بإطلاق ValueError واضحة داخل __init__ أو setter؛ هكذا يثق بقية التطبيق أن كل كائن موجود سليم دائماً.",
                tip = "تجنب القيام بعمليات شبكة أو قراءة ملفات ثقيلة داخل __init__؛ افصلها في دالة مصنعية واضحة."
            )
        ),
        codeExample = """
class StudentWallet:
    currency: str = "نقطة"

    def __init__(self, owner: str, initial_xp: int = 0) -> None:
        self.owner = owner.strip()
        self._xp = 0
        self.xp = initial_xp

    @property
    def xp(self) -> int:
        return self._xp

    @xp.setter
    def xp(self, value: int) -> None:
        if value < 0:
            raise ValueError("لا يمكن أن تكون نقاط الخبرة سالبة")
        self._xp = value

    @classmethod
    def from_record(cls, data: dict[str, object]) -> "StudentWallet":
        return cls(str(data["owner"]), int(data.get("xp", 0)))

wallet = StudentWallet.from_record({"owner": "طارق", "xp": 250})
wallet.xp += 100
print(f"{wallet.owner}: {wallet.xp} {wallet.currency}")
        """.trimIndent(),
        expectedOutput = "طارق: 350 نقطة",
        quiz = LessonQuiz(
            question = "ما الاستخدام الأمثل لمزخرف @classmethod في أصناف Python؟",
            options = listOf(
                "إنشاء طرق مصنعية بديلة (مثل from_dict أو from_json) تستقبل الصنف cls وتدعم الوراثة",
                "منع إنشاء أي كائنات من الصنف",
                "تسريع الحلقات الحسابية 10 مرات",
                "إخفاء جميع خصائص الصنف عن التصحيح"
            ),
            correctIndex = 0,
            explanationAr = "@classmethod تمرّر الصنف cls كأول معامل، مما يجعلها مثالية للمُنشئات البديلة القابلة للتوريث."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i2",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 2,
        title = "الوراثة والتركيب والواجهات المجردة (Inheritance, ABC & Protocol)",
        subtitle = "super() وترتيب MRO، الأصناف المجردة abc.ABC، التنميط الهيكلي typing.Protocol، وتفضيل التركيب على الوراثة",
        durationMinutes = 30,
        coreConcept = "تدعم Python الوراثة المفردة والمتعددة وفق خوارزمية C3 Linearization (MRO)، لكن التصميم الحديث يفضّل التركيب (Composition) وتحديد العقود عبر abc.ABC أو الواجهات الهيكلية typing.Protocol (Duck Typing الآمن).",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "استخدام super() الصحيح وفهم ترتيب البحث MRO",
                explanation = "تُفوّض super() الاستدعاء إلى الصنف التالي في سلسلة Method Resolution Order (يمكن فحصها عبر MyClass.mro()). هذا يضمن في الوراثة المتعددة والـ Mixins عدم استدعاء مُنشئ الصنف الأساسي مرتين (مشكلة الماسة Diamond Problem).",
                tip = "لا تستدعِ Parent.__init__(self) مباشرةً؛ استخدم super().__init__(...) دائماً."
            ),
            DeepDiveSection(
                title = "الأصناف والطرق المجردة عبر abc.ABC و @abstractmethod",
                explanation = "عند بناء قاعدة مشتركة لعائلة أصناف (مثل بوابات الدفع أو مزوّدي الإشعارات)، ورّث من ABC وضع @abstractmethod على الطرق الإلزامية، فيمنع المفسّر إنشاء أي كائن من صنف فرعي نسي تنفيذها.",
                tip = "يمكن للـ ABC أن يضم طرقاً مشتركة منفّذة (Template Method Pattern) بجانب الطرق المجردة."
            ),
            DeepDiveSection(
                title = "العقود المرنة بـ typing.Protocol (Structural Subtyping)",
                explanation = "على عكس ABC التي تتطلب وراثة صريحة، يتيح typing.Protocol تعريف واجهة هيكلية: أي صنف يمتلك الدالة المطلوبة بالتوقيع نفسه يُقبل تلقائياً لدى مدقق الأنواع دون أي وراثة! هذا هو Duck Typing الرسمي والآمن في Python.",
                tip = "فضّل Protocol في طبقات الخدمة والمستودعات لتسهيل حقن البدائل الوهمية (Fakes) في الاختبارات."
            ),
            DeepDiveSection(
                title = "قاعدة التصميم الذهبية: التركيب قبل الوراثة (Composition over Inheritance)",
                explanation = "الوراثة تعبّر عن علاقة «هو نوع من» (is-a) وتُنشئ ارتباطاً وثيقاً هشّاً. أما التركيب (has-a) — بتمرير مكونات متخصصة عبر __init__ — فيمنحك مرونة فائقة لتبديل السلوك في وقت التشغيل دون شجرة وراثة معقدة.",
                tip = "إذا تجاوز عمق شجرة الوراثة مستويين، أعد التفكير في استبدالها بالتركيب مع Protocol."
            ),
            DeepDiveSection(
                title = "استخدام Mixins بحذر لإضافة قدرات صغيرة مشتركة",
                explanation = "الـ Mixin صنف صغير بلا حالة مستقلة يضيف سلوكاً واحداً محدداً (مثل JsonSerializableMixin). ضع الـ Mixin دائماً على يسار الصنف الأب في قائمة الوراثة وحافظ عليه صغيراً وخالياً من التعارضات.",
                tip = "وسّع الـ Protocol بمزخرف @runtime_checkable إذا احتجت لفحصه وقت التشغيل بـ isinstance()."
            )
        ),
        codeExample = """
from typing import Protocol

class Notifier(Protocol):
    def send(self, recipient: str, message: str) -> str: ...

class EmailNotifier:
    def send(self, recipient: str, message: str) -> str:
        return f"[Email -> {recipient}] {message}"

class CourseService:
    def __init__(self, notifier: Notifier) -> None:
        self._notifier = notifier  # التركيب بحقن الاعتماديات

    def enroll(self, student_email: str, course: str) -> str:
        return self._notifier.send(student_email, f"تم تسجيلك في {course}")

service = CourseService(EmailNotifier())
print(service.enroll("sara@rawaj.edu", "دبلوم بايثون"))
        """.trimIndent(),
        expectedOutput = "[Email -> sara@rawaj.edu] تم تسجيلك في دبلوم بايثون",
        quiz = LessonQuiz(
            question = "ما الفرق الأساسي بين typing.Protocol و abc.ABC في تصميم واجهات Python؟",
            options = listOf(
                "Protocol يعتمد التطابق الهيكلي دون الحاجة للوراثة الصريحة، بينما ABC يتطلب وراثة الصنف الفرعي منه",
                "Protocol أبطأ ولا يدعم الدوال",
                "ABC يعمل فقط مع القوائم",
                "لا يمكن استخدام Protocol مع Type Hints"
            ),
            correctIndex = 0,
            explanationAr = "Protocol يوفر Structural Subtyping (Duck Typing آمن)، بينما ABC يفرض وراثة صريحة وقت التشغيل."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i3",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 3,
        title = "الأصناف البيانية والدوال السحرية و Enum (Dataclasses & Data Model)",
        subtitle = "@dataclass(frozen=True, slots=True)، field(default_factory)، الدوال السحرية __repr__/__eq__/__len__ و Enum",
        durationMinutes = 30,
        coreConcept = "يختصر مزخرف @dataclass كتابة أصناف البيانات النمطية بتوليد __init__ و __repr__ و __eq__ تلقائياً، بينما يمنحك نموذج بيانات Python (Dunder Methods) القدرة على دمج أصنافك بسلاسة مع len() و in و + و sorted().",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "قوة @dataclass مع frozen=True و slots=True و kw_only=True",
                explanation = "يولّد @dataclass طرق الكائن تلقائياً من تلميحات الأنواع. وإضافة frozen=True تجعل الكائن ثابتاً وقابلاً للتجزئة (Hashable)، و slots=True توفر نحو 40% من الذاكرة وتسرّع الوصول للخصائص، و kw_only=True تفرض تمرير الحقول بالاسم للوضوح.",
                tip = "استخدم field(default_factory=list) للحقول القابلة للتعديل داخل dataclass تماماً لتفادي مشاركة القائمة."
            ),
            DeepDiveSection(
                title = "التحقق والحقول المشتقة داخل __post_init__",
                explanation = "تُستدعى الدالة __post_init__(self) مباشرةً بعد __init__ المولّدة، وهي المكان المثالي للتحقق من قواعد النطاق أو حساب حقول مشتقة. ومع frozen=True يمكن تعيين حقل مشتق عبر object.__setattr__(self, ...).",
                tip = "استخدم dataclasses.replace(obj, field=new_val) لإنشاء نسخة معدّلة من كائن frozen بأناقة وظيفية."
            ),
            DeepDiveSection(
                title = "الفرق بين __repr__ (للمطورين) و __str__ (للمستخدمين)",
                explanation = "تعيد __repr__ تمثيلاً تقنياً دقيقاً غير غامض (يفضّل أن يكون صالحاً لإعادة إنشاء الكائن) وتظهر في السجلات والقوائم، بينما تعيد __str__ نصاً مقروءاً للمستخدم عند استدعاء print(). إذا نفّذت واحدة فقط فابدأ بـ __repr__.",
                tip = "تذكّر أن __eq__ مخصّصة للمقارنة القيمية؛ وعند تنفيذ __eq__ يدوياً على كائن قابل للتعديل تعطل Python __hash__ تلقائياً."
            ),
            DeepDiveSection(
                title = "دعم العوامل والحاويات عبر الدوال السحرية (Dunder Methods)",
                explanation = "تنفيذ __len__ و __contains__ و __iter__ و __getitem__ يجعل صنفك يتصرف كحاوية أصلية في Python، وتنفيذ __add__ و __lt__ يتيح الجمع والمقارنة والفرز الطبيعي (أو @functools.total_ordering لتوليد بقية المقارنات).",
                tip = "أعد القيمة الخاصة NotImplemented (وليس إطلاق خطأ) في __add__ و __eq__ عند مصادفة نوع غير مدعوم."
            ),
            DeepDiveSection(
                title = "القيم المعدودة الآمنة مع Enum و StrEnum (Python 3.11+)",
                explanation = "استبدل النصوص السحرية مثل \"approved\" و \"pending\" بصنف Enum أو StrEnum (يرث من str و Enum معاً لتسلسل JSON السلس)، مما يمنع الأخطاء الإملائية ويدعم مطابقة match/case بكمال.",
                tip = "استخدم enum.auto() لتوليد قيم متسلسلة أو نصية تلقائياً دون تكرار."
            )
        ),
        codeExample = """
from dataclasses import dataclass, field, replace
from enum import StrEnum

class TrackLevel(StrEnum):
    BEGINNER = "beginner"
    INTERMEDIATE = "intermediate"
    ADVANCED = "advanced"

@dataclass(frozen=True, slots=True)
class LessonCard:
    code: str
    title: str
    level: TrackLevel
    tags: tuple[str, ...] = field(default_factory=tuple)

    def __post_init__(self) -> None:
        if not self.title.strip():
            raise ValueError("عنوان الدرس مطلوب")

card = LessonCard("py_i3", "الأصناف البيانية", TrackLevel.INTERMEDIATE, ("oop", "dataclass"))
upgraded = replace(card, level=TrackLevel.ADVANCED)
print(card)
print("النسخة المحدثة:", upgraded.level)
        """.trimIndent(),
        expectedOutput = "LessonCard(code='py_i3', title='الأصناف البيانية', level=<TrackLevel.INTERMEDIATE: 'intermediate'>, tags=('oop', 'dataclass'))\nالنسخة المحدثة: advanced",
        quiz = LessonQuiz(
            question = "ماذا يمنحك الخياران frozen=True و slots=True على مزخرف @dataclass في Python 3.10+؟",
            options = listOf(
                "كائنات ثابتة غير قابلة للتعديل (وقابلة للتجزئة) مع توفير ملحوظ للذاكرة ومنع إضافة خصائص عشوائية",
                "تحويل الصنف إلى قاموس عادي قابل للتعديل",
                "تشفير خصائص الكائن تلقائياً",
                "منع استخدام __post_init__"
            ),
            correctIndex = 0,
            explanationAr = "frozen=True يفرض الثبات ويدعم التجزئة، و slots=True يلغي __dict__ لكل كائن مما يقلل استهلاك الذاكرة."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i4",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 4,
        title = "الوحدات والحزم والبيئات الافتراضية (Modules, Packages, venv & pyproject.toml)",
        subtitle = "نظام الاستيراد import، حارس __name__ == \"__main__\"، عزل الاعتماديات بـ venv، وهيكل pyproject.toml الحديث",
        durationMinutes = 25,
        coreConcept = "تنظيم مشروع Python الكبير إلى وحدات وحزم معزولة داخل بيئة افتراضية (venv) وملف pyproject.toml قياسي يمنع تضارب الإصدارات بين المشاريع ويجعل شيفرتك قابلة للتثبيت والاختبار والنشر الاحترافي.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الوحدات (Modules) والحزم (Packages) والاستيراد النظيف",
                explanation = "كل ملف .py هو وحدة، وكل مجلد يجمع وحدات مع __init__.py هو حزمة. فضّل الاستيراد الصريح مثل from academy.grading import calculate_gpa وتجنب from module import * لأنها تلوّث النطاق وتُخفي مصدر الرموز.",
                tip = "استخدم __all__ = [\"PublicClass\", \"public_fn\"] داخل الوحدة لتعريف الواجهة العامة بوضوح."
            ),
            DeepDiveSection(
                title = "حارس نقطة الدخول if __name__ == \"__main__\":",
                explanation = "عند تشغيل الملف مباشرةً تكون __name__ تساوي \"__main__\"، أما عند استيراده كوحدة فتساوي اسم الوحدة. وضع كود التشغيل التجريبي داخل هذا الحارس يمنع تنفيذه بالخطأ عند استيراد الدوال في الاختبارات أو ملفات أخرى.",
                tip = "ضع منطق البداية في دالة main() واستدعها داخل الحارس لسهولة اختبارها واستدعائها كأمر CLI."
            ),
            DeepDiveSection(
                title = "البيئات الافتراضية (venv) وعزل اعتماديات كل مشروع",
                explanation = "لا تثبّت حزم المشاريع في بايثون النظام العام! أنشئ بيئة معزولة لكل مشروع عبر python -m venv .venv ثم فعّلها وثبّت الحزم داخلها، وأضف .venv/ إلى .gitignore.",
                tip = "ثبّت إصدارات الاعتماديات الدقيقة في ملف قفل (lockfile) لضمان تطابق بيئة التطوير مع الإنتاج."
            ),
            DeepDiveSection(
                title = "المعيار الحديث pyproject.toml بدلاً من setup.py",
                explanation = "يجمع ملف pyproject.toml (PEP 621) بيانات المشروع والاعتماديات وإعدادات الأدوات (pytest و ruff و mypy) في ملف واحد مقروء وموحد تدعمه أدوات التغليف الحديثة مثل pip و uv و Hatch و Poetry.",
                tip = "اعتماد هيكل src/ (مثل src/my_app/ و tests/) يمنع استيراد الملفات المحلية عن طريق الخطأ بدلاً من الحزمة المثبّتة."
            ),
            DeepDiveSection(
                title = "تجنب الاستيراد الدائري (Circular Imports)",
                explanation = "يحدث الاستيراد الدائري عندما يستورد a.py الملف b.py بينما يستورد b.py الملف a.py. الحل المعماري النظيف هو استخراج النماذج المشتركة إلى ملف ثالث (models.py)، أو استخدام if TYPE_CHECKING: للأنواع التي نحتاجها وقت الفحص فقط.",
                tip = "تساعد from __future__ import annotations على تأجيل تقييم تلميحات الأنواع وحل التبعيات الأمامية."
            )
        ),
        codeExample = """
# مثال وحدة منظّمة بـ __all__ وحارس نقطة الدخول
from __future__ import annotations

__all__ = ["calculate_average"]

def calculate_average(scores: list[float]) -> float:
    if not scores:
        return 0.0
    return sum(scores) / len(scores)

def main() -> None:
    avg = calculate_average([92.5, 88.0, 95.5])
    print(f"المعدل التراكمي: {avg:.2f}")

if __name__ == "__main__":
    main()
        """.trimIndent(),
        expectedOutput = "المعدل التراكمي: 92.00",
        quiz = LessonQuiz(
            question = "لماذا نضع كود التشغيل الرئيسي داخل الشرط if __name__ == \"__main__\": في ملفات Python؟",
            options = listOf(
                "حتى يُنفَّذ فقط عند تشغيل الملف مباشرةً ولا يُنفَّذ تلقائياً عند استيراده كوحدة في ملف آخر",
                "لأنه شرط إلزامي لتشغيل أي دالة def في Python",
                "لتسريع استيراد المكتبات القياسية",
                "لإنشاء بيئة افتراضية venv تلقائياً"
            ),
            correctIndex = 0,
            explanationAr = "عند استيراد الملف تصبح __name__ مساوية لاسم الوحدة لا \"__main__\"، فيحمي الحارس الكود من التنفيذ غير المقصود."
        ),
        track = DiplomaTrack.PYTHON
    ),
    DartLesson(
        id = "py_i5",
        levelId = LevelId.INTERMEDIATE,
        orderInLevel = 5,
        title = "المولّدات والمكرّرات وخطوط معالجة البيانات (Generators & itertools)",
        subtitle = "بروتوكول __iter__/__next__، الدالة الكسولة yield و yield from، خطوط الأنابيب، ومكتبة itertools",
        durationMinutes = 30,
        coreConcept = "تُمكّنك المولّدات (Generators) عبر الكلمة المفتاحية yield من معالجة ملفات السجلات الضخمة وتدفقات البيانات اللانهائية باستهلاك ذاكرة شبه معدوم عبر إيقاف الدالة واستئنافها عند كل عنصر.",
        deepDiveSections = listOf(
            DeepDiveSection(
                title = "الفرق بين Iterable (قابل للتكرار) و Iterator (مكرّر)",
                explanation = "الـ Iterable (مثل list) ينتج مكرّراً جديداً عند استدعاء iter(obj) ويمكن المرور عليه عدة مرات. أما الـ Iterator فيحمل حالة الموضع الحالي وينفّذ __next__() ويستنفد بعد تمريرة واحدة ويطلق StopIteration عند النهاية.",
                tip = "تذكّر أن المولّد يُستهلك مرة واحدة فقط؛ إذا أردت المرور عليه مرتين أعد استدعاء دالة المولّد."
            ),
            DeepDiveSection(
                title = "كيف تعمل yield داخلياً ولماذا توفّر الذاكرة؟",
                explanation = "عند استدعاء دالة تحتوي على yield لا يُنفَّذ جسمها فوراً بل تعيد كائن Generator. في كل مرة يُطلب next(gen) تعمل الدالة حتى أول yield، تُرجع القيمة، وتجمّد كامل متغيراتها المحلية حتى الطلب التالي!",
                tip = "استخدم yield لبناء دوال قراءة السجلات (Pagination / Streaming) بدلاً من تجميع كل الصفحات في قائمة واحدة."
            ),
            DeepDiveSection(
                title = "التفويض النظيف للمولّدات الفرعية عبر yield from",
                explanation = "بدلاً من كتابة for item in sub_gen(): yield item، تتيح الصيغة yield from sub_gen() تفويض الإنتاج مباشرة بكفاءة أعلى وبسطر واحد، وهي مثالية لاجتياز الأشجار وتسطيح القوائم المتداخلة.",
                tip = "استخدم yield from لتفكيك المولّدات المعقدة إلى دوال فرعية صغيرة وقابلة للاختبار."
            ),
            DeepDiveSection(
                title = "بناء خطوط أنابيب بيانات كسولة (Lazy Data Pipelines)",
                explanation = "يمكن ربط عدة مولّدات متتابعة: قراءة السطور → تصفية الأخطاء → استخراج الحقول → الحساب النهائي. يتدفق كل سجل عبر الخط بأكمله دون إنشاء أي قائمة وسيطة، مما يتيح معالجة ملفات بحجم 50 جيجابايت على حاسوب بذاكرة محدودة.",
                tip = "مرّر خط الأنابيب إلى itertools.islice(pipeline, 10) لاختبار أول 10 نتائج فقط لحظياً."
            ),
            DeepDiveSection(
                title = "كنوز مكتبة itertools القياسية",
                explanation = "توفر itertools أدوات مكتوبة بلغة C فائقة السرعة: islice (تقطيع المولّدات)، chain (دمج متكررات دون نسخ)، batched (تجميع في دفعات في Python 3.12!)، groupby (تجميع المتجاورات المرتبة)، و product/combinations.",
                tip = "لاحظ أن itertools.groupby تجمّع العناصر المتجاورة فقط؛ رتّب البيانات بنفس المفتاح أولاً قبل استخدامها."
            )
        ),
        codeExample = """
from itertools import islice

def stream_lessons(prefix: str):
    n = 1
    while True:
        yield f"{prefix}_{n}"
        n += 1

def filter_even_ids(ids):
    for item in ids:
        num = int(item.split("_")[1])
        if num % 2 == 0:
            yield item

pipeline = filter_even_ids(stream_lessons("py"))
first_four = list(islice(pipeline, 4))
print("أول 4 معرّفات زوجية من تدفق لانهائي:", first_four)
        """.trimIndent(),
        expectedOutput = "أول 4 معرّفات زوجية من تدفق لانهائي: ['py_2', 'py_4', 'py_6', 'py_8']",
        quiz = LessonQuiz(
            question = "ماذا يحدث عند استدعاء دالة Python تحتوي على الكلمة المفتاحية yield؟",
            options = listOf(
                "تعيد كائن مولّد (Generator) دون تنفيذ جسم الدالة حتى يُطلب العنصر الأول عبر next() أو حلقة for",
                "تُنفّذ الحلقة بالكامل وتعيد قائمة list بكل النتائج",
                "تشغّل الدالة في خيط منفصل تلقائياً",
                "تطلق StopIteration فوراً"
            ),
            correctIndex = 0,
            explanationAr = "استدعاء دالة مولّد ينشئ كائن Generator كسولاً يبدأ التنفيذ ويتوقف عند كل yield حسب الطلب."
        ),
        track = DiplomaTrack.PYTHON
    )
)
