package nl.giejay.android.tv.immich.ambient

/**
 * Where the slideshow should land after a refresh so the photo on screen stays put.
 * Pure, unit tested.
 */
object PreservedIndex {
    /**
     * [currentId] is the asset id on screen.
     * [newIds] the refreshed list's main-item ids in order.
     * Returns the index of [currentId] in [newIds], or 0 when it is gone (or unknown).
     * The refresh then simply starts from the first photo rather than failing.
     */
    fun of(currentId: String?, newIds: List<String>): Int {
        if (currentId == null) return 0
        val index = newIds.indexOf(currentId)
        return if (index >= 0) index else 0
    }
}