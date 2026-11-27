package de.wilk.watchlist.ui.navigation

object Routes {
    const val PROFILE_SELECT = "profileSelect"
    const val HOME = "home"
    const val OVERVIEW = "overview/{category}"
    const val DETAIL = "detail/{category}/{watchlistId}/{watchlistName}"
    const val ADD_TITLE = "addTitle/{category}"

    const val NO_LIST = "none"

    fun overview(category: String) = "overview/$category"
    fun detail(category: String, watchlistId: Long?, watchlistName: String) =
        "detail/$category/${watchlistId ?: NO_LIST}/${android.net.Uri.encode(watchlistName)}"
    fun addTitle(category: String) = "addTitle/$category"
}
