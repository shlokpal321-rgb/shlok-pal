package com.example.data.repository

import com.example.data.db.UniAtlasDao
import com.example.data.model.AppConstants
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.CountryGuideEntity
import com.example.data.model.EnglishTestType
import com.example.data.model.MatchCategory
import com.example.data.model.MatchResult
import com.example.data.model.SortOption
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLevel
import com.example.data.model.TuitionTier
import com.example.data.model.UniversityEntity
import com.example.data.model.UniversityFilterState
import com.example.data.model.documentList
import com.example.data.seed.SeedCountries
import com.example.data.seed.SeedUniversitiesAmericasOceania
import com.example.data.seed.SeedUniversitiesEuropeAsia
import kotlinx.coroutines.flow.Flow

class UniAtlasRepository(private val dao: UniAtlasDao) {

    val allUniversities: Flow<List<UniversityEntity>> = dao.observeAllUniversities()
    val allCountries: Flow<List<CountryGuideEntity>> = dao.observeAllCountries()
    val bookmarkedUniversities: Flow<List<UniversityEntity>> = dao.observeBookmarkedUniversities()
    val comparedUniversities: Flow<List<UniversityEntity>> = dao.observeComparedUniversities()
    val allChecklistItems: Flow<List<ChecklistItemEntity>> = dao.observeAllChecklistItems()

    fun observeUniversity(id: String): Flow<UniversityEntity?> = dao.observeUniversityById(id)
    fun observeCountry(code: String): Flow<CountryGuideEntity?> = dao.observeCountryByCode(code)
    fun observeChecklist(universityId: String): Flow<List<ChecklistItemEntity>> =
        dao.observeChecklistForUniversity(universityId)

    suspend fun ensureSeeded() {
        if (dao.countCountries() == 0) {
            dao.insertCountries(SeedCountries.all)
        }
        if (dao.countUniversities() == 0) {
            val allUnis = SeedUniversitiesEuropeAsia.all + SeedUniversitiesAmericasOceania.all
            dao.insertUniversities(allUnis)
        }
    }

    suspend fun toggleBookmark(university: UniversityEntity) {
        val nextState = !university.isBookmarked
        dao.setBookmarked(university.id, nextState)
        if (nextState) {
            ensureChecklistCreated(university)
        }
    }

    suspend fun ensureChecklistCreated(university: UniversityEntity) {
        if (dao.countChecklistForUniversity(university.id) > 0) return
        val items = university.documentList().map { doc ->
            ChecklistItemEntity(
                universityId = university.id,
                title = doc,
                category = categorizeDocument(doc),
                isCompleted = false
            )
        }
        if (items.isNotEmpty()) {
            dao.insertChecklistItems(items)
        }
    }

    suspend fun setChecklistCompleted(itemId: Long, completed: Boolean) {
        dao.setChecklistCompleted(itemId, completed)
    }

    /**
     * Returns true if toggled successfully, false if compare list is already full.
     */
    suspend fun toggleCompare(university: UniversityEntity, currentCount: Int): Boolean {
        if (university.isInCompare) {
            dao.setInCompare(university.id, false)
            return true
        }
        if (currentCount >= AppConstants.MAX_COMPARE_COUNT) {
            return false
        }
        dao.setInCompare(university.id, true)
        return true
    }

    suspend fun clearCompare() {
        dao.clearCompareList()
    }

    suspend fun savePersonalNote(universityId: String, note: String) {
        dao.updatePersonalNote(universityId, note)
    }

    private fun categorizeDocument(doc: String): String {
        val lower = doc.lowercase()
        return when {
            "ielts" in lower || "toefl" in lower || "english" in lower ||
                "language" in lower || "sat" in lower || "gre" in lower ||
                "test" in lower || "topik" in lower || "ompt" in lower -> "Exams"
            "visa" in lower || "fund" in lower || "bank" in lower ||
                "blocked" in lower || "financial" in lower || "oshc" in lower ||
                "passport" in lower || "universitaly" in lower -> "Visa & Finance"
            "transcript" in lower || "degree" in lower || "syllab" in lower ||
                "ects" in lower || "curricular" in lower || "aps" in lower ||
                "vpd" in lower || "exam" in lower -> "Academics"
            else -> "Documents"
        }
    }

    fun filterAndSort(
        list: List<UniversityEntity>,
        filter: UniversityFilterState
    ): List<UniversityEntity> {
        val q = filter.query.trim().lowercase()
        val filtered = list.filter { u ->
            val matchesQuery = q.isEmpty() ||
                u.name.lowercase().contains(q) ||
                u.shortName.lowercase().contains(q) ||
                u.city.lowercase().contains(q) ||
                u.countryName.lowercase().contains(q) ||
                u.programs.lowercase().contains(q) ||
                u.institutionType.lowercase().contains(q)

            val matchesRegion = filter.selectedRegion == "All" ||
                u.region.equals(filter.selectedRegion, ignoreCase = true)

            val matchesCountry = filter.selectedCountryCode == null ||
                u.countryCode.equals(filter.selectedCountryCode, ignoreCase = true)

            val matchesField = filter.selectedField == "All Fields" ||
                u.programs.contains(filter.selectedField, ignoreCase = true)

            val matchesLevel = filter.studyLevel == StudyLevel.ALL ||
                u.levelsOffered.contains(filter.studyLevel.code, ignoreCase = true)

            val matchesTuition = when (filter.tuitionTier) {
                TuitionTier.ALL -> true
                TuitionTier.FREE_OR_LOW -> u.annualTuitionUsd <= 5000
                TuitionTier.MODERATE -> u.annualTuitionUsd in 5001..25000
                TuitionTier.PREMIUM -> u.annualTuitionUsd > 25000
            }

            val matchesScholarship = !filter.scholarshipsOnly || u.scholarshipAvailable

            matchesQuery && matchesRegion && matchesCountry && matchesField &&
                matchesLevel && matchesTuition && matchesScholarship
        }

        return when (filter.sortOption) {
            SortOption.WORLD_RANK -> filtered.sortedBy { it.worldRank }
            SortOption.TUITION_LOW -> filtered.sortedWith(
                compareBy<UniversityEntity> { it.annualTuitionUsd }.thenBy { it.worldRank }
            )
            SortOption.ACCEPTANCE_HIGH -> filtered.sortedByDescending { it.acceptanceRatePercent }
            SortOption.DEADLINE_SOON -> filtered.sortedBy { it.deadlineIso }
        }
    }

