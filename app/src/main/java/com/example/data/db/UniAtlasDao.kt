package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.CountryGuideEntity
import com.example.data.model.UniversityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UniAtlasDao {

    @Query("SELECT * FROM universities ORDER BY worldRank ASC")
    fun observeAllUniversities(): Flow<List<UniversityEntity>>

    @Query("SELECT * FROM universities WHERE id = :id LIMIT 1")
    fun observeUniversityById(id: String): Flow<UniversityEntity?>

    @Query("SELECT * FROM universities WHERE isBookmarked = 1 ORDER BY deadlineIso ASC")
    fun observeBookmarkedUniversities(): Flow<List<UniversityEntity>>

    @Query("SELECT * FROM universities WHERE isInCompare = 1 ORDER BY worldRank ASC")
    fun observeComparedUniversities(): Flow<List<UniversityEntity>>

    @Query("SELECT COUNT(*) FROM universities")
    suspend fun countUniversities(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUniversities(items: List<UniversityEntity>)

    @Query("UPDATE universities SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("UPDATE universities SET isInCompare = :inCompare WHERE id = :id")
    suspend fun setInCompare(id: String, inCompare: Boolean)

    @Query("UPDATE universities SET isInCompare = 0")
    suspend fun clearCompareList()

    @Query("UPDATE universities SET personalNote = :note WHERE id = :id")
    suspend fun updatePersonalNote(id: String, note: String)

    // Country guides
    @Query("SELECT * FROM country_guides ORDER BY name ASC")
    fun observeAllCountries(): Flow<List<CountryGuideEntity>>

    @Query("SELECT * FROM country_guides WHERE countryCode = :code LIMIT 1")
    fun observeCountryByCode(code: String): Flow<CountryGuideEntity?>

    @Query("SELECT COUNT(*) FROM country_guides")
    suspend fun countCountries(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCountries(items: List<CountryGuideEntity>)

    // Checklist items
    @Query("SELECT * FROM checklist_items WHERE universityId = :universityId ORDER BY itemId ASC")
    fun observeChecklistForUniversity(universityId: String): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items ORDER BY itemId ASC")
    fun observeAllChecklistItems(): Flow<List<ChecklistItemEntity>>

    @Query("SELECT COUNT(*) FROM checklist_items WHERE universityId = :universityId")
    suspend fun countChecklistForUniversity(universityId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklistItems(items: List<ChecklistItemEntity>)

    @Query("UPDATE checklist_items SET isCompleted = :completed WHERE itemId = :itemId")
    suspend fun setChecklistCompleted(itemId: Long, completed: Boolean)
}
