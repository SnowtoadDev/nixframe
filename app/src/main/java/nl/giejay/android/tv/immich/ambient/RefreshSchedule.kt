package nl.giejay.android.tv.immich.ambient

/**
 * When the ambient photos refresh from the server on their own. Pure, unit tested;
 * [AmbientFragment] feeds it the schedule, the clock and whether a load is already running.
 */
object RefreshSchedule {
    private const val HOUR_MILLIS = 3_600_000L

    /**
     * True when an automatic refresh should start now: the schedule is on ([intervalHours] > 0),
     * nothing is already loading or refreshing ([busy]), and at least [intervalHours] hours have
     * passed since the last attempt ([lastAttemptAt]).
     */
    fun isDue(now: Long, lastAttemptAt: Long, intervalHours: Int, busy: Boolean): Boolean {
        if (intervalHours <= 0) return false
        if (busy) return false
        return now - lastAttemptAt >= intervalHours * HOUR_MILLIS
    }
}