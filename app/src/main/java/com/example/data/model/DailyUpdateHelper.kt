package com.example.data.model

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class DailyTip(
    val title: String,
    val body: String
)

data class DailyUpdateState(
    val dateLabel: String = "",
    val lastSyncedLabel: String = "Updated today",
    val dayOfYear: Int = 1,
    val isRefreshing: Boolean = false
)

object DailyUpdateHelper {

    private const val PREFS_NAME = "uniatlas_daily_prefs"
    private const val KEY_LAST_DAY = "last_refresh_day_key"
    private const val KEY_LAST_TIME = "last_refresh_time_label"

    private val tips = listOf(
        DailyTip(
            title = "Start TOEFL/IELTS Early",
            body = "Most European and North American universities need official scores before the priority deadline — schedule your exam at least 6 weeks ahead."
        ),
        DailyTip(
            title = "Unlock Tuition-Free Public Degrees",
            body = "Public universities in Germany (like RWTH Aachen) and Finland (PhD) charge minimal semester fees even for international students."
        ),
        DailyTip(
            title = "Check Co-op & Stay-Back Rules",
            body = "Canada (up to 3 yrs PGWP), Australia (2–4 yrs 485), and Ireland (2 yrs Stamp 1G) offer generous post-study work permits to recoup tuition."
        ),
        DailyTip(
            title = "Tailor Your Statement of Purpose",
            body = "Name 2–3 specific professors, labs, or studio modules at each university rather than reusing a generic essay across applications."
        ),
        DailyTip(
            title = "Mind Germany's Blocked Account & APS",
            body = "Applicants to German universities from select countries need an APS certificate early, plus a €11,904/yr Sperrkonto proof for the visa."
        ),
        DailyTip(
            title = "Short Master's Save Living Costs",
            body = "One-year taught master's programs in the UK and Ireland can be cheaper overall than 2-year degrees even with higher annual tuition."
        ),
        DailyTip(
            title = "Apply Before Scholarship Cutoffs",
            body = "Full awards like Clarendon, Gates Cambridge, Chevening, MEXT, and DAAD often close 2–4 months earlier than regular admission."
        )
    )

    fun currentDayKey(): String {
        val cal = Calendar.getInstance()
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    fun currentDateLabel(): String {
        val fmt = SimpleDateFormat("EEE, MMM d", Locale.getDefault())
        return fmt.format(Calendar.getInstance().time)
    }

    fun currentDayOfYear(): Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

    fun currentTimeLabel(): String {
        val fmt = SimpleDateFormat("h:mm a", Locale.getDefault())
        return fmt.format(Calendar.getInstance().time)
    }

    fun dailyTipForToday(): DailyTip {
        val idx = (currentDayOfYear() % tips.size).coerceIn(0, tips.lastIndex)
        return tips[idx]
    }

    fun dailySpotlightUniversity(universities: List<UniversityEntity>): UniversityEntity? {
        if (universities.isEmpty()) return null
        val sorted = universities.sortedBy { it.worldRank }
        return sorted[currentDayOfYear() % sorted.size]
    }

    /**
     * Computes live days remaining until the next annual cycle of the given deadlineIso (yyyy-MM-dd).
     * Automatically rolls over to the next year once a date passes so countdowns stay accurate every day.
     */
    fun daysUntilDeadline(deadlineIso: String): Int? {
        return try {
            val parts = deadlineIso.split("-")
            if (parts.size != 3) return null
            val month = parts[1].toInt() - 1 // Calendar months are 0-based
            val day = parts[2].toInt()

            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val target = Calendar.getInstance().apply {
                set(Calendar.YEAR, today.get(Calendar.YEAR))
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (target.before(today)) {
                target.add(Calendar.YEAR, 1)
            }
            val diffMs = target.timeInMillis - today.timeInMillis
            TimeUnit.MILLISECONDS.toDays(diffMs).toInt()
        } catch (_: Exception) {
            null
        }
    }

    fun formatDeadlineCountdown(deadlineLabel: String, deadlineIso: String): String {
        val days = daysUntilDeadline(deadlineIso) ?: return deadlineLabel
        return when {
            days == 0 -> "$deadlineLabel • Today!"
            days == 1 -> "$deadlineLabel • Tomorrow"
            days <= 45 -> "$deadlineLabel • ${days}d left"
            else -> "$deadlineLabel • ${days}d"
        }
    }

    fun checkAndRecordDailyRefresh(context: Context, force: Boolean = false): DailyUpdateState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val todayKey = currentDayKey()
        val storedKey = prefs.getString(KEY_LAST_DAY, null)
        val dateLabel = currentDateLabel()

        val timeLabel = if (force || storedKey != todayKey) {
            val now = currentTimeLabel()
            prefs.edit()
                .putString(KEY_LAST_DAY, todayKey)
                .putString(KEY_LAST_TIME, now)
                .apply()
            now
        } else {
            prefs.getString(KEY_LAST_TIME, currentTimeLabel()) ?: currentTimeLabel()
        }

        return DailyUpdateState(
            dateLabel = dateLabel,
            lastSyncedLabel = "Updated today at $timeLabel",
            dayOfYear = currentDayOfYear(),
            isRefreshing = false
        )
    }
}
