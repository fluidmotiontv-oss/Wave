package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChapterQuiz
import com.example.model.ChapterSection
import com.example.model.EBookChapter
import com.example.model.SovereignTier
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.OceanCard
import com.example.ui.theme.OceanCardBorder
import com.example.ui.theme.OceanDeep
import com.example.ui.theme.OceanMidnight
import com.example.ui.theme.OceanSurface
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SpaceGrotesk

enum class ReaderTheme(
  val label: String,
  val backgroundColor: Color,
  val cardColor: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val accentColor: Color
) {
  ABYSS_DARK(
    "Abyss Dark",
    Color(0xFF040B14),
    Color(0xFF0D1E33),
    Color(0xFFF1F5F9),
    Color(0xFF94A3B8),
    Color(0xFF00F0FF)
  ),
  WARM_SEPIA(
    "Sepia Parchment",
    Color(0xFF1A1410),
    Color(0xFF2B211B),
    Color(0xFFEDE0D4),
    Color(0xFFB09E90),
    Color(0xFFFFD700)
  ),
  EDITORIAL_SLATE(
    "Editorial Midnight",
    Color(0xFF081220),
    Color(0xFF14243B),
    Color(0xFFE2E8F0),
    Color(0xFFA0AEC0),
    Color(0xFF38BDF8)
  )
}

@Composable
fun SovereignLibraryScreen(
  tiers: List<SovereignTier>,
  onMarkChapterCompleted: (String) -> Unit,
  onToggleChapterBookmark: (String) -> Unit
) {
  var selectedTierIndex by remember { mutableIntStateOf(0) }
  var activeChapter by remember { mutableStateOf<EBookChapter?>(null) }

  val activeTier = tiers.getOrNull(selectedTierIndex) ?: tiers.first()

  // If a chapter is selected, show the dedicated long-form LazyColumn reader screen
  if (activeChapter != null) {
    SovereignChapterReaderView(
      chapter = activeChapter!!,
      tier = activeTier,
      allChapters = activeTier.chapters,
      onNavigateBack = { activeChapter = null },
      onSelectChapter = { nextCh -> activeChapter = nextCh },
      onMarkCompleted = { chId -> onMarkChapterCompleted(chId) },
      onToggleBookmark = { chId -> onToggleChapterBookmark(chId) }
    )
  } else {
    // Bookshelf & Tier Browser View
    SovereignBookshelfView(
      tiers = tiers,
      selectedTierIndex = selectedTierIndex,
      onSelectTier = { selectedTierIndex = it },
      onOpenChapter = { chapter -> activeChapter = chapter },
      onToggleBookmark = onToggleChapterBookmark
    )
  }
}

