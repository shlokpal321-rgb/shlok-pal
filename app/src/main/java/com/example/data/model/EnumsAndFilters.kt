package com.example.data.model

enum class SortOption(val label: String) {
    WORLD_RANK("World Rank"),
    TUITION_LOW("Tuition: Low to High"),
    ACCEPTANCE_HIGH("Acceptance Rate"),
    DEADLINE_SOON("Earliest Deadline")
}

enum class TuitionTier(val label: String) {
    ALL("Any Tuition"),
    FREE_OR_LOW("Under $5k"),
    MODERATE("$5k – $25k"),
    PREMIUM("$25k+")
}

enum class StudyLevel(val code: String, val label: String) {
    ALL("ALL", "All Levels"),
    UG("UG", "Undergraduate"),
    PG("PG", "Master's / PG"),
    PHD("PhD", "Doctorate")
}

enum class EnglishTestType(val label: String) {
    IELTS("IELTS"),
    TOEFL("TOEFL iBT"),
    DUOLINGO("Duolingo"),
    EXEMPT("Native / Exempt")
}

enum class MatchCategory(val label: String) {
    STRONG("Strong Match"),
    REACH("Competitive Reach"),
    PREP_NEEDED("Prep / Budget Gap")
}

data class UniversityFilterState(
    val query: String = "",
    val selectedRegion: String = "All",
    val selectedCountryCode: String? = null,
    val selectedField: String = "All Fields",
    val studyLevel: StudyLevel = StudyLevel.ALL,
    val tuitionTier: TuitionTier = TuitionTier.ALL,
    val scholarshipsOnly: Boolean = false,
    val sortOption: SortOption = SortOption.WORLD_RANK
) {
    val activeCount: Int
        get() = listOf(
            selectedRegion != "All",
            selectedCountryCode != null,
            selectedField != "All Fields",
            studyLevel != StudyLevel.ALL,
            tuitionTier != TuitionTier.ALL,
            scholarshipsOnly
        ).count { it }
}

data class StudentProfile(
    val targetLevel: StudyLevel = StudyLevel.PG,
    val preferredField: String = "All Fields",
    val preferredRegion: String = "All",
    val preferredCountryCodes: Set<String> = emptySet(),
    val gpa: Double = 3.5,
    val englishTest: EnglishTestType = EnglishTestType.IELTS,
    val ieltsScore: Double = 7.0,
    val toeflScore: Int = 95,
    val duolingoScore: Int = 120,
    val hasStandardizedTest: Boolean = false,
    val satScore: Int = 1400,
    val maxBudgetUsd: Int = 35000,
    val needScholarship: Boolean = false,
    val currentQuizStep: Int = 0, // 0..3 questions, 4 results
    val hasCompletedQuiz: Boolean = false
)

data class MatchResult(
    val university: UniversityEntity,
    val category: MatchCategory,
    val matchScore: Int, // 0..100
    val metRequirements: List<String>,
    val gaps: List<String>
)

object AppConstants {
    val REGIONS = listOf("All", "North America", "Europe", "Asia", "Oceania")
    val FIELDS = listOf(
        "All Fields",
        "Computer Science",
        "Engineering",
        "Business",
        "Medicine",
        "Economics",
        "Law",
        "Design",
        "Environmental",
        "Data Science"
    )
    const val MAX_COMPARE_COUNT = 3
}

fun UniversityEntity.programList(): List<String> =
    programs.split("|").map { it.trim() }.filter { it.isNotEmpty() }

fun UniversityEntity.ugRequirementList(): List<String> =
    ugRequirements.split("|").map { it.trim() }.filter { it.isNotEmpty() }

fun UniversityEntity.pgRequirementList(): List<String> =
    pgRequirements.split("|").map { it.trim() }.filter { it.isNotEmpty() }

fun UniversityEntity.documentList(): List<String> =
    requiredDocuments.split("|").map { it.trim() }.filter { it.isNotEmpty() }

fun UniversityEntity.scholarshipList(): List<String> =
    scholarshipsSummary.split("|").map { it.trim() }.filter { it.isNotEmpty() }

fun CountryGuideEntity.scholarshipList(): List<String> =
    flagshipScholarships.split("|").map { it.trim() }.filter { it.isNotEmpty() }

fun CountryGuideEntity.highlightList(): List<String> =
    admissionsHighlights.split("|").map { it.trim() }.filter { it.isNotEmpty() }

fun formatCurrencyUsd(amount: Int): String {
    if (amount == 0) return "Tuition-Free"
    return "$" + "%,d".format(amount)
}
