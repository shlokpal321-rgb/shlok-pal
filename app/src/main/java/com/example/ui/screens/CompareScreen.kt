package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppConstants
import com.example.data.model.UniversityEntity
import com.example.data.model.pgRequirementList
import com.example.data.model.ugRequirementList
import com.example.ui.components.EmptyStateCard
import com.example.ui.state.UniAtlasViewModel

private data class CompareRowSpec(
    val label: String,
    val values: List<String>,
    val bestIndices: Set<Int> = emptySet(),
    val bestTag: String? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    viewModel: UniAtlasViewModel,
    onUniversityClick: (String) -> Unit
) {
    val compared by viewModel.comparedUniversities.collectAsStateWithLifecycle()
    val allUniversities by viewModel.allUniversities.collectAsStateWithLifecycle()
    val flagsMap by viewModel.countryFlagsMap.collectAsStateWithLifecycle()
    var showPicker by remember { mutableStateOf(false) }

    val horizontalScrollState = rememberScrollState()
    val labelColWidth = 118.dp
    val dataColWidth = 158.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 960.dp)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 84.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Compare Universities",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Select up to ${AppConstants.MAX_COMPARE_COUNT} to view side-by-side (${compared.size}/${AppConstants.MAX_COMPARE_COUNT})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (compared.isNotEmpty()) {
                TextButton(
                    onClick = viewModel::clearCompare,
                    modifier = Modifier.testTag("clear_compare_button")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear")
                }
            }
        }

        // 3 Selection Slots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (slot in 0 until AppConstants.MAX_COMPARE_COUNT) {
                val uni = compared.getOrNull(slot)
                if (uni != null) {
                    FilledCompareSlot(
                        university = uni,
                        flagEmoji = flagsMap[uni.countryCode] ?: "🌍",
                        onOpen = { onUniversityClick(uni.id) },
                        onRemove = { viewModel.toggleCompare(uni) },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    EmptyCompareSlot(
                        slotNumber = slot + 1,
                        onAdd = { showPicker = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (compared.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Rounded.CompareArrows,
                title = "Build your side-by-side table",
                message = "Pick 2 or 3 universities to compare tuition fees, living costs, acceptance rates, GPA & IELTS cutoffs, deadlines, and work visas.",
                actionLabel = "Add Universities",
                onAction = { showPicker = true },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            // Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (compared.size == 1) "Add 1–2 more universities to unlock best-value highlights"
                    else "Highlighted cells mark the best value in each row • Swipe table horizontally",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Compute best-value highlights when 2+ universities compared
            val canHighlight = compared.size >= 2
            val bestRank = if (canHighlight) {
                val min = compared.minOf { it.worldRank }
                compared.indices.filter { compared[it].worldRank == min }.toSet()
            } else emptySet()
            val bestTuition = if (canHighlight) {
                val min = compared.minOf { it.annualTuitionUsd }
                compared.indices.filter { compared[it].annualTuitionUsd == min }.toSet()
            } else emptySet()
            val bestLiving = if (canHighlight) {
                val min = compared.minOf { it.monthlyLivingUsd }
                compared.indices.filter { compared[it].monthlyLivingUsd == min }.toSet()
            } else emptySet()
            val annualTotals = compared.map { it.annualTuitionUsd + it.monthlyLivingUsd * 10 }
            val bestTotal = if (canHighlight) {
                val min = annualTotals.min()
                annualTotals.indices.filter { annualTotals[it] == min }.toSet()
            } else emptySet()
            val bestAccept = if (canHighlight) {
                val max = compared.maxOf { it.acceptanceRatePercent }
                compared.indices.filter { compared[it].acceptanceRatePercent == max }.toSet()
            } else emptySet()
            val bestGpa = if (canHighlight) {
                val min = compared.minOf { it.minGpa }
                compared.indices.filter { compared[it].minGpa == min }.toSet()
            } else emptySet()
            val bestIelts = if (canHighlight) {
                val min = compared.minOf { it.minIelts }
                compared.indices.filter { compared[it].minIelts == min }.toSet()
            } else emptySet()

            // Structured Table Card with Sticky Label Column + Scrollable Value Columns
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("comparison_table"),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Sticky Header Row
                    CompareTableBand(
                        labelColWidth = labelColWidth,
                        dataColWidth = dataColWidth,
                        scrollState = horizontalScrollState,
                        label = "University",
                        isHeader = true,
                        values = compared.map { "${flagsMap[it.countryCode] ?: ""} ${it.shortName}" },
                        bestIndices = emptySet()
                    )

                    CompareSectionDivider("OVERVIEW")
                    CompareRowsBlock(
                        rows = listOf(
                            CompareRowSpec(
                                label = "QS World Rank",
                                values = compared.map { "#${it.worldRank}" },
                                bestIndices = bestRank,
                                bestTag = "Top"
                            ),
                            CompareRowSpec(
                                label = "Location",
                                values = compared.map { "${it.city}, ${it.countryCode}" }
                            ),
                            CompareRowSpec(
                                label = "Type",
                                values = compared.map { it.institutionType }
                            ),
                            CompareRowSpec(
                                label = "Founded",
                                values = compared.map { it.foundedYear.toString() }
                            ),
                            CompareRowSpec(
                                label = "Int'l Students",
                                values = compared.map { "${it.internationalStudentPercent}%" }
                            )
                        ),
                        labelColWidth = labelColWidth,
                        dataColWidth = dataColWidth,
                        scrollState = horizontalScrollState
                    )

                    CompareSectionDivider("TUITION & LIVING COSTS")
                    CompareRowsBlock(
                        rows = listOf(
                            CompareRowSpec(
                                label = "Annual Tuition",
                                values = compared.map { it.tuitionDisplay },
                                bestIndices = bestTuition,
                                bestTag = "Lowest"
                            ),
                            CompareRowSpec(
                                label = "Living Cost / Mo",
                                values = compared.map { "$${"%,d".format(it.monthlyLivingUsd)} / mo" },
                                bestIndices = bestLiving,
                                bestTag = "Lowest"
                            ),
                            CompareRowSpec(
                                label = "Est. Yr Total*",
                                values = annualTotals.map { "$${"%,d".format(it)} / yr" },
                                bestIndices = bestTotal,
                                bestTag = "Best ROI"
                            ),
                            CompareRowSpec(
                                label = "Scholarships",
                                values = compared.map { if (it.scholarshipAvailable) "Available" else "Limited" }
                            )
                        ),
                        labelColWidth = labelColWidth,
                        dataColWidth = dataColWidth,
                        scrollState = horizontalScrollState
                    )

                    CompareSectionDivider("SELECTIVITY & OUTCOMES")
                    CompareRowsBlock(
                        rows = listOf(
                            CompareRowSpec(
                                label = "Acceptance Rate",
                                values = compared.map { "${it.acceptanceRatePercent}%" },
                                bestIndices = bestAccept,
                                bestTag = "Most Open"
                            ),
                            CompareRowSpec(
                                label = "Post-Study Visa",
                                values = compared.map { it.postStudyWorkVisa }
                            ),
                            CompareRowSpec(
                                label = "Language",
                                values = compared.map { it.primaryLanguage }
                            )
                        ),
                        labelColWidth = labelColWidth,
                        dataColWidth = dataColWidth,
                        scrollState = horizontalScrollState
                    )

                    CompareSectionDivider("ADMISSION REQUIREMENTS")
                    CompareRowsBlock(
                        rows = listOf(
                            CompareRowSpec(
                                label = "Min GPA (4.0)",
                                values = compared.map { "${it.minGpa}+" },
                                bestIndices = bestGpa
                            ),
                            CompareRowSpec(
                                label = "Min IELTS",
                                values = compared.map { "${it.minIelts}" },
                                bestIndices = bestIelts
                            ),
                            CompareRowSpec(
                                label = "Min TOEFL iBT",
                                values = compared.map { "${it.minToefl}" }
                            ),
                            CompareRowSpec(
                                label = "Min Duolingo",
                                values = compared.map { "${it.minDuolingo}" }
                            ),
                            CompareRowSpec(
                                label = "SAT Policy",
                                values = compared.map {
                                    if (it.typicalSatRange != "N/A") "${it.satPolicy}\n(${it.typicalSatRange})"
                                    else it.satPolicy
                                }
                            ),
                            CompareRowSpec(
                                label = "GRE Policy",
                                values = compared.map { it.grePolicy }
                            ),
                            CompareRowSpec(
                                label = "Next Deadline",
                                values = compared.map { it.nextDeadline }
                            ),
                            CompareRowSpec(
                                label = "Main Intakes",
                                values = compared.map { it.intakes }
                            ),
                            CompareRowSpec(
                                label = "Key UG Req",
                                values = compared.map { it.ugRequirementList().firstOrNull() ?: "See detail" }
                            ),
                            CompareRowSpec(
                                label = "Key PG Req",
                                values = compared.map { it.pgRequirementList().firstOrNull() ?: "See detail" }
                            )
                        ),
                        labelColWidth = labelColWidth,
                        dataColWidth = dataColWidth,
                        scrollState = horizontalScrollState
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "*Estimated annual total combines tuition plus 10 months of typical student living expenses. Actual costs vary by program, housing, and scholarships.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    if (showPicker) {
        ComparePickerSheet(
            allUniversities = allUniversities,
            flagsMap = flagsMap,
            currentCount = compared.size,
            onToggle = { uni -> viewModel.toggleCompare(uni) },
            onDismiss = { showPicker = false }
        )
    }
}

@Composable
private fun FilledCompareSlot(
    university: UniversityEntity,
    flagEmoji: String,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Text(text = flagEmoji, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = university.shortName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "QS #${university.worldRank}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("remove_compare_slot_${university.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${university.shortName}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCompareSlot(
    slotNumber: Int,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onAdd)
            .testTag("add_compare_slot_$slotNumber"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Add university",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Add #$slotNumber",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun CompareSectionDivider(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun CompareRowsBlock(
    rows: List<CompareRowSpec>,
    labelColWidth: Dp,
    dataColWidth: Dp,
    scrollState: androidx.compose.foundation.ScrollState
) {
    rows.forEachIndexed { idx, row ->
        CompareTableBand(
            labelColWidth = labelColWidth,
            dataColWidth = dataColWidth,
            scrollState = scrollState,
            label = row.label,
            values = row.values,
            bestIndices = row.bestIndices,
            bestTag = row.bestTag,
            altBackground = idx % 2 == 1
        )
        if (idx < rows.lastIndex) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
        }
    }
}

@Composable
private fun CompareTableBand(
    labelColWidth: Dp,
    dataColWidth: Dp,
    scrollState: androidx.compose.foundation.ScrollState,
    label: String,
    values: List<String>,
    bestIndices: Set<Int>,
    bestTag: String? = null,
    isHeader: Boolean = false,
    altBackground: Boolean = false
) {
    val bg = when {
        isHeader -> MaterialTheme.colorScheme.primary
        altBackground -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.surface
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bg),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sticky Left Label Column
        Box(
            modifier = Modifier
                .width(labelColWidth)
                .padding(horizontal = 12.dp, vertical = if (isHeader) 12.dp else 10.dp)
        ) {
            Text(
                text = label,
                style = if (isHeader) MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                else MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (isHeader) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Scrollable Value Columns
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(scrollState)
        ) {
            values.forEachIndexed { idx, value ->
                val isBest = idx in bestIndices
                Box(
                    modifier = Modifier
                        .width(dataColWidth)
                        .border(
                            width = 0.5.dp,
                            color = if (isHeader) Color.White.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                        .background(
                            if (isBest && !isHeader) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.48f)
                            else Color.Transparent
                        )
                        .padding(horizontal = 10.dp, vertical = if (isHeader) 12.dp else 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Column {
                        Text(
                            text = value,
                            style = when {
                                isHeader -> MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                isBest -> MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                else -> MaterialTheme.typography.bodySmall
                            },
                            color = when {
                                isHeader -> MaterialTheme.colorScheme.onPrimary
                                isBest -> MaterialTheme.colorScheme.onTertiaryContainer
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            textAlign = TextAlign.Start
                        )
                        if (isBest && bestTag != null && !isHeader) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "★ $bestTag",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComparePickerSheet(
    allUniversities: List<UniversityEntity>,
    flagsMap: Map<String, String>,
    currentCount: Int,
    onToggle: (UniversityEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val filtered = remember(allUniversities, search) {
        val q = search.trim().lowercase()
        val base = if (q.isEmpty()) allUniversities
        else allUniversities.filter {
            it.name.lowercase().contains(q) ||
                it.shortName.lowercase().contains(q) ||
                it.countryName.lowercase().contains(q) ||
                it.city.lowercase().contains(q)
        }
        base.sortedWith(compareByDescending<UniversityEntity> { it.isInCompare }.thenBy { it.worldRank })
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(520.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Select Universities ($currentCount/${AppConstants.MAX_COMPARE_COUNT})",
                    style = MaterialTheme.typography.headlineSmall
                )
                TextButton(onClick = onDismiss) {
                    Text("Done")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search name or country...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("compare_picker_search")
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.id }) { uni ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onToggle(uni) }
                            .testTag("picker_uni_${uni.id}"),
                        color = if (uni.isInCompare) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            if (uni.isInCompare) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = uni.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${flagsMap[uni.countryCode] ?: ""} ${uni.city}, ${uni.countryName} • QS #${uni.worldRank} • ${uni.tuitionDisplay}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (uni.isInCompare) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                            ) {
                                Icon(
                                    imageVector = if (uni.isInCompare) Icons.Rounded.Check else Icons.Rounded.Add,
                                    contentDescription = if (uni.isInCompare) "Selected" else "Select",
                                    tint = if (uni.isInCompare) Color.White
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