// ---------------------------------------------------------------------
// 1. Long-Form Reading Screen using Scrollable LazyColumn & Styled Typography
// ---------------------------------------------------------------------
@Composable
fun SovereignChapterReaderView(
  chapter: EBookChapter,
  tier: SovereignTier,
  allChapters: List<EBookChapter>,
  onNavigateBack: () -> Unit,
  onSelectChapter: (EBookChapter) -> Unit,
  onMarkCompleted: (String) -> Unit,
  onToggleBookmark: (String) -> Unit
) {
  val lazyListState = rememberLazyListState()

  // Reader Settings State
  var readerTheme by remember { mutableStateOf(ReaderTheme.ABYSS_DARK) }
  var fontSizeSp by remember { mutableFloatStateOf(16f) }
  var showSettingsBar by remember { mutableStateOf(false) }

  // Quiz state
  var selectedQuizOption by remember { mutableStateOf<Int?>(null) }
  var quizSubmitted by remember { mutableStateOf(false) }

  // Calculate read scroll progress (0.0 to 1.0)
  val scrollProgress by remember {
    derivedStateOf {
      val totalItems = lazyListState.layoutInfo.totalItemsCount
      if (totalItems <= 1) 0f
      else {
        val visibleIndex = lazyListState.firstVisibleItemIndex
        (visibleIndex.toFloat() / (totalItems - 1).toFloat()).coerceIn(0f, 1f)
      }
    }
  }

  val currentChapterIndex = allChapters.indexOfFirst { it.id == chapter.id }
  val prevChapter = if (currentChapterIndex > 0) allChapters[currentChapterIndex - 1] else null
  val nextChapter = if (currentChapterIndex < allChapters.size - 1) allChapters[currentChapterIndex + 1] else null

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(readerTheme.backgroundColor)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Top Sticky Navigation & Progress Bar
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(readerTheme.backgroundColor.copy(alpha = 0.95f))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = onNavigateBack,
              modifier = Modifier.testTag("reader_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to Library",
                tint = readerTheme.textPrimary
              )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
              Text(
                text = "TIER ${tier.tierNumber} • CH. ${chapter.chapterNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = readerTheme.accentColor,
                fontFamily = SpaceGrotesk,
                letterSpacing = 0.5.sp
              )
              Text(
                text = chapter.title,
                style = MaterialTheme.typography.titleMedium,
                color = readerTheme.textPrimary,
                fontFamily = SpaceGrotesk,
                maxLines = 1
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { showSettingsBar = !showSettingsBar },
              modifier = Modifier.testTag("toggle_reader_settings")
            ) {
              Icon(
                imageVector = Icons.Default.FormatSize,
                contentDescription = "Typography Settings",
                tint = if (showSettingsBar) readerTheme.accentColor else readerTheme.textSecondary
              )
            }

            IconButton(
              onClick = { onToggleBookmark(chapter.id) },
              modifier = Modifier.testTag("reader_bookmark_toggle")
            ) {
              Icon(
                imageVector = if (chapter.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = "Bookmark",
                tint = if (chapter.isBookmarked) SovereignGold else readerTheme.textSecondary
              )
            }
          }
        }

        // Reading Scroll Progress Indicator
        LinearProgressIndicator(
          progress = { scrollProgress },
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp),
          color = readerTheme.accentColor,
          trackColor = readerTheme.cardColor
        )
      }

      // Expandable Typography & Theme Customization Bar
      AnimatedVisibility(
        visible = showSettingsBar,
        enter = fadeIn(),
        exit = fadeOut()
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .background(readerTheme.cardColor)
            .border(1.dp, OceanCardBorder)
            .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "TEXT SCALE: ${fontSizeSp.toInt()} SP",
                style = MaterialTheme.typography.labelSmall,
                color = readerTheme.accentColor,
                fontFamily = SpaceGrotesk
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(14f to "Small", 16f to "Default", 19f to "Large", 22f to "XL").forEach { (sz, lbl) ->
                  val isSel = fontSizeSp == sz
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(if (isSel) readerTheme.accentColor.copy(alpha = 0.2f) else Color.Transparent)
                      .border(1.dp, if (isSel) readerTheme.accentColor else Color(0xFF475569), RoundedCornerShape(6.dp))
                      .clickable { fontSizeSp = sz }
                      .padding(horizontal = 8.dp, vertical = 3.dp)
                  ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (isSel) Color.White else readerTheme.textSecondary)
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "COLOR PALETTE",
                style = MaterialTheme.typography.labelSmall,
                color = readerTheme.accentColor,
                fontFamily = SpaceGrotesk
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReaderTheme.entries.forEach { thm ->
                  val isSel = readerTheme == thm
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(thm.backgroundColor)
                      .border(1.5.dp, if (isSel) thm.accentColor else Color(0xFF475569), RoundedCornerShape(6.dp))
                      .clickable { readerTheme = thm }
                      .padding(horizontal = 8.dp, vertical = 3.dp)
                  ) {
                    Text(thm.label.split(" ").first(), style = MaterialTheme.typography.labelSmall, color = thm.textPrimary)
                  }
                }
              }
            }
          }
        }
      }

      // Main Long-Form Reading Content rendered in LazyColumn
      LazyColumn(
        state = lazyListState,
        modifier = Modifier
          .fillMaxSize()
          .testTag("longform_reader_lazy_column")
          .padding(horizontal = 20.dp)
      ) {
        // Item 0: Chapter Title & Editorial Hero Header
        item {
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = "SOVEREIGN HYDRODYNAMIC E-BOOK",
            style = MaterialTheme.typography.labelSmall,
            color = readerTheme.accentColor,
            fontFamily = SpaceGrotesk,
            letterSpacing = 1.2.sp
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = chapter.title,
            style = MaterialTheme.typography.displayLarge.copy(
              fontFamily = SpaceGrotesk,
              fontSize = (28 * (fontSizeSp / 16f)).sp,
              lineHeight = (36 * (fontSizeSp / 16f)).sp,
              fontWeight = FontWeight.Bold
            ),
            color = readerTheme.textPrimary
          )
          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = chapter.subtitle,
            style = MaterialTheme.typography.titleMedium.copy(
              fontFamily = PlusJakartaSans,
              fontSize = (15 * (fontSizeSp / 16f)).sp,
              lineHeight = (22 * (fontSizeSp / 16f)).sp
            ),
            color = SovereignGold
          )

          Spacer(modifier = Modifier.height(14.dp))

          // Metadata Info Bar (Reading time, completion status, tier)
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Box(
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(readerTheme.cardColor)
                .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
              Text(
                text = "${chapter.estimatedReadMinutes} MIN READ",
                style = MaterialTheme.typography.labelSmall,
                color = readerTheme.accentColor,
                fontFamily = SpaceGrotesk
              )
            }

            if (chapter.isCompleted) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(6.dp))
                  .background(Color(0xFF10B981).copy(alpha = 0.2f))
                  .padding(horizontal = 8.dp, vertical = 4.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(12.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("MASTERED", style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981), fontFamily = SpaceGrotesk)
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(20.dp))
          HorizontalDivider(color = readerTheme.cardColor, thickness = 1.5.dp)
          Spacer(modifier = Modifier.height(20.dp))
        }

        // Educational Content Sections (Long-form typography)
        itemsIndexed(chapter.contentSections) { index, section ->
          Column(modifier = Modifier.fillMaxWidth()) {
            // Section Heading
            Text(
              text = section.heading,
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = SpaceGrotesk,
                fontWeight = FontWeight.SemiBold,
                fontSize = (20 * (fontSizeSp / 16f)).sp,
                lineHeight = (28 * (fontSizeSp / 16f)).sp
              ),
              color = readerTheme.textPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Long-form body paragraphs styled with golden ratio line-height
            Text(
              text = section.body,
              style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp * 1.65f).sp,
                letterSpacing = 0.25.sp
              ),
              color = readerTheme.textPrimary.copy(alpha = 0.92f)
            )

            // Stylized Callout / Formula Box
            section.callout?.let { callout ->
              Spacer(modifier = Modifier.height(14.dp))
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(readerTheme.cardColor)
                  .border(1.dp, readerTheme.accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                  .padding(16.dp)
              ) {
                Row(verticalAlignment = Alignment.Top) {
                  Icon(
                    imageVector = Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = readerTheme.accentColor,
                    modifier = Modifier.size(20.dp)
                  )
                  Spacer(modifier = Modifier.width(10.dp))
                  Text(
                    text = callout,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = PlusJakartaSans,
                      fontWeight = FontWeight.Medium,
                      fontSize = (fontSizeSp * 0.92f).sp,
                      lineHeight = (fontSizeSp * 1.55f).sp
                    ),
                    color = readerTheme.accentColor
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(26.dp))
          }
        }

        // Key Takeaways Summary Card
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .background(readerTheme.cardColor)
              .border(1.dp, SovereignGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
              .padding(18.dp)
          ) {
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Star,
                  contentDescription = null,
                  tint = SovereignGold,
                  modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "CHAPTER TAKEAWAYS",
                  style = MaterialTheme.typography.labelMedium,
                  color = SovereignGold,
                  fontFamily = SpaceGrotesk,
                  letterSpacing = 0.8.sp
                )
              }
              Spacer(modifier = Modifier.height(12.dp))
              chapter.keyTakeaways.forEach { takeaway ->
                Row(
                  modifier = Modifier.padding(vertical = 4.dp),
                  verticalAlignment = Alignment.Top
                ) {
                  Text("◆", color = SovereignGold, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                  Spacer(modifier = Modifier.width(8.dp))
                  Text(
                    text = takeaway,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = PlusJakartaSans,
                      fontSize = (fontSizeSp * 0.95f).sp,
                      lineHeight = (fontSizeSp * 1.5f).sp
                    ),
                    color = readerTheme.textPrimary
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(30.dp))
        }

        // Interactive Chapter Mastery Quiz in LazyColumn
        item {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("chapter_mastery_quiz_box")
              .clip(RoundedCornerShape(18.dp))
              .background(OceanMidnight)
              .border(1.dp, readerTheme.accentColor.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
              .padding(20.dp)
          ) {
            Column {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  imageVector = Icons.Default.Quiz,
                  contentDescription = null,
                  tint = readerTheme.accentColor,
                  modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = "KNOWLEDGE MASTERY CHECK",
                  style = MaterialTheme.typography.labelMedium,
                  color = readerTheme.accentColor,
                  fontFamily = SpaceGrotesk,
                  letterSpacing = 0.8.sp
                )
              }

              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = chapter.quiz.question,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = SpaceGrotesk,
                  fontSize = (16 * (fontSizeSp / 16f)).sp
                ),
                color = Color.White
              )

              Spacer(modifier = Modifier.height(14.dp))

              chapter.quiz.options.forEach { option ->
                val isSelected = selectedQuizOption == option.id
                val isCorrect = option.isCorrect
                val borderCol = when {
                  quizSubmitted && isCorrect -> Color(0xFF10B981)
                  quizSubmitted && isSelected && !isCorrect -> Color(0xFFFF5252)
                  isSelected -> readerTheme.accentColor
                  else -> OceanCardBorder
                }

                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_opt_${option.id}")
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) readerTheme.accentColor.copy(alpha = 0.15f) else readerTheme.cardColor)
                    .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                    .clickable(enabled = !quizSubmitted) {
                      selectedQuizOption = option.id
                    }
                    .padding(14.dp)
                ) {
                  Text(
                    text = option.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                      fontFamily = PlusJakartaSans,
                      fontSize = (fontSizeSp * 0.95f).sp
                    ),
                    color = if (isSelected) Color.White else readerTheme.textSecondary
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              if (!quizSubmitted) {
                Button(
                  onClick = {
                    if (selectedQuizOption != null) {
                      quizSubmitted = true
                      val correct = chapter.quiz.options.find { it.id == selectedQuizOption }?.isCorrect == true
                      if (correct) {
                        onMarkCompleted(chapter.id)
                      }
                    }
                  },
                  enabled = selectedQuizOption != null,
                  colors = ButtonDefaults.buttonColors(containerColor = readerTheme.accentColor),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("verify_quiz_button"),
                  shape = RoundedCornerShape(10.dp)
                ) {
                  Text("Verify Answer", color = OceanDeep, fontWeight = FontWeight.Bold, fontFamily = SpaceGrotesk)
                }
              } else {
                Column {
                  Text(
                    text = chapter.quiz.explanation,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = PlusJakartaSans),
                    color = readerTheme.textSecondary
                  )
                  Spacer(modifier = Modifier.height(12.dp))
                  Button(
                    onClick = {
                      onMarkCompleted(chapter.id)
                      nextChapter?.let { onSelectChapter(it) } ?: onNavigateBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold),
                    modifier = Modifier
                      .fillMaxWidth()
                      .testTag("finish_or_next_button"),
                    shape = RoundedCornerShape(10.dp)
                  ) {
                    Text(
                      text = if (nextChapter != null) "Proceed to Chapter ${nextChapter.chapterNumber}" else "Complete & Return to Shelf",
                      color = OceanDeep,
                      fontWeight = FontWeight.Bold,
                      fontFamily = SpaceGrotesk
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(30.dp))
        }

        // Sequential Chapter Pagination Footnote
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(bottom = 60.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            if (prevChapter != null) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(readerTheme.cardColor)
                  .clickable { onSelectChapter(prevChapter) }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = readerTheme.textSecondary, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Ch. ${prevChapter.chapterNumber}", color = readerTheme.textSecondary, style = MaterialTheme.typography.labelMedium)
                }
              }
            } else {
              Spacer(modifier = Modifier.width(10.dp))
            }

            if (nextChapter != null) {
              Box(
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .background(readerTheme.cardColor)
                  .clickable { onSelectChapter(nextChapter) }
                  .padding(horizontal = 14.dp, vertical = 10.dp)
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text("Ch. ${nextChapter.chapterNumber}", color = readerTheme.accentColor, style = MaterialTheme.typography.labelMedium)
                  Spacer(modifier = Modifier.width(6.dp))
                  Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = readerTheme.accentColor, modifier = Modifier.size(16.dp))
                }
              }
            }
          }
        }
      }
    }
  }
}

