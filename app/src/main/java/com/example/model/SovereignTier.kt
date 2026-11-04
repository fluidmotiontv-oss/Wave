package com.example.model

data class QuizOption(
  val id: Int,
  val text: String,
  val isCorrect: Boolean
)

data class ChapterQuiz(
  val question: String,
  val options: List<QuizOption>,
  val explanation: String
)

data class EBookChapter(
  val id: String,
  val chapterNumber: Int,
  val title: String,
  val subtitle: String,
  val estimatedReadMinutes: Int,
  val contentSections: List<ChapterSection>,
  val keyTakeaways: List<String>,
  val quiz: ChapterQuiz,
  val isCompleted: Boolean = false,
  val isBookmarked: Boolean = false
)

data class ChapterSection(
  val heading: String,
  val body: String,
  val callout: String? = null
)

enum class TierBadge(val title: String, val subtitle: String, val levelNumber: Int) {
  TIER_1("Wave Architect", "Sovereign Foundations", 1),
  TIER_2("Hydrodynamic Master", "The Deep Reef", 2),
  TIER_3("Oceanic Sovereign", "Extreme Cartography", 3)
}

data class SovereignTier(
  val id: String,
  val tierNumber: Int,
  val title: String,
  val subtitle: String,
  val badge: TierBadge,
  val accentHex: String,
  val summary: String,
  val chapters: List<EBookChapter>,
  val isUnlocked: Boolean = false,
  val priceTag: String = "Complimentary Pass"
)
