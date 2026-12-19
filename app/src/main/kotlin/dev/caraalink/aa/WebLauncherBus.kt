package dev.caraalink.aa

/**
 * Lets the phone UI show a web page (TV / YouTube / web) on the car screen, and
 * return to Android Auto, without holding a direct reference to the active
 * [dev.caraalink.link.CarSession] (there is no app-wide singleton for it).
 * Same pattern as [AaReconnectBus]: CarSession arms these while an AA session is
 * on the car display and clears them when the session ends.
 */
object WebLauncherBus {
    @Volatile
    var onShowWeb: ((String) -> Unit)? = null

    @Volatile
    var onExitWeb: (() -> Unit)? = null

    /** Shows a photo slideshow (content URIs as strings) on the car display. */
    @Volatile
    var onShowGallery: ((List<String>) -> Unit)? = null

    /** True when a car session is live and can accept car content. */
    val isActive: Boolean get() = onShowWeb != null

    fun showWeb(url: String) { onShowWeb?.invoke(url) }

    fun exitWeb() { onExitWeb?.invoke() }

    fun showGallery(uris: List<String>) { onShowGallery?.invoke(uris) }
}
