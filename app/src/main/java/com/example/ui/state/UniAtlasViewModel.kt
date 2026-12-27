package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.UniAtlasDatabase
import com.example.data.model.AppConstants
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.CountryGuideEntity
import com.example.data.model.DailyTip
import com.example.data.model.DailyUpdateHelper
import com.example.data.model.DailyUpdateState
import com.example.data.model.MatchResult
import com.example.data.model.SortOption
import com.example.data.model.StudentProfile
import com.example.data.model.StudyLevel
import com.example.data.model.TuitionTier
import com.example.data.model.UniversityEntity
import com.example.data.model.UniversityFilterState
import com.example.data.repository.UniAtlasRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UniAtlasViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UniAtlasRepository(
        UniAtlasDatabase.getInstance(application).uniAtlasDao()
    )

    private val _filterState = MutableStateFlow(UniversityFilterState())
    val filterState: StateFlow<UniversityFilterState> = _filterState.asStateFlow()

    private val _studentProfile = MutableStateFlow(StudentProfile())
    val studentProfile: StateFlow<StudentProfile> = _studentProfile.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _dailyUpdateState = MutableStateFlow(DailyUpdateHelper.checkAndRecordDailyRefresh(application))
    val dailyUpdateState: StateFlow<DailyUpdateState> = _dailyUpdateState.asStateFlow()

    val dailyTip: DailyTip = DailyUpdateHelper.dailyTipForToday()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val allUniversities: StateFlow<List<UniversityEntity>> = repository.allUniversities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCountries: StateFlow<List<CountryGuideEntity>> = repository.allCountries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedUniversities: StateFlow<List<UniversityEntity>> = repository.bookmarkedUniversities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val comparedUniversities: StateFlow<List<UniversityEntity>> = repository.comparedUniversities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allChecklistItems: StateFlow<List<ChecklistItemEntity>> = repository.allChecklistItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredUniversities: StateFlow<List<UniversityEntity>> = combine(
        allUniversities,
        _filterState
    ) { list, filter ->
        repository.filterAndSort(list, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizMatches: StateFlow<List<MatchResult>> = combine(
        allUniversities,
        _studentProfile
    ) { list, profile ->
        repository.evaluateMatches(list, profile)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val countryFlagsMap: StateFlow<Map<String, String>> = allCountries
        .combine(_isLoading) { countries, _ ->
            countries.associate { it.countryCode to it.flagEmoji }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val checklistProgressMap: StateFlow<Map<String, Pair<Int, Int>>> = allChecklistItems
        .combine(_isLoading) { items, _ ->
            items.groupBy { it.universityId }.mapValues { (_, list) ->
                list.count { it.isCompleted } to list.size
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _dailyUpdateState.value = DailyUpdateHelper.checkAndRecordDailyRefresh(getApplication())
            _isLoading.value = false
        }
    }

    fun refreshDailyUpdates() {
        viewModelScope.launch {
            _dailyUpdateState.update { it.copy(isRefreshing = true) }
            repository.ensureSeeded()
            val updated = DailyUpdateHelper.checkAndRecordDailyRefresh(getApplication(), force = true)
            _dailyUpdateState.value = updated
            _messages.emit("Daily spotlight & deadline countdowns refreshed for ${updated.dateLabel}")
        }
    }

    fun observeUniversity(id: String) = repository.observeUniversity(id)
    fun observeCountry(code: String) = repository.observeCountry(code)
    fun observeChecklist(universityId: String) = repository.observeChecklist(universityId)

    fun ensureChecklistFor(university: UniversityEntity) {
        viewModelScope.launch {
            repository.ensureChecklistCreated(university)
        }
    }

    // Filter updates
    fun updateQuery(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun selectRegion(region: String) {
        _filterState.update { it.copy(selectedRegion = region, selectedCountryCode = null) }
    }

    fun selectCountry(countryCode: String?) {
        _filterState.update { it.copy(selectedCountryCode = countryCode, selectedRegion = "All") }
    }

    fun selectField(field: String) {
        _filterState.update { it.copy(selectedField = field) }
    }

    fun selectStudyLevel(level: StudyLevel) {
        _filterState.update { it.copy(studyLevel = level) }
    }

    fun selectTuitionTier(tier: TuitionTier) {
        _filterState.update { it.copy(tuitionTier = tier) }
    }

    fun toggleScholarshipsOnly() {
        _filterState.update { it.copy(scholarshipsOnly = !it.scholarshipsOnly) }
    }

    fun selectSortOption(option: SortOption) {
        _filterState.update { it.copy(sortOption = option) }
    }

    fun clearAllFilters() {
        _filterState.update {
            UniversityFilterState(query = it.query, sortOption = it.sortOption)
        }
    }

    fun clearQueryAndFilters() {
        _filterState.value = UniversityFilterState()
    }

    // Quiz profile updates
    fun updateProfile(transform: (StudentProfile) -> StudentProfile) {
        _studentProfile.update(transform)
    }

    fun toggleQuizCountry(code: String) {
        _studentProfile.update { current ->
            val updated = if (code in current.preferredCountryCodes) {
                current.preferredCountryCodes - code
            } else {
                current.preferredCountryCodes + code
            }
            current.copy(preferredCountryCodes = updated)
        }
    }

    fun clearQuizCountries() {
        _studentProfile.update { it.copy(preferredCountryCodes = emptySet()) }
    }

    fun setQuizStep(step: Int) {
        _studentProfile.update {
            it.copy(
                currentQuizStep = step.coerceIn(0, 4),
                hasCompletedQuiz = it.hasCompletedQuiz || step == 4
            )
        }
    }

    fun restartQuiz() {
        _studentProfile.update { it.copy(currentQuizStep = 0) }
    }

    // Database mutations
    fun toggleBookmark(university: UniversityEntity) {
        viewModelScope.launch {
            val wasBookmarked = university.isBookmarked
            repository.toggleBookmark(university)
            _messages.emit(
                if (wasBookmarked) "Removed ${university.shortName} from shortlist"
                else "Saved ${university.shortName} to shortlist with checklist"
            )
        }
    }

    fun toggleCompare(university: UniversityEntity) {
        viewModelScope.launch {
            val currentCount = comparedUniversities.value.size
            val ok = repository.toggleCompare(university, currentCount)
            when {
                !ok -> _messages.emit("Compare up to ${AppConstants.MAX_COMPARE_COUNT} universities. Remove one first.")
                university.isInCompare -> _messages.emit("Removed ${university.shortName} from comparison")
                else -> _messages.emit("Added ${university.shortName} to comparison (${currentCount + 1}/${AppConstants.MAX_COMPARE_COUNT})")
            }
        }
    }

    fun clearCompare() {
        viewModelScope.launch {
            repository.clearCompare()
            _messages.emit("Cleared comparison table")
        }
    }

    fun toggleChecklistItem(item: ChecklistItemEntity) {
        viewModelScope.launch {
            repository.setChecklistCompleted(item.itemId, !item.isCompleted)
        }
    }

    fun saveNote(universityId: String, note: String) {
        viewModelScope.launch {
            repository.savePersonalNote(universityId, note)
            _messages.emit("Note saved")
        }
    }
}
