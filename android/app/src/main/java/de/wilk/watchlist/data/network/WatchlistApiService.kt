package de.wilk.watchlist.data.network

import de.wilk.watchlist.data.model.AddTitleRequest
import de.wilk.watchlist.data.model.CreateListRequest
import de.wilk.watchlist.data.model.CreateUserRequest
import de.wilk.watchlist.data.model.RatingRequest
import de.wilk.watchlist.data.model.RatingResponse
import de.wilk.watchlist.data.model.ShareListRequest
import de.wilk.watchlist.data.model.Title
import de.wilk.watchlist.data.model.TmdbResult
import de.wilk.watchlist.data.model.User
import de.wilk.watchlist.data.model.Watchlist
import de.wilk.watchlist.data.model.WatchedRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface WatchlistApiService {

    @GET("api/users")
    suspend fun getUsers(): List<User>

    @POST("api/users")
    suspend fun createUser(@Body request: CreateUserRequest): User

    @GET("api/watchlists")
    suspend fun getWatchlists(): List<Watchlist>

    @POST("api/watchlists")
    suspend fun createWatchlist(@Body request: CreateListRequest): Watchlist

    @DELETE("api/watchlists/{id}")
    suspend fun deleteWatchlist(@Path("id") id: Long): Response<Unit>

    @PUT("api/watchlists/{id}/share")
    suspend fun shareWatchlist(@Path("id") id: Long, @Body request: ShareListRequest): Watchlist

    @GET("api/titles")
    suspend fun getTitles(
        @Query("category") category: String,
        @Query("watched") watched: Boolean? = null,
        @Query("search") search: String? = null,
        @Query("lengthMin") lengthMin: Int? = null,
        @Query("lengthMax") lengthMax: Int? = null,
        @Query("listId") listId: Long? = null,
        @Query("sortBy") sortBy: String? = null,
    ): List<Title>

    @GET("api/titles/random")
    suspend fun getRandomTitle(
        @Query("category") category: String,
        @Query("watchlistId") watchlistId: Long? = null,
    ): Title

    @POST("api/titles")
    suspend fun addTitle(@Body request: AddTitleRequest): Title

    @DELETE("api/titles/{id}")
    suspend fun deleteTitleEverywhere(@Path("id") id: Long): Response<Unit>

    @DELETE("api/titles/{titleId}/watchlists/{watchlistId}")
    suspend fun removeTitleFromWatchlist(
        @Path("titleId") titleId: Long,
        @Path("watchlistId") watchlistId: Long,
    ): Response<Unit>

    @PUT("api/titles/{id}/watched")
    suspend fun setWatched(@Path("id") id: Long, @Body request: WatchedRequest): Title

    @GET("api/titles/{titleId}/ratings")
    suspend fun getRatings(@Path("titleId") titleId: Long): List<RatingResponse>

    @PUT("api/titles/{titleId}/ratings")
    suspend fun setRating(@Path("titleId") titleId: Long, @Body request: RatingRequest): RatingResponse

    @GET("api/tmdb/search")
    suspend fun searchTmdb(@Query("query") query: String, @Query("category") category: String): List<TmdbResult>

    @GET("api/tmdb/{tmdbId}/runtime")
    suspend fun getTmdbRuntime(@Path("tmdbId") tmdbId: Long, @Query("category") category: String): Int?
}
