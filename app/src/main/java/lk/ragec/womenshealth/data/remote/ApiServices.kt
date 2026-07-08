package lk.ragec.womenshealth.data.remote

import lk.ragec.womenshealth.data.model.WpCategory
import lk.ragec.womenshealth.data.model.WpPost
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** WordPress REST API (default endpoints, no plugin required). */
interface WordPressApi {

    @GET("posts")
    suspend fun getPosts(
        @Query("_embed") embed: Boolean = true,
        @Query("per_page") perPage: Int = 20,
        @Query("page") page: Int = 1,
        @Query("categories") categoryId: Int? = null,
        @Query("search") search: String? = null
    ): List<WpPost>

    @GET("posts/{id}")
    suspend fun getPost(
        @Path("id") id: Int,
        @Query("_embed") embed: Boolean = true
    ): WpPost

    @GET("categories")
    suspend fun getCategories(
        @Query("per_page") perPage: Int = 50,
        @Query("hide_empty") hideEmpty: Boolean = true
    ): List<WpCategory>
}
