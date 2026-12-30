package nl.giejay.android.tv.immich.ambient

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SourcesFocusTest {

    // 5 sources in the left list; the panel holds 3 picks above 4 settings
    private val nav = SourcesNav(navSize = 5, grid = PanelGrid(picks = 3, settings = 4))

    @Test
    fun startClampsTheNavIndex() {
        assertThat(nav.start().navIndex).isEqualTo(0)
        assertThat(nav.start(2).navIndex).isEqualTo(2)
        assertThat(nav.start(9).navIndex).isEqualTo(4) // clamped to the last source
        assertThat(nav.start(-1).navIndex).isEqualTo(0)
    }

    @Test
    fun upAndDownWalkTheSourceListAndClampAtTheTop() {
        var f = nav.start()
        f = nav.down(f)
        assertThat(f.navIndex).isEqualTo(1)
        f = nav.down(f)
        assertThat(f.navIndex).isEqualTo(2)
        f = nav.up(f)
        assertThat(f.navIndex).isEqualTo(1)
        assertThat(nav.up(nav.start()).navIndex).isEqualTo(0) // clamped at the top
    }

    @Test
    fun downPastTheLastSourceReachesTheFooterAndUpReturnsToTheList() {
        var f = nav.start(4) // the last source
        f = nav.down(f)
        assertThat(f.region).isEqualTo(FocusRegion.FOOTER)
        assertThat(f.navIndex).isEqualTo(4) // the source under the footer is kept
        f = nav.up(f)
        assertThat(f.region).isEqualTo(FocusRegion.NAV)
        assertThat(f.navIndex).isEqualTo(4)
    }

    @Test
    fun rightFromTheSourceListEntersThePanelAtTheFirstCell() {
        val f = nav.right(nav.start(1))
        assertThat(f.region).isEqualTo(FocusRegion.PANEL)
        assertThat(f.panelIndex).isEqualTo(0)
    }

    @Test
    fun rightFromTheFooterEntersThePanelAndReleasesTheFooter() {
        // the bug: this used to keep the footer focused while the panel also had focus
        var f = nav.down(nav.start(4)) // last source -> footer
        assertThat(f.region).isEqualTo(FocusRegion.FOOTER)
        f = nav.right(f)
        assertThat(f.region).isEqualTo(FocusRegion.PANEL) // the footer is released, the panel is focused
        assertThat(f.panelIndex).isEqualTo(0)
    }

    @Test
    fun thePanelIsNavigableAfterEnteringFromTheFooter() {
        var f = nav.right(nav.down(nav.start(4))) // footer -> panel
        val first = f.panelIndex
        f = nav.down(f) // must move within the panel, not be swallowed by a stale footer focus
        assertThat(f.region).isEqualTo(FocusRegion.PANEL)
        assertThat(f.panelIndex).isNotEqualTo(first)
    }

    @Test
    fun leftFromThePanelsLeftColumnReturnsToTheSourceList() {
        val leftColumn = nav.right(nav.start()) // panelIndex 0
        assertThat(nav.left(leftColumn).region).isEqualTo(FocusRegion.NAV)
        val rightColumn = nav.right(leftColumn) // 0 -> 1
        assertThat(rightColumn.panelIndex).isEqualTo(1)
        assertThat(nav.left(rightColumn).panelIndex).isEqualTo(0) // still in the panel
    }

    @Test
    fun footerIgnoresDownAndLeft() {
        val footer = nav.down(nav.start(4))
        assertThat(nav.down(footer)).isEqualTo(footer) // stays on the footer
        assertThat(nav.left(footer)).isEqualTo(footer)
    }

    @Test
    fun movingWithinThePanelUsesTheGrid() {
        var f = nav.right(nav.start()) // panelIndex 0
        f = nav.right(f) // 0 -> 1 (the right column of the first pick row)
        assertThat(f.panelIndex).isEqualTo(1)
        f = nav.down(f) // down(1) -> 2 (the single item of the next pick row)
        assertThat(f.panelIndex).isEqualTo(2)
    }
}