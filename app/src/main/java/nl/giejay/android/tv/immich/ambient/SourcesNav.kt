package nl.giejay.android.tv.immich.ambient

/**
 * D-pad movement in the right-hand panel of "What to show": two 2-column grids stacked, the
 * picks (albums or people, [picks] items) above the slideshow settings ([settings] items).
 * Positions are indexes into picks followed by settings. Pure, unit tested.
 */
class PanelGrid(val picks: Int, val settings: Int) {
    val size: Int get() = picks + settings

    private fun section(i: Int) = if (i < picks) 0 else 1
    private fun start(section: Int) = if (section == 0) 0 else picks
    private fun count(section: Int) = if (section == 0) picks else settings

    /** The first position, or null when the panel has nothing to focus. */
    fun first(): Int? = if (size == 0) null else 0

    fun down(i: Int): Int {
        val s = section(i)
        val j = i - start(s)
        if (j + 2 < count(s)) return i + 2
        // the last row may hold a single item: step onto it rather than skipping the section
        if (j % 2 == 1 && j + 1 < count(s)) return i + 1
        if (s == 0 && settings > 0) return picks + minOf(j % 2, settings - 1)
        return i
    }

    fun up(i: Int): Int {
        val s = section(i)
        val j = i - start(s)
        if (j - 2 >= 0) return i - 2
        if (s == 1 && picks > 0) {
            val lastRow = (picks - 1) / 2
            return minOf(lastRow * 2 + j % 2, picks - 1)
        }
        return i
    }

    /** Null means "leave the panel" (back to the source list). */
    fun left(i: Int): Int? {
        val j = i - start(section(i))
        return if (j % 2 == 1) i - 1 else null
    }

    fun right(i: Int): Int {
        val s = section(i)
        val j = i - start(s)
        return if (j % 2 == 0 && j + 1 < count(s)) i + 1 else i
    }

    /** First visible row of the picks grid so that [focusRow] shows within [visibleRows] rows. */
    companion object {
        fun scrollRow(firstRow: Int, focusRow: Int, visibleRows: Int, totalRows: Int): Int {
            var first = firstRow
            if (focusRow < first) first = focusRow
            if (focusRow >= first + visibleRows) first = focusRow - visibleRows + 1
            return first.coerceIn(0, maxOf(0, totalRows - visibleRows))
        }
    }
}

/** Where the focus is on the "What to show" screen: the source list, the right-hand panel, or the refresh footer. */
enum class FocusRegion { NAV, PANEL, FOOTER }

/**
 * Focus on the Sources screen. [navIndex] is the focused source in the left list, [panelIndex] the
 * focused cell in the right-hand panel (picks then settings). Mirrors [SettingsFocus]: the single
 * [region] keeps the three focus areas mutually exclusive, so they cannot desync the way two
 * independent booleans did (the footer staying focused while the panel also had focus).
 */
data class SourcesFocus(
    val region: FocusRegion = FocusRegion.NAV,
    val navIndex: Int = 0,
    val panelIndex: Int = 0,
)

/**
 * D-pad movement on the Sources screen. [navSize] is the number of sources in the left list and
 * [grid] the panel's picks-plus-settings layout. Pure, unit tested — mirrors [SettingsNav].
 *
 *  - Up/Down move within the focused area; Down past the last source reaches the refresh footer,
 *    Up from the footer returns to the source list.
 *  - Right from the source list or the footer enters the panel at its first cell; Left from the
 *    panel's left column returns to the source list.
 */
class SourcesNav(private val navSize: Int, private val grid: PanelGrid) {

    fun start(navIndex: Int = 0): SourcesFocus =
        SourcesFocus(navIndex = navIndex.coerceIn(0, maxOf(0, navSize - 1)))

    fun up(f: SourcesFocus): SourcesFocus = when (f.region) {
        FocusRegion.FOOTER -> f.copy(region = FocusRegion.NAV)
        FocusRegion.PANEL -> f.copy(panelIndex = grid.up(f.panelIndex))
        FocusRegion.NAV -> moveNav(f, -1)
    }

    fun down(f: SourcesFocus): SourcesFocus = when (f.region) {
        FocusRegion.FOOTER -> f
        FocusRegion.PANEL -> f.copy(panelIndex = grid.down(f.panelIndex))
        FocusRegion.NAV -> if (f.navIndex < navSize - 1) moveNav(f, 1) else f.copy(region = FocusRegion.FOOTER)
    }

    fun left(f: SourcesFocus): SourcesFocus = when (f.region) {
        FocusRegion.FOOTER -> f
        FocusRegion.PANEL -> grid.left(f.panelIndex)?.let { f.copy(panelIndex = it) } ?: f.copy(region = FocusRegion.NAV)
        FocusRegion.NAV -> f
    }

    fun right(f: SourcesFocus): SourcesFocus = when (f.region) {
        FocusRegion.PANEL -> f.copy(panelIndex = grid.right(f.panelIndex))
        // From the source list or the footer, right enters the panel at its first cell — and, because
        // region is a single value, leaves wherever the focus was. This is what fixed the footer bug:
        // the old code set inPanel without clearing footerFocused, so both stayed "focused".
        FocusRegion.NAV, FocusRegion.FOOTER ->
            grid.first()?.let { f.copy(region = FocusRegion.PANEL, panelIndex = it) } ?: f
    }

    private fun moveNav(f: SourcesFocus, delta: Int): SourcesFocus {
        val to = (f.navIndex + delta).coerceIn(0, maxOf(0, navSize - 1))
        return if (to == f.navIndex) f else f.copy(navIndex = to)
    }
}

/** Cycles the "New photo every" setting through a few sensible intervals (seconds). */
object IntervalChoices {
    val SECONDS = listOf(10, 20, 30, 60, 180, 300, 600)

    fun next(current: Int): Int = SECONDS.firstOrNull { it > current } ?: SECONDS.first()

    fun label(seconds: Int): String = when {
        seconds < 60 -> "$seconds s"
        seconds % 60 == 0 -> "${seconds / 60} min"
        else -> "$seconds s"
    }
}
