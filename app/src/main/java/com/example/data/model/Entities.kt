package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "universities")
data class UniversityEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val city: String,
    val countryCode: String,
    val countryName: String,
    val region: String, // "North America", "Europe", "Asia", "Oceania"
    val worldRank: Int,
    val institutionType: String, // "Public Research", "Private Research", "Technical University", "Collegiate"
    val annualTuitionUsd: Int, // 0 for tuition-free (semester fee only)
    val tuitionDisplay: String,
    val monthlyLivingUsd: Int,
    val acceptanceRatePercent: Int,
    val internationalStudentPercent: Int,
    val studentCount: Int,
    val foundedYear: Int,
    val primaryLanguage: String,
    val minGpa: Double, // 4.0 scale equivalent
    val minIelts: Double,
    val minToefl: Int,
    val minDuolingo: Int,
    val satPolicy: String, // "Required", "Optional", "Not Required"
    val typicalSatRange: String, // e.g. "1480–1560" or "N/A"
    val grePolicy: String, // "Required", "Program Dependent", "Optional", "Not Required"
    val ugRequirements: String, // Pipe-separated concise requirements
    val pgRequirements: String, // Pipe-separated concise requirements
    val requiredDocuments: String, // Pipe-separated docs for checklist
    val programs: String, // Pipe-separated featured fields/programs
    val levelsOffered: String, // "UG,PG,PhD"
    val intakes: String, // e.g. "Fall (Sep) • Spring (Jan)"
    val nextDeadline: String, // e.g. "Jan 15"
    val deadlineIso: String, // e.g. "2027-01-15" for sorting
    val scholarshipAvailable: Boolean,
    val scholarshipsSummary: String, // Pipe-separated scholarship names & notes
    val postStudyWorkVisa: String, // e.g. "2 years (Graduate Route)"
    val overview: String,
    val websiteUrl: String,
    val isBookmarked: Boolean = false,
    val isInCompare: Boolean = false,
    val personalNote: String = ""
)

@Entity(tableName = "country_guides")
data class CountryGuideEntity(
    @PrimaryKey val countryCode: String,
    val name: String,
    val flagEmoji: String,
    val region: String,
    val tagline: String,
    val avgTuitionDisplay: String,
    val avgLivingMonthlyUsd: Int,
    val postStudyWorkVisa: String,
    val workWhileStudying: String,
    val primaryLanguages: String,
    val mainIntakes: String,
    val gradingSystem: String,
    val keyEntranceExams: String,
    val visaFinancialProof: String,
    val flagshipScholarships: String, // Pipe-separated
    val admissionsHighlights: String, // Pipe-separated
    val educationOverview: String
)

@Entity(tableName = "checklist_items")
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val itemId: Long = 0,
    val universityId: String,
    val title: String,
    val category: String, // "Academics", "Exams", "Documents", "Visa & Finance"
    val isCompleted: Boolean = false
)
