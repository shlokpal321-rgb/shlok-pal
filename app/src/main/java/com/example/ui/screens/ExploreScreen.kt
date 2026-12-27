package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.AppConstants
import com.example.data.model.CountryGuideEntity
import com.example.data.model.SortOption
import com.example.data.model.StudyLevel
import com.example.data.model.TuitionTier
import com.example.data.model.UniversityFilterState
import com.example.ui.components.AtlasBannerImage
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.HeroGradientOverlay
import com.example.ui.components.SectionHeader
import com.example.ui.components.UniversityCard
import com.example.ui.state.UniAtlasViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: UniAtlasViewModel,
    onUniversityClick: (String) -> Unit,
    onCountryClick: (String) -> Unit,
    onOpenQuiz: () -> Unit
) {
    val universities by viewModel.filteredUniversities.collectAsStateWithLifecycle()
    val allUniversities by viewModel.allUniversities.collectAsStateWithLifecycle()
    val countries by viewModel.allCountries.collectAsStateWithLifecycle()
    val flagsMap by viewModel.countryFlagsMap.collectAsStateWithLifecycle()
    val filter by viewModel.filterState.collectAsStateWithLifecycle()
    val dailyState by viewModel.dailyUpdateState.collectAsStateWithLifecycle()
    val dailySpotlight = remember(allUniversities, dailyState.dayOfYear) {
        com.example.data.model.DailyUpdateHelper.dailySpotlightUniversity(allUniversities)
    }
    var showFilterSheet by remember { mutableStateOf(false) }

    val selectedCountryName = countries.firstOrNull { it.countryCode == filter.selectedCountryCode }?.name

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Editorial Hero Banner
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(MaterialTheme.shapes.extraLarge)
                ) {
                    AtlasBannerImage(
                        drawableRes = R.drawable.img_hero_campus_1798392113806,
                        contentDescription = "International university courtyard",
                        aspectRatio = 16f / 9f
                    )
                    HeroGradientOverlay(modifier = Modifier.matchParentSize())

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(20.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "UNIATLAS GLOBAL SEARCHBASE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Discover your\nglobal campus.",
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${allUniversities.size} universities across ${countries.size} countries • Verified admissions data",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            // Search bar + Filter button
            item(key = "search_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = filter.query,
                        onValueChange = viewModel::updateQuery,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_input"),
                        placeholder = {
                            Text(
                                text = "Search university, city, field...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        trailingIcon = {
                            if (filter.query.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateQuery("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )

                    Surface(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showFilterSheet = true }
                            .testTag("open_filters_button"),
                        color = if (filter.activeCount > 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.dp,
                            if (filter.activeCount > 0) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            BadgedBox(
                                badge = {
                                    if (filter.activeCount > 0) {
                                        Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                            Text(filter.activeCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Filters and sort",
                                    tint = if (filter.activeCount > 0) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Quick region & tuition chips
            item(key = "quick_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppConstants.REGIONS.forEach { region ->
                        val isSelected = filter.selectedRegion == region && filter.selectedCountryCode == null
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectRegion(region) },
                            label = { Text(region) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("region_chip_$region")
                        )
                    }

                    FilterChip(
                        selected = filter.tuitionTier == TuitionTier.FREE_OR_LOW,
                        onClick = {
                            viewModel.selectTuitionTier(
                                if (filter.tuitionTier == TuitionTier.FREE_OR_LOW) TuitionTier.ALL
                                else TuitionTier.FREE_OR_LOW
                            )
                        },
                        label = { Text("Under $5k") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        modifier = Modifier.testTag("chip_low_tuition")
                    )

                    FilterChip(
                        selected = filter.scholarshipsOnly,
                        onClick = viewModel::toggleScholarshipsOnly,
                        label = { Text("Scholarships") },
                        leadingIcon = if (filter.scholarshipsOnly) {
                            {
                                Icon(
                                    Icons.Rounded.Verified,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        modifier = Modifier.testTag("chip_scholarships")
                    )
                }
            }

            // Interactive Eligibility Quiz Banner Callout
            if (filter.query.isEmpty() && filter.activeCount == 0) {
                item(key = "quiz_cta") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .clip(MaterialTheme.shapes.large)
                            .clickable(onClick = onOpenQuiz)
                            .testTag("explore_quiz_banner"),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.secondary)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Take the Eligibility Quiz",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Enter your GPA, test scores, budget & preferred countries for instant matches.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }

                // Daily Freshness & Rotating Spotlight Card
                if (dailySpotlight != null) {
                    item(key = "daily_spotlight") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clip(MaterialTheme.shapes.large)
                                .clickable { onUniversityClick(dailySpotlight.id) }
                                .testTag("daily_spotlight_card"),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "DAILY SPOTLIGHT • ${dailyState.dateLabel.uppercase()}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = viewModel::refreshDailyUpdates,
                                        modifier = Modifier.testTag("daily_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "Refresh daily updates",
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${flagsMap[dailySpotlight.countryCode] ?: "🌍"} ${dailySpotlight.name}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "QS #${dailySpotlight.worldRank} • ${dailySpotlight.tuitionDisplay} • ${dailySpotlight.postStudyWorkVisa}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tip: ${viewModel.dailyTip.title} — ${viewModel.dailyTip.body}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.9f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${dailyState.lastSyncedLabel} • Deadlines auto-roll daily",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Destination quick browse strip
                item(key = "destinations_header") {
                    SectionHeader(
                        title = "Study Destinations",
                        subtitle = "Tap a country for visa & admissions guides",
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp)
                    )
                }

                item(key = "destinations_strip") {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(countries.take(10), key = { it.countryCode }) { country ->
                            DestinationPillCard(
                                country = country,
                                onClick = { onCountryClick(country.countryCode) }
                            )
                        }
                    }
                }
            }

            // Results header + active country/filter indicator
            item(key = "results_header") {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 18.dp, bottom = 8.dp)) {
                    SectionHeader(
                        title = if (selectedCountryName != null) "$selectedCountryName Universities"
                        else "Universities",
                        subtitle = "${universities.size} results • Sorted by ${filter.sortOption.label}",
                        trailing = {
                            if (filter.activeCount > 0 || filter.query.isNotEmpty()) {
                                TextButton(onClick = viewModel::clearQueryAndFilters) {
                                    Text("Reset")
                                }
                            }
                        }
                    )
                }
            }

            if (universities.isEmpty()) {
                item(key = "empty") {
                    EmptyStateCard(
                        icon = Icons.Rounded.SearchOff,
                        title = "No matching universities",
                        message = "Try widening your tuition tier, clearing the country filter, or searching a broader field like Engineering or Business.",
                        actionLabel = "Clear All Filters",
                        onAction = viewModel::clearQueryAndFilters,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                items(universities, key = { it.id }) { uni ->
                    UniversityCard(
                        university = uni,
                        flagEmoji = flagsMap[uni.countryCode] ?: "🌍",
                        onCardClick = { onUniversityClick(uni.id) },
                        onToggleBookmark = { viewModel.toggleBookmark(uni) },
                        onToggleCompare = { viewModel.toggleCompare(uni) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            filter = filter,
            onDismiss = { showFilterSheet = false },
            onSelectSort = viewModel::selectSortOption,
            onSelectLevel = viewModel::selectStudyLevel,
            onSelectField = viewModel::selectField,
            onSelectTuition = viewModel::selectTuitionTier,
            onToggleScholarship = viewModel::toggleScholarshipsOnly,
            onClearAll = viewModel::clearAllFilters
        )
    }
}

@Composable
private fun DestinationPillCard(
    country: CountryGuideEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(152.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("destination_card_${country.countryCode}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = country.flagEmoji,
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = country.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = country.avgTuitionDisplay,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = country.postStudyWorkVisa,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterBottomSheet(
    filter: UniversityFilterState,
    onDismiss: () -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onSelectLevel: (StudyLevel) -> Unit,
    onSelectField: (String) -> Unit,
    onSelectTuition: (TuitionTier) -> Unit,
    onToggleScholarship: () -> Unit,
    onClearAll: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.FilterList, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Filter & Sort",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
                TextButton(onClick = onClearAll) {
                    Text("Reset all")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Sort By", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SortOption.entries.forEach { option ->
                    FilterChip(
                        selected = filter.sortOption == option,
                        onClick = { onSelectSort(option) },
                        label = { Text(option.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Degree Level", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StudyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = filter.studyLevel == level,
                        onClick = { onSelectLevel(level) },
                        label = { Text(level.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Annual Tuition Range", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TuitionTier.entries.forEach { tier ->
                    FilterChip(
                        selected = filter.tuitionTier == tier,
                        onClick = { onSelectTuition(tier) },
                        label = { Text(tier.label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Field of Study", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppConstants.FIELDS.forEach { field ->
                    FilterChip(
                        selected = filter.selectedField == field,
                        onClick = { onSelectField(field) },
                        label = { Text(field) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Scholarships Available", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Only show universities offering merit or need aid",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = filter.scholarshipsOnly,
                    onCheckedChange = { onToggleScholarship() }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onClearAll,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear")
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1.5f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Show Results")
                }
            }
        }
    }
}