    fun evaluateMatches(
        universities: List<UniversityEntity>,
        profile: StudentProfile
    ): List<MatchResult> {
        return universities
            .filter { u ->
                val matchesCountries = if (profile.preferredCountryCodes.isNotEmpty()) {
                    u.countryCode in profile.preferredCountryCodes
                } else {
                    profile.preferredRegion == "All" || u.region == profile.preferredRegion
                }
                val matchesLevel = profile.targetLevel == StudyLevel.ALL ||
                    u.levelsOffered.contains(profile.targetLevel.code)
                matchesCountries && matchesLevel
            }
            .map { u ->
                val met = mutableListOf<String>()
                val gaps = mutableListOf<String>()
                var score = 0

                // GPA check (35 pts)
                val gpaDiff = profile.gpa - u.minGpa
                when {
                    gpaDiff >= 0.0 -> {
                        score += 35
                        met.add("GPA meets ${u.minGpa}+ cutoff")
                    }
                    gpaDiff >= -0.25 -> {
                        score += 21
                        gaps.add("GPA slightly under ${u.minGpa} (reach)")
                    }
                    else -> {
                        score += 6
                        gaps.add("GPA below target (${u.minGpa}+)")
                    }
                }

                // English test check (25 pts)
                val englishMet = when (profile.englishTest) {
                    EnglishTestType.EXEMPT -> true
                    EnglishTestType.IELTS -> profile.ieltsScore >= u.minIelts
                    EnglishTestType.TOEFL -> profile.toeflScore >= u.minToefl
                    EnglishTestType.DUOLINGO -> profile.duolingoScore >= u.minDuolingo
                }
                if (englishMet) {
                    score += 25
                    val label = when (profile.englishTest) {
                        EnglishTestType.EXEMPT -> "English exempt"
                        EnglishTestType.IELTS -> "IELTS ${u.minIelts}+ met"
                        EnglishTestType.TOEFL -> "TOEFL ${u.minToefl}+ met"
                        EnglishTestType.DUOLINGO -> "Duolingo ${u.minDuolingo}+ met"
                    }
                    met.add(label)
                } else {
                    val label = when (profile.englishTest) {
                        EnglishTestType.EXEMPT -> "English exempt"
                        EnglishTestType.IELTS -> "Need IELTS ${u.minIelts}+"
                        EnglishTestType.TOEFL -> "Need TOEFL ${u.minToefl}+"
                        EnglishTestType.DUOLINGO -> "Need Duolingo ${u.minDuolingo}+"
                    }
                    gaps.add(label)
                }

                // Budget & scholarship check (20 pts)
                if (u.annualTuitionUsd <= profile.maxBudgetUsd) {
                    score += 20
                    if (u.annualTuitionUsd == 0) {
                        met.add("Tuition-free public tuition")
                    } else {
                        met.add("Within tuition budget")
                    }
                } else if (u.scholarshipAvailable && u.annualTuitionUsd <= profile.maxBudgetUsd + 18000) {
                    score += if (profile.needScholarship) 12 else 9
                    gaps.add("Over budget — scholarship needed")
                } else {
                    gaps.add("Exceeds $${"%,d".format(profile.maxBudgetUsd)} budget")
                }

                // Field alignment (10 pts)
                if (profile.preferredField == "All Fields" ||
                    u.programs.contains(profile.preferredField, ignoreCase = true)
                ) {
                    score += 10
                    if (profile.preferredField != "All Fields") {
                        met.add("Offers ${profile.preferredField}")
                    }
                } else {
                    gaps.add("Limited ${profile.preferredField} track")
                }

                // Standardized test policy (10 pts)
                val needsTest = when (profile.targetLevel) {
                    StudyLevel.UG -> u.satPolicy == "Required"
                    StudyLevel.PG, StudyLevel.PHD -> u.grePolicy == "Required"
                    StudyLevel.ALL -> u.satPolicy == "Required" || u.grePolicy == "Required"
                }
                if (!needsTest) {
                    score += 10
                    met.add("No mandatory SAT/GRE")
                } else if (profile.hasStandardizedTest) {
                    score += 10
                    met.add("Standardized test ready")
                } else {
                    val testName = if (profile.targetLevel == StudyLevel.UG) "SAT/ACT" else "GRE"
                    gaps.add("$testName score required")
                }

                val category = when {
                    score >= 85 && gaps.isEmpty() -> MatchCategory.STRONG
                    score >= 68 -> MatchCategory.REACH
                    else -> MatchCategory.PREP_NEEDED
                }

                MatchResult(
                    university = u,
                    category = category,
                    matchScore = score.coerceIn(0, 100),
                    metRequirements = met,
                    gaps = gaps
                )
            }
            .sortedWith(
                compareByDescending<MatchResult> { it.matchScore }
                    .thenBy { it.university.worldRank }
            )
    }
}
