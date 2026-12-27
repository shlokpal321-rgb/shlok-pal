package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppConstants
import com.example.data.model.CountryGuideEntity
import com.example.data.model.EnglishTestType
import com.example.data.model.MatchCategory
import com.example.data.model.MatchResult
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLevel
import com.example.data.model.formatCurrencyUsd
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ProgressRing
import com.example.ui.components.ScoreConverterCard
import com.example.ui.components.SmallTag
import com.example.ui.state.UniAtlasViewModel
import kotlin.math.roundToInt

@Composable
fun MatcherQuizScreen(
    viewModel: UniAtlasViewModel,
    onUniversityClick: (String) -> Unit,
    onOpenCompare: () -> Unit
) {
    val profile by viewModel.studentProfile.collectAsStateWithLifecycle()
    val countries by viewModel.allCountries.collectAsStateWithLifecycle()
    val flagsMap by viewModel.countryFlagsMap.collectAsStateWithLifecycle()
    val matches by viewModel.quizMatches.collectAsStateWithLifecycle()
    val compared by viewModel.comparedUniversities.collectAsStateWithLifecycle()

    val step = profile.currentQuizStep
    val progressTarget = if (step < 4) (step + 1) / 4f else 1f
    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "quiz_progress")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp)
    ) {
        // Header + Step indicator
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (step < 4) "Eligibility Quiz" else "Your Matched Universities",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = when (step) {
                            0 -> "Step 1 of 4 • Academic Background"
                            1 -> "Step 2 of 4 • Language & Exam Scores"
                            2 -> "Step 3 of 4 • Annual Tuition Budget"
                            3 -> "Step 4 of 4 • Preferred Countries"
                            else -> "${matches.size} personalized matches ranked for you"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (step == 4) {
                    OutlinedButton(
                        onClick = viewModel::restartQuiz,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("retake_quiz_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit")
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = if (step == 4) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                strokeCap = StrokeCap.Round
            )
        }

        // Quiz Body
        AnimatedContent(
            targetState = step,
            modifier = Modifier.weight(1f),
            label = "quiz_step_content"
        ) { currentStep ->
            when (currentStep) {
                0 -> AcademicStep(
                    profile = profile,
                    onUpdate = viewModel::updateProfile
                )
                1 -> TestScoresStep(
                    profile = profile,
                    onUpdate = viewModel::updateProfile
                )
                2 -> BudgetStep(
                    profile = profile,
                    onUpdate = viewModel::updateProfile
                )
                3 -> CountriesStep(
                    profile = profile,
                    countries = countries,
                    onToggleCountry = viewModel::toggleQuizCountry,
                    onClearCountries = viewModel::clearQuizCountries
                )
                else -> QuizResultsView(
                    profile = profile,
                    matches = matches,
                    flagsMap = flagsMap,
                    comparedCount = compared.size,
                    onUniversityClick = onUniversityClick,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onToggleCompare = viewModel::toggleCompare,
                    onRetake = viewModel::restartQuiz,
                    onOpenCompare = onOpenCompare
                )
            }
        }

        // Footer Navigation Buttons during Quiz Steps
        if (step < 4) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { viewModel.setQuizStep(step - 1) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quiz_back_button")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Back")
                        }
                    }

                    Button(
                        onClick = { viewModel.setQuizStep(step + 1) },
                        modifier = Modifier
                            .weight(if (step > 0) 1.6f else 1f)
                            .testTag("quiz_next_button")
                    ) {
                        Text(if (step == 3) "See My Matches" else "Continue")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AcademicStep(
    profile: StudentProfile,
    onUpdate: ((StudentProfile) -> StudentProfile) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuizQuestionCard(
            title = "Which degree are you targeting?",
            subtitle = "We'll match admissions rules and entry requirements accordingly."
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(StudyLevel.UG, StudyLevel.PG, StudyLevel.PHD).forEach { level ->
                    FilterChip(
                        selected = profile.targetLevel == level,
                        onClick = { onUpdate { it.copy(targetLevel = level) } },
                        label = { Text(level.label) },
                        modifier = Modifier.testTag("quiz_level_${level.code}")
                    )
                }
            }
        }

        QuizQuestionCard(
            title = "What is your academic GPA / grade average?",
            subtitle = "Slide to match your approximate 4.0 US GPA equivalent."
        ) {
            val equivLabel = when {
                profile.gpa >= 3.8 -> "UK First Class • ~90%+ • German 1.0–1.5 • IB 38+"
                profile.gpa >= 3.4 -> "UK High 2:1 • ~82%+ • German 1.6–2.0 • IB 34–37"
                profile.gpa >= 3.0 -> "UK 2:1/2:2 • ~75%+ • German 2.1–2.7 • IB 30–33"
                else -> "Foundation / Pathway options often helpful (~65–72%)"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = String.format("%.2f / 4.0", profile.gpa),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "4.0 Scale",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Slider(
                value = profile.gpa.toFloat(),
                onValueChange = { raw ->
                    val rounded = (raw * 20).roundToInt() / 20.0
                    onUpdate { it.copy(gpa = rounded.coerceIn(2.0, 4.0)) }
                },
                valueRange = 2.0f..4.0f,
                modifier = Modifier.testTag("quiz_gpa_slider")
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = equivLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }

        QuizQuestionCard(
            title = "Preferred field of study",
            subtitle = "Optional — highlights universities strong in your discipline."
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppConstants.FIELDS.forEach { field ->
                    FilterChip(
                        selected = profile.preferredField == field,
                        onClick = { onUpdate { it.copy(preferredField = field) } },
                        label = { Text(field) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TestScoresStep(
    profile: StudentProfile,
    onUpdate: ((StudentProfile) -> StudentProfile) -> Unit
) {
    var showConverter by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuizQuestionCard(
            title = "Which English proficiency test have you taken?",
            subtitle = "Select your test (or target score) so we can verify cutoffs."
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EnglishTestType.entries.forEach { test ->
                    FilterChip(
                        selected = profile.englishTest == test,
                        onClick = { onUpdate { it.copy(englishTest = test) } },
                        label = { Text(test.label) },
                        modifier = Modifier.testTag("quiz_english_${test.name}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (profile.englishTest) {
                EnglishTestType.IELTS -> {
                    Text(
                        text = "IELTS Band: ${profile.ieltsScore}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = profile.ieltsScore.toFloat(),
                        onValueChange = { raw ->
                            val snapped = (raw * 2).roundToInt() / 2.0
                            onUpdate { it.copy(ieltsScore = snapped.coerceIn(5.0, 9.0)) }
                        },
                        valueRange = 5.0f..9.0f,
                        steps = 7
                    )
                }
                EnglishTestType.TOEFL -> {
                    Text(
                        text = "TOEFL iBT Score: ${profile.toeflScore} / 120",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = profile.toeflScore.toFloat(),
                        onValueChange = { raw ->
                            onUpdate { it.copy(toeflScore = raw.roundToInt().coerceIn(50, 120)) }
                        },
                        valueRange = 50f..120f
                    )
                }
                EnglishTestType.DUOLINGO -> {
                    Text(
                        text = "Duolingo English Test: ${profile.duolingoScore} / 160",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Slider(
                        value = profile.duolingoScore.toFloat(),
                        onValueChange = { raw ->
                            val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(85, 160)
                            onUpdate { it.copy(duolingoScore = snapped) }
                        },
                        valueRange = 85f..160f
                    )
                }
                EnglishTestType.EXEMPT -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "Great — English proficiency requirements will be marked as met.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        QuizQuestionCard(
            title = if (profile.targetLevel == StudyLevel.UG) "Do you have (or plan to take) SAT / ACT?"
            else "Do you have (or plan to take) GRE / GMAT?",
            subtitle = "Many global universities are test-optional, while a few require official scores."
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (profile.hasStandardizedTest) "Yes — score ready / planned"
                    else "Not yet / prefer test-optional",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Switch(
                    checked = profile.hasStandardizedTest,
                    onCheckedChange = { checked -> onUpdate { it.copy(hasStandardizedTest = checked) } }
                )
            }
        }

        TextButton(
            onClick = { showConverter = !showConverter },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Icon(Icons.Rounded.Info, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (showConverter) "Hide Score Conversion Guide" else "View Score Conversion Guide")
        }

        if (showConverter) {
            ScoreConverterCard()
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun BudgetStep(
    profile: StudentProfile,
    onUpdate: ((StudentProfile) -> StudentProfile) -> Unit
) {
    val budgetPresets = listOf(
        0 to "Tuition-Free Only (e.g. Germany, KAIST)",
        10000 to "Up to $10,000 / yr",
        20000 to "Up to $20,000 / yr",
        35000 to "Up to $35,000 / yr",
        50000 to "Up to $50,000 / yr",
        70000 to "Any Budget ($70k+)"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuizQuestionCard(
            title = "Maximum annual tuition budget",
            subtitle = "Living expenses vary by city and are shown separately in comparisons."
        ) {
            Text(
                text = if (profile.maxBudgetUsd == 0) "Tuition-Free"
                else if (profile.maxBudgetUsd >= 70000) "Any Budget"
                else "Up to ${formatCurrencyUsd(profile.maxBudgetUsd)} / yr",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                budgetPresets.forEach { (amount, label) ->
                    val selected = profile.maxBudgetUsd == amount
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onUpdate { it.copy(maxBudgetUsd = amount) } }
                            .testTag("quiz_budget_$amount"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(
                            1.dp,
                            if (selected) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        QuizQuestionCard(
            title = "Scholarship preference",
            subtitle = "Prioritize programs slightly above your budget when generous scholarships exist."
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Include scholarship-supported stretches",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = profile.needScholarship,
                    onCheckedChange = { checked -> onUpdate { it.copy(needScholarship = checked) } }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountriesStep(
    profile: StudentProfile,
    countries: List<CountryGuideEntity>,
    onToggleCountry: (String) -> Unit,
    onClearCountries: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        QuizQuestionCard(
            title = "Where would you like to study?",
            subtitle = "Select one or more countries — or leave none selected to search worldwide."
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (profile.preferredCountryCodes.isEmpty()) "Worldwide (all ${countries.size} countries)"
                    else "${profile.preferredCountryCodes.size} selected",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                if (profile.preferredCountryCodes.isNotEmpty()) {
                    TextButton(onClick = onClearCountries) {
                        Text("Clear")
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                countries.forEach { country ->
                    val selected = country.countryCode in profile.preferredCountryCodes
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleCountry(country.countryCode) },
                        label = { Text("${country.flagEmoji} ${country.name}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.testTag("quiz_country_${country.countryCode}")
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizResultsView(
    profile: StudentProfile,
    matches: List<MatchResult>,
    flagsMap: Map<String, String>,
    comparedCount: Int,
    onUniversityClick: (String) -> Unit,
    onToggleBookmark: (com.example.data.model.UniversityEntity) -> Unit,
    onToggleCompare: (com.example.data.model.UniversityEntity) -> Unit,
    onRetake: () -> Unit,
    onOpenCompare: () -> Unit
) {
    val strong = remember(matches) { matches.filter { it.category == MatchCategory.STRONG } }
    val reach = remember(matches) { matches.filter { it.category == MatchCategory.REACH } }
    val prep = remember(matches) { matches.filter { it.category == MatchCategory.PREP_NEEDED } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Profile summary banner
        item(key = "summary") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SmallTag(
                            text = profile.targetLevel.label,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        SmallTag(
                            text = "GPA ${String.format("%.2f", profile.gpa)}",
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                        SmallTag(
                            text = when (profile.englishTest) {
                                EnglishTestType.IELTS -> "IELTS ${profile.ieltsScore}"
                                EnglishTestType.TOEFL -> "TOEFL ${profile.toeflScore}"
                                EnglishTestType.DUOLINGO -> "DET ${profile.duolingoScore}"
                                EnglishTestType.EXEMPT -> "English Exempt"
                            },
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                        SmallTag(
                            text = if (profile.maxBudgetUsd == 0) "Tuition-Free"
                            else if (profile.maxBudgetUsd >= 70000) "Any Budget"
                            else "≤ ${formatCurrencyUsd(profile.maxBudgetUsd)}",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                        SmallTag(
                            text = if (profile.preferredCountryCodes.isEmpty()) "Worldwide"
                            else profile.preferredCountryCodes.joinToString(", "),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strong.size} Strong • ${reach.size} Reach • ${prep.size} Prep",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (comparedCount >= 2) {
                            TextButton(onClick = onOpenCompare) {
                                Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Compare ($comparedCount/3)")
                            }
                        }
                    }
                }
            }
        }

        if (matches.isEmpty()) {
            item(key = "empty") {
                EmptyStateCard(
                    icon = Icons.Rounded.Refresh,
                    title = "No matches for this combination",
                    message = "Try broadening your selected countries or degree level in the quiz.",
                    actionLabel = "Edit Quiz Answers",
                    onAction = onRetake,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            if (strong.isNotEmpty()) {
                item(key = "hdr_strong") {
                    MatchGroupHeader(
                        title = "Strong Matches",
                        subtitle = "You meet academic, English, and budget thresholds",
                        count = strong.size,
                        accent = MaterialTheme.colorScheme.tertiary
                    )
                }
                items(strong, key = { "s_${it.university.id}" }) { res ->
                    MatchResultCard(
                        result = res,
                        flagEmoji = flagsMap[res.university.countryCode] ?: "🌍",
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        onClick = { onUniversityClick(res.university.id) },
                        onToggleBookmark = { onToggleBookmark(res.university) },
                        onToggleCompare = { onToggleCompare(res.university) }
                    )
                }
            }

            if (reach.isNotEmpty()) {
                item(key = "hdr_reach") {
                    MatchGroupHeader(
                        title = "Competitive Reaches",
                        subtitle = "Strong candidates — check noted gaps or scholarships",
                        count = reach.size,
                        accent = MaterialTheme.colorScheme.secondary
                    )
                }
                items(reach, key = { "r_${it.university.id}" }) { res ->
                    MatchResultCard(
                        result = res,
                        flagEmoji = flagsMap[res.university.countryCode] ?: "🌍",
                        accentColor = MaterialTheme.colorScheme.secondary,
                        onClick = { onUniversityClick(res.university.id) },
                        onToggleBookmark = { onToggleBookmark(res.university) },
                        onToggleCompare = { onToggleCompare(res.university) }
                    )
                }
            }

            if (prep.isNotEmpty()) {
                item(key = "hdr_prep") {
                    MatchGroupHeader(
                        title = "Prep / Budget Gap",
                        subtitle = "May require higher test scores, SAT/GRE, or full funding",
                        count = prep.size,
                        accent = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(prep, key = { "p_${it.university.id}" }) { res ->
                    MatchResultCard(
                        result = res,
                        flagEmoji = flagsMap[res.university.countryCode] ?: "🌍",
                        accentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = { onUniversityClick(res.university.id) },
                        onToggleBookmark = { onToggleBookmark(res.university) },
                        onToggleCompare = { onToggleCompare(res.university) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchGroupHeader(
    title: String,
    subtitle: String,
    count: Int,
    accent: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = accent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = CircleShape,
            color = accent.copy(alpha = 0.14f)
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = accent,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MatchResultCard(
    result: MatchResult,
    flagEmoji: String,
    accentColor: Color,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleCompare: () -> Unit
) {
    val uni = result.university
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("match_card_${uni.id}"),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (uni.isInCompare) 1.5.dp else 1.dp,
            color = if (uni.isInCompare) MaterialTheme.colorScheme.secondary
            else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProgressRing(
                    progress = result.matchScore / 100f,
                    label = "${result.matchScore}%",
                    color = accentColor,
                    size = 54.dp,
                    strokeWidth = 5.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uni.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$flagEmoji ${uni.city}, ${uni.countryName} • QS #${uni.worldRank}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${uni.tuitionDisplay} • Accept ${uni.acceptanceRatePercent}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                result.metRequirements.forEach { met ->
                    SmallTag(
                        text = met,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        icon = Icons.Rounded.CheckCircle
                    )
                }
                result.gaps.forEach { gap ->
                    SmallTag(
                        text = gap,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        icon = Icons.Rounded.ErrorOutline
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleCompare) {
                    Icon(
                        imageVector = if (uni.isInCompare) Icons.Rounded.Check else Icons.Rounded.CompareArrows,
                        contentDescription = if (uni.isInCompare) "Remove from compare" else "Add to compare",
                        tint = if (uni.isInCompare) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        imageVector = if (uni.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (uni.isBookmarked) "Remove bookmark" else "Save university",
                        tint = if (uni.isBookmarked) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizQuestionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}