// ---------------------------------------------------------------------
// 2. Bookshelf View: Browse Tiers and Chapters
// ---------------------------------------------------------------------
@Composable
private fun SovereignBookshelfView(
  tiers: List<SovereignTier>,
  selectedTierIndex: Int,
  onSelectTier: (Int) -> Unit,
  onOpenChapter: (EBookChapter) -> Unit,
  onToggleBookmark: (String) -> Unit
) {
  val activeTier = tiers.getOrNull(selectedTierIndex) ?: tiers.first()

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(OceanDeep)
      .padding(horizontal = 16.dp)
  ) {
    Spacer(modifier = Modifier.height(16.dp))

    // Header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "SOVEREIGN HYDRODYNAMIC E-BOOKS",
          style = MaterialTheme.typography.titleLarge,
          color = Color.White,
          letterSpacing = 1.sp,
          fontFamily = SpaceGrotesk
        )
        Text(
          text = "Curated scientific texts for master watermen & oceanographers",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
      Icon(
        imageVector = Icons.Default.AutoStories,
        contentDescription = null,
        tint = SovereignGold,
        modifier = Modifier.size(26.dp)
      )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Tier Selector Tabs
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      items(tiers.indices.toList()) { index ->
        val tier = tiers[index]
        val isSelected = index == selectedTierIndex

        Box(
          modifier = Modifier
            .testTag("tier_tab_$index")
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) CyanNeon.copy(alpha = 0.2f) else OceanCard)
            .border(
              1.dp,
              if (isSelected) CyanNeon else OceanCardBorder,
              RoundedCornerShape(12.dp)
            )
            .clickable { onSelectTier(index) }
            .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
          Column {
            Text(
              text = "TIER ${tier.tierNumber}",
              style = MaterialTheme.typography.labelSmall,
              color = if (isSelected) CyanNeon else SovereignGold,
              letterSpacing = 0.5.sp,
              fontFamily = SpaceGrotesk
            )
            Text(
              text = tier.title,
              style = MaterialTheme.typography.labelLarge,
              color = Color.White,
              fontFamily = SpaceGrotesk
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Active Tier Banner
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(16.dp))
        .background(
          Brush.horizontalGradient(
            colors = listOf(OceanCard, OceanSurface)
          )
        )
        .border(1.dp, SovereignGold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
        .padding(16.dp)
    ) {
      Column {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(6.dp))
              .background(SovereignGold.copy(alpha = 0.2f))
              .padding(horizontal = 8.dp, vertical = 4.dp)
          ) {
            Text(
              text = activeTier.badge.title,
              style = MaterialTheme.typography.labelSmall,
              color = SovereignGold,
              fontFamily = SpaceGrotesk
            )
          }
          Text(
            text = "${activeTier.chapters.count { it.isCompleted }} / ${activeTier.chapters.size} Mastered",
            style = MaterialTheme.typography.labelSmall,
            color = CyanNeon,
            fontFamily = SpaceGrotesk
          )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = activeTier.subtitle,
          style = MaterialTheme.typography.titleMedium,
          color = Color.White,
          fontFamily = SpaceGrotesk
        )
        Text(
          text = activeTier.summary,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "SELECT CHAPTER TO READ (${activeTier.chapters.size})",
      style = MaterialTheme.typography.labelSmall,
      color = CyanNeon,
      letterSpacing = 0.5.sp,
      fontFamily = SpaceGrotesk
    )
    Spacer(modifier = Modifier.height(8.dp))

    LazyColumn(
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      items(activeTier.chapters) { chapter ->
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("chapter_item_${chapter.id}")
            .clip(RoundedCornerShape(14.dp))
            .background(OceanCard)
            .border(
              1.dp,
              if (chapter.isCompleted) CyanNeon.copy(alpha = 0.5f) else OceanCardBorder,
              RoundedCornerShape(14.dp)
            )
            .clickable { onOpenChapter(chapter) }
            .padding(14.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              modifier = Modifier.weight(1f),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(36.dp)
                  .clip(CircleShape)
                  .background(if (chapter.isCompleted) CyanNeon.copy(alpha = 0.2f) else OceanSurface),
                contentAlignment = Alignment.Center
              ) {
                if (chapter.isCompleted) {
                  Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Completed", tint = CyanNeon, modifier = Modifier.size(20.dp))
                } else {
                  Text(text = "${chapter.chapterNumber}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
              }

              Spacer(modifier = Modifier.width(12.dp))

              Column {
                Text(
                  text = chapter.title,
                  style = MaterialTheme.typography.titleMedium,
                  color = Color.White,
                  fontFamily = SpaceGrotesk
                )
                Text(
                  text = "${chapter.estimatedReadMinutes} min read • Comprehensive text & quiz",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontSize = 11.sp
                )
              }
            }

            IconButton(
              onClick = { onToggleBookmark(chapter.id) },
              modifier = Modifier.size(32.dp).testTag("bookmark_chapter_${chapter.id}")
            ) {
              Icon(
                imageVector = if (chapter.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = "Bookmark",
                tint = if (chapter.isBookmarked) SovereignGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }
      item {
        Spacer(modifier = Modifier.height(80.dp))
      }
    }
  }
}
