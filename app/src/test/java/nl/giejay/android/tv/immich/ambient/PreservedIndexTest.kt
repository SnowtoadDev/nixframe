package nl.giejay.android.tv.immich.ambient

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PreservedIndexTest {
    @Test
    fun `lands on the current photo when it survives the refresh`() {
        assertThat(PreservedIndex.of("b", listOf("a", "b", "c"))).isEqualTo(1)
    }

    @Test
    fun `lands on the first photo when the current one is gone`() {
        assertThat(PreservedIndex.of("gone", listOf("a", "b", "c"))).isEqualTo(0)
    }

    @Test
    fun `lands on the first photo when nothing is on screen yet`() {
        assertThat(PreservedIndex.of(null, listOf("a", "b"))).isEqualTo(0)
    }

    @Test
    fun `handles an empty refreshed list`() {
        assertThat(PreservedIndex.of("a", emptyList())).isEqualTo(0)
    }

    @Test
    fun `tracks the photo when the list is reordered`() {
        assertThat(PreservedIndex.of("c", listOf("c", "a", "b"))).isEqualTo(0)
        assertThat(PreservedIndex.of("a", listOf("b", "c", "a"))).isEqualTo(2)
    }
}