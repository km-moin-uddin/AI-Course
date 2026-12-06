package com.aipath.app.data.content

import kotlinx.serialization.Serializable

// Data classes for app/src/main/assets/content (BUILD_SPEC.md section 6).
// Ids are language-neutral and never change once shipped.

/** `catalog.json`: structure and order, no user-facing text. */
@Serializable
data class Catalog(
    val version: Int,
    val pillars: List<CatalogPillar>,
    val tracks: List<CatalogTrack>,
) {
    fun track(id: String): CatalogTrack? = tracks.firstOrNull { it.id == id }
    fun lessonIds(): List<String> = tracks.flatMap { track -> track.lessons.map { it.id } }
    fun trackOfLesson(lessonId: String): CatalogTrack? =
        tracks.firstOrNull { track -> track.lessons.any { it.id == lessonId } }
}

@Serializable
data class CatalogPillar(
    val id: String,
    val order: Int,
    val tracks: List<String>,
)

@Serializable
data class CatalogTrack(
    val id: String,
    val pillar: String,
    val order: Int,
    val isFree: Boolean,
    val interests: List<String> = emptyList(),
    val lessons: List<CatalogLesson>,
)

@Serializable
data class CatalogLesson(
    val id: String,
    val minutes: Int,
    val level: String,
)

/** `{locale}/pillars.json` */
@Serializable
data class PillarText(
    val id: String,
    /** Short name used on Home and Path, e.g. "AI দিয়ে আয়". */
    val name: String,
    /** Onboarding goal card title and subtitle. */
    val goalTitle: String,
    val goalSubtitle: String,
)

/** `{locale}/tracks.json` */
@Serializable
data class TrackText(
    val id: String,
    val title: String,
    /** "What you will have at the end" line on the track card. */
    val outcome: String,
)

/** `{locale}/lessons/{id}.json` — the 12-part template (BUILD_SPEC.md 6.1, 6.4). */
@Serializable
data class Lesson(
    val id: String,
    val schema: Int,
    val title: String,
    /** Short line under the title on the Path screen. */
    val summary: String = "",
    val goal: String,
    val why: String = "",
    val steps: List<LessonStep>,
    /** 0-based index of the step that shows the prompt card; null when the lesson has no prompt. */
    val promptStep: Int? = null,
    val prompt: String? = null,
    val freePath: FreePath? = null,
    val paidPath: PaidPath? = null,
    val proTips: List<String> = emptyList(),
    val example: LessonExample? = null,
    val practice: List<String> = emptyList(),
    val quiz: List<QuizQuestion>,
    val outcomes: List<String> = emptyList(),
    val doneMessage: String = "",
    val earningLink: String = "",
    val nextLessonId: String? = null,
    val honesty: List<String> = emptyList(),
    /** True for placeholder lessons that are not fully written yet ("শীঘ্রই সম্পূর্ণ হবে"). */
    val isDraft: Boolean = false,
)

@Serializable
data class LessonStep(
    val title: String,
    val body: String,
)

@Serializable
data class FreePath(
    val tools: List<FreeTool>,
    val limits: String,
)

@Serializable
data class FreeTool(
    /** One of: text, design, video, other. Picks the icon. */
    val kind: String,
    val label: String,
    val names: String,
)

@Serializable
data class PaidPath(
    val adds: String,
    val whenToBuy: String,
    val priceNote: String,
)

@Serializable
data class LessonExample(
    val isIllustrative: Boolean,
    val body: String,
)

@Serializable
data class QuizQuestion(
    val q: String,
    val hint: String = "",
    val options: List<String>,
    /** 0-based index into [options]. */
    val answer: Int,
    val explain: String,
    val wrongExplain: String = "",
)

/** `{locale}/prompts.json` */
@Serializable
data class PromptItem(
    val id: String,
    /** Pillar id: earn, study, pro or daily. */
    val category: String,
    val title: String,
    val body: String,
    val tags: List<String> = emptyList(),
)

/** `config.json` */
@Serializable
data class AppConfig(
    val feedbackFormUrl: String,
    val aiApps: AiApps,
    val features: Features,
    val privacyPolicyUrl: String,
)

@Serializable
data class AiApps(
    val chatgpt: String,
    val gemini: String,
)

@Serializable
data class Features(
    val mentor: Boolean,
    val premium: Boolean,
)

/** Interest ids shown as chips on the Interests screen and used in catalog.json `interests`. */
object InterestIds {
    val all = listOf(
        "video", "design", "writing", "freelance", "marketing", "web",
        "business", "study", "english", "teaching", "office", "safety",
    )
}

object FreeToolKinds {
    val all = setOf("text", "design", "video", "other")
}
