package nl.giejay.android.tv.immich.ambient

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RefreshScheduleTest {
    private val hourMillis = 3_600_000L

    @Test
    fun `off is never due however much time has passed`() {
        assertThat(RefreshSchedule.isDue(now = 10 * hourMillis, lastAttemptAt = 0, intervalHours = 0, busy = false)).isFalse()
    }

    @Test
    fun `busy suppresses a refresh that is otherwise due`() {
        assertThat(RefreshSchedule.isDue(now = 2 * hourMillis, lastAttemptAt = 0, intervalHours = 1, busy = true)).isFalse()
    }

    @Test
    fun `not due before the interval has passed`() {
        assertThat(RefreshSchedule.isDue(now = hourMillis, lastAttemptAt = 0, intervalHours = 3, busy = false)).isFalse()
    }

    @Test
    fun `due exactly when the interval has elapsed`() {
        assertThat(RefreshSchedule.isDue(now = 3 * hourMillis, lastAttemptAt = 0, intervalHours = 3, busy = false)).isTrue()
        assertThat(RefreshSchedule.isDue(now = 5 * hourMillis, lastAttemptAt = 2 * hourMillis, intervalHours = 3, busy = false)).isTrue()
    }

    @Test
    fun `never attempted is due once a schedule is on`() {
        val now = 1_700_000_000_000L // a realistic epoch-millis timestamp
        assertThat(RefreshSchedule.isDue(now, lastAttemptAt = 0, intervalHours = 1, busy = false)).isTrue()
    }

    @Test
    fun `a last attempt in the future is not due`() {
        assertThat(RefreshSchedule.isDue(now = 100, lastAttemptAt = 500, intervalHours = 1, busy = false)).isFalse()
    }
}